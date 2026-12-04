package com.cfrms.api.core.lifecycle;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.atLeastOnce;
import static org.mockito.Mockito.verify;

import java.time.Instant;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoSpyBean;
import org.springframework.transaction.IllegalTransactionStateException;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;

import com.cfrms.api.TestcontainersConfiguration;
import com.cfrms.api.core.auth.AuthenticatedActor;
import com.cfrms.api.core.auth.ClientType;
import com.cfrms.api.core.auth.Role;
import com.cfrms.api.core.error.ApiErrorCode;
import com.cfrms.api.core.error.BusinessException;

@ActiveProfiles("test")
@Import({ TestcontainersConfiguration.class, SampleLifecycleCommands.class })
@SpringBootTest
class LifecycleFrameworkIT {

	@Autowired
	private LifecycleCommands lifecycleCommands;

	@Autowired
	private SampleLifecycleCommands sampleLifecycleCommands;

	@Autowired
	private PlatformTransactionManager transactionManager;

	@Autowired
	private JdbcClient jdbcClient;

	@MockitoSpyBean
	private GroupSettler groupSettler;

	private final List<UUID> createdGroupIds = new ArrayList<>();

	@AfterEach
	void cleanupReportGroups() {
		jdbcClient.sql("DELETE FROM report_group WHERE status = 'MERGED'").update();
		for (UUID id : createdGroupIds) {
			jdbcClient.sql("DELETE FROM report_group WHERE id = :id")
				.param("id", id)
				.update();
		}
		createdGroupIds.clear();
	}

	@Test
	void secondTransactionWaitsForRowLockAndReadsNewlyCommittedState() throws Exception {
		UUID groupId = createCommittedGroup();
		LifecycleActor actor = LifecycleActor.user(UUID.randomUUID(), Role.ADMIN);

		CountDownLatch tx1LockedAndFlushed = new CountDownLatch(1);
		CountDownLatch allowTx1Commit = new CountDownLatch(1);

		TransactionTemplate txTemplate = new TransactionTemplate(transactionManager);
		try (ExecutorService executor = Executors.newFixedThreadPool(2)) {
			Future<ReportGroupSnapshot> tx1 = executor.submit(() -> txTemplate.execute(status -> {
				ReportGroupSnapshot updated = sampleLifecycleCommands.transitionSampleGroup(
					actor, groupId, ReportGroupStatus.RECEIVED
				);
				tx1LockedAndFlushed.countDown();
				awaitLatch(allowTx1Commit);
				return updated;
			}));

			assertThat(tx1LockedAndFlushed.await(5, TimeUnit.SECONDS)).isTrue();

			// TX2 runs while TX1 holds the row lock; it must block until TX1 commits and then
			// read RECEIVED (not stale SUBMITTED), allowing RECEIVED -> IN_PROGRESS.
			Future<ReportGroupSnapshot> tx2 = executor.submit(() -> txTemplate.execute(status ->
				sampleLifecycleCommands.transitionSampleGroup(actor, groupId, ReportGroupStatus.IN_PROGRESS)
			));

			Thread.sleep(250);
			assertThat(tx2.isDone())
				.as("TX2 must block on lockGroups while TX1 holds the row lock")
				.isFalse();

			allowTx1Commit.countDown();

			assertThat(tx1.get(5, TimeUnit.SECONDS).status()).isEqualTo(ReportGroupStatus.RECEIVED);
			assertThat(tx2.get(5, TimeUnit.SECONDS).status()).isEqualTo(ReportGroupStatus.IN_PROGRESS);
		}
	}

