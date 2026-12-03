package com.cfrms.api.core.db;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.TimeZone;

import javax.sql.DataSource;

import org.flywaydb.core.Flyway;
import org.flywaydb.core.api.MigrationInfo;
import org.flywaydb.core.api.MigrationState;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.core.env.Environment;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.orm.jpa.JpaTransactionManager;

import com.cfrms.api.TestcontainersConfiguration;
import com.zaxxer.hikari.HikariDataSource;

@Import(TestcontainersConfiguration.class)
@SpringBootTest
class DatabaseInfrastructureIT {

	@Autowired
	private Environment environment;

	@Autowired
	private DataSource dataSource;

	@Autowired
	private Flyway flyway;

	@Autowired
	private PlatformTransactionManager transactionManager;

	@Autowired
	private JdbcTemplate jdbcTemplate;

	@Test
	void jvmDefaultTimezoneIsUtc() {
		assertThat(TimeZone.getDefault().getID()).isEqualTo("UTC");
	}

	@Test
	void jpaAndFlywayPropertiesMatchArchitecture() {
		assertThat(environment.getProperty("spring.jpa.open-in-view", Boolean.class)).isFalse();
		assertThat(environment.getProperty("spring.jpa.hibernate.ddl-auto")).isEqualTo("validate");
		assertThat(environment.getProperty("spring.flyway.enabled", Boolean.class)).isTrue();
		assertThat(environment.getProperty("spring.flyway.out-of-order", Boolean.class)).isTrue();
		assertThat(environment.getProperty("spring.flyway.locations")).isEqualTo("classpath:db/migration");
	}

	@Test
	void transactionManagerIsJpaTransactionManager() {
		assertThat(transactionManager).isInstanceOf(JpaTransactionManager.class);
	}

	@Test
	void hikariConnectionAcquisitionTimeoutIsFinite() {
		assertThat(dataSource).isInstanceOf(HikariDataSource.class);
		HikariDataSource hikari = (HikariDataSource) dataSource;
		assertThat(hikari.getConnectionTimeout()).isEqualTo(5000L);
	}

	@Test
	void postgresMajorVersionIs18() {
		String serverVersion = jdbcTemplate.queryForObject("SHOW server_version", String.class);
		assertThat(serverVersion).isNotBlank().startsWith("18");
		assertThat(jdbcTemplate.queryForObject("SELECT 1", Integer.class)).isEqualTo(1);
	}

	@Test
	void postgresSessionTimezoneIsUtc() {
		String timeZone = jdbcTemplate.queryForObject("SHOW TimeZone", String.class);
		assertThat(timeZone).isEqualToIgnoringCase("UTC");
	}

	@Test
	void postgresLockTimeoutIsConfigured() {
		String lockTimeout = jdbcTemplate.queryForObject("SHOW lock_timeout", String.class);
		assertThat(lockTimeout).isEqualTo("5s");
	}

	@Test
	void flywayBootstrapMigrationAppliedSuccessfully() {
		MigrationInfo current = flyway.info().current();
		assertThat(current).isNotNull();
		assertThat(current.getState()).isEqualTo(MigrationState.SUCCESS);

		MigrationInfo[] appliedInfos = flyway.info().applied();
		assertThat(appliedInfos)
			.anySatisfy(info -> {
				assertThat(info.getVersion().getVersion()).isEqualTo("202611252140");
				assertThat(info.getState()).isEqualTo(MigrationState.SUCCESS);
			});

		Integer applied = jdbcTemplate.queryForObject(
			"""
			SELECT COUNT(*) FROM flyway_schema_history
			WHERE version = '202611252140' AND success = true
			""",
			Integer.class);
		assertThat(applied).isEqualTo(1);
	}
}