	@Test
	void waitingTransactionRejectsStaleTransitionAfterLockRelease() throws Exception {
		UUID groupId = createCommittedGroup();
		LifecycleActor actor = LifecycleActor.user(UUID.randomUUID(), Role.ADMIN);

		CountDownLatch tx1LockedAndFlushed = new CountDownLatch(1);
		CountDownLatch allowTx1Commit = new CountDownLatch(1);

		TransactionTemplate txTemplate = new TransactionTemplate(transactionManager);
		try (ExecutorService executor = Executors.newFixedThreadPool(2)) {
			Future<ReportGroupSnapshot> tx1 = executor.submit(() -> txTemplate.execute(status -> {
				ReportGroupSnapshot updated = sampleLifecycleCommands.transitionSampleGroup(
					actor, groupId, ReportGroupStatus.RECEIVED
				);
				tx1LockedAndFlushed.countDown();
				awaitLatch(allowTx1Commit);
				return updated;
			}));

			assertThat(tx1LockedAndFlushed.await(5, TimeUnit.SECONDS)).isTrue();

			// TX2 attempts SUBMITTED -> REJECTED, which becomes INVALID_STATE once TX1 commits RECEIVED.
			Future<Throwable> tx2Failure = executor.submit(() -> {
				try {
					txTemplate.executeWithoutResult(status ->
						sampleLifecycleCommands.transitionSampleGroup(actor, groupId, ReportGroupStatus.REJECTED)
					);
					return null;
				}
				catch (Throwable ex) {
					return ex;
				}
			});

			Thread.sleep(250);
			assertThat(tx2Failure.isDone()).isFalse();

			allowTx1Commit.countDown();

			assertThat(tx1.get(5, TimeUnit.SECONDS).status()).isEqualTo(ReportGroupStatus.RECEIVED);
			Throwable failure = tx2Failure.get(5, TimeUnit.SECONDS);
			assertThat(failure).isInstanceOf(BusinessException.class);
			BusinessException business = (BusinessException) failure;
			assertThat(business.getCode()).isEqualTo(ApiErrorCode.INVALID_STATE);
			assertThat(business.getCode().getHttpStatusValue()).isEqualTo(409);
		}
	}

	@Test
	void lockGroupsLocksTwoGroupsInAscendingUuidOrderWithoutDeadlock() throws Exception {
		UUID id1 = createCommittedGroup();
		UUID id2 = createCommittedGroup();
		List<UUID> sorted = List.of(id1, id2).stream()
			.sorted(Comparator.comparing(UUID::toString))
			.toList();
		UUID lowerId = sorted.get(0);
		UUID higherId = sorted.get(1);

		LifecycleActor actor = LifecycleActor.user(UUID.randomUUID(), Role.ADMIN);
		TransactionTemplate txTemplate = new TransactionTemplate(transactionManager);

		// Passing (higherId, lowerId) must still return snapshots locked in [lowerId, higherId] order.
		List<ReportGroupSnapshot> locked = txTemplate.execute(status ->
			sampleLifecycleCommands.lockAndTouchSampleGroupPair(actor, higherId, lowerId)
		);
		assertThat(locked).extracting(ReportGroupSnapshot::id).containsExactly(lowerId, higherId);

		// Concurrent opposite-order calls must complete cleanly without deadlock.
		CountDownLatch ready = new CountDownLatch(2);
		CountDownLatch start = new CountDownLatch(1);
		try (ExecutorService executor = Executors.newFixedThreadPool(2)) {
			Future<List<ReportGroupSnapshot>> f1 = executor.submit(() -> {
				ready.countDown();
				awaitLatch(start);
				return txTemplate.execute(s ->
					sampleLifecycleCommands.lockAndTouchSampleGroupPair(actor, lowerId, higherId)
				);
			});
			Future<List<ReportGroupSnapshot>> f2 = executor.submit(() -> {
				ready.countDown();
				awaitLatch(start);
				return txTemplate.execute(s ->
					sampleLifecycleCommands.lockAndTouchSampleGroupPair(actor, higherId, lowerId)
				);
			});
			assertThat(ready.await(5, TimeUnit.SECONDS)).isTrue();
			start.countDown();
			assertThat(f1.get(5, TimeUnit.SECONDS)).extracting(ReportGroupSnapshot::id).containsExactly(lowerId, higherId);
			assertThat(f2.get(5, TimeUnit.SECONDS)).extracting(ReportGroupSnapshot::id).containsExactly(lowerId, higherId);
		}
	}

	@Test
	void sampleCommandsInvokeSettleGroupAtCompletion() {
		LifecycleActor actor = LifecycleActor.user(UUID.randomUUID(), Role.ADMIN);
		TransactionTemplate txTemplate = new TransactionTemplate(transactionManager);

		UUID groupId = UUID.randomUUID();
		createdGroupIds.add(groupId);

		txTemplate.executeWithoutResult(status -> sampleLifecycleCommands.createSampleGroup(actor, groupId));
		verify(groupSettler, atLeastOnce()).settleGroup(any(), eq(ReportGroupStatus.SUBMITTED), eq(actor));

		txTemplate.executeWithoutResult(status ->
			sampleLifecycleCommands.transitionSampleGroup(actor, groupId, ReportGroupStatus.RECEIVED)
		);
		verify(groupSettler, atLeastOnce()).settleGroup(any(), eq(ReportGroupStatus.SUBMITTED), eq(actor));
	}

	@Test
	void assertGroupStateChecksAllowedStatesMergedNotFoundAndReportIdUnsupported() {
		UUID groupId = createCommittedGroup();
		UUID mergedTargetId = createCommittedGroup();
		UUID mergedSourceId = UUID.randomUUID();
		createdGroupIds.add(mergedSourceId);

		OffsetDateTime now = OffsetDateTime.ofInstant(Instant.now(), ZoneOffset.UTC);
		jdbcClient.sql("""
			INSERT INTO report_group (id, status, merged_into_id, created_at, updated_at)
			VALUES (:id, 'MERGED', :targetId, :now, :now)
			""")
			.param("id", mergedSourceId)
			.param("targetId", mergedTargetId)
			.param("now", now)
			.update();

		LifecycleActor actor = LifecycleActor.user(UUID.randomUUID(), Role.WARD_OFFICER);
		TransactionTemplate txTemplate = new TransactionTemplate(transactionManager);

		ReportGroupSnapshot valid = txTemplate.execute(status ->
			lifecycleCommands.assertGroupState(actor, groupId, Set.of(ReportGroupStatus.SUBMITTED, ReportGroupStatus.RECEIVED))
		);
		assertThat(valid.status()).isEqualTo(ReportGroupStatus.SUBMITTED);

		assertThatThrownBy(() -> txTemplate.executeWithoutResult(status ->
			lifecycleCommands.assertGroupState(actor, groupId, Set.of(ReportGroupStatus.RECEIVED))
		))
			.isInstanceOf(BusinessException.class)
			.satisfies(ex -> assertThat(((BusinessException) ex).getCode()).isEqualTo(ApiErrorCode.INVALID_STATE));

		assertThatThrownBy(() -> txTemplate.executeWithoutResult(status ->
			lifecycleCommands.assertGroupState(actor, mergedSourceId, Set.of(ReportGroupStatus.RECEIVED))
		))
			.isInstanceOf(BusinessException.class)
			.satisfies(ex -> assertThat(((BusinessException) ex).getCode()).isEqualTo(ApiErrorCode.GROUP_MERGED));

		UUID missingId = UUID.randomUUID();
		assertThatThrownBy(() -> txTemplate.executeWithoutResult(status ->
			lifecycleCommands.assertGroupState(actor, missingId, Set.of(ReportGroupStatus.SUBMITTED))
		))
			.isInstanceOf(BusinessException.class)
			.satisfies(ex -> assertThat(((BusinessException) ex).getCode()).isEqualTo(ApiErrorCode.NOT_FOUND));

		assertThatThrownBy(() -> txTemplate.executeWithoutResult(status ->
			lifecycleCommands.assertGroupState(actor, GroupLookupTarget.byReportId(UUID.randomUUID()), Set.of(ReportGroupStatus.SUBMITTED))
		))
			.isInstanceOf(UnsupportedOperationException.class);

		UUID userId = UUID.randomUUID();
		LifecycleActor fromAuth = LifecycleActor.from(
			new AuthenticatedActor(userId, Role.WARD_OFFICER, ClientType.WEB, UUID.randomUUID())
		);
		assertThat(fromAuth).isEqualTo(LifecycleActor.user(userId, Role.WARD_OFFICER));
	}

	@Test
	void coreLifecycleCommandsFailWithoutActiveTransaction() {
		LifecycleActor actor = LifecycleActor.system();
		UUID groupId = UUID.randomUUID();

		assertThatThrownBy(() -> sampleLifecycleCommands.createSampleGroup(actor, groupId))
			.isInstanceOf(IllegalTransactionStateException.class);
		assertThatThrownBy(() -> lifecycleCommands.assertGroupState(actor, groupId, Set.of(ReportGroupStatus.SUBMITTED)))
			.isInstanceOf(IllegalTransactionStateException.class);
		assertThatThrownBy(() -> sampleLifecycleCommands.transitionSampleGroup(actor, groupId, ReportGroupStatus.RECEIVED))
			.isInstanceOf(IllegalTransactionStateException.class);
	}

	private UUID createCommittedGroup() {
		UUID groupId = UUID.randomUUID();
		createdGroupIds.add(groupId);
		TransactionTemplate txTemplate = new TransactionTemplate(transactionManager);
		txTemplate.executeWithoutResult(status ->
			sampleLifecycleCommands.createSampleGroup(LifecycleActor.user(UUID.randomUUID(), Role.RESIDENT), groupId)
		);
		return groupId;
	}

	private static void awaitLatch(CountDownLatch latch) {
		try {
			if (!latch.await(5, TimeUnit.SECONDS)) {
				throw new IllegalStateException("Timed out waiting on latch");
			}
		}
		catch (InterruptedException ex) {
			Thread.currentThread().interrupt();
			throw new IllegalStateException("Interrupted waiting on latch", ex);
		}
	}
}
