package com.cfrms.api.modules.accounts;

import java.time.Clock;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.cfrms.api.core.auth.AuthenticatedActor;
import com.cfrms.api.core.auth.CredentialService;
import com.cfrms.api.core.auth.CredentialSnapshot;
import com.cfrms.api.core.auth.Role;
import com.cfrms.api.core.error.ApiErrorCode;
import com.cfrms.api.core.error.ApiErrorField;
import com.cfrms.api.core.error.ApiErrorMessages;
import com.cfrms.api.core.error.BusinessException;
import com.cfrms.api.core.history.HistoryActor;
import com.cfrms.api.core.history.HistoryEventPayload;
import com.cfrms.api.core.history.HistoryService;
import com.cfrms.api.core.storage.StorageService;

/**
 * Updates the current authenticated user's own profile fields (Story 1.7).
 * {@code RESIDENT} may only update {@code fullName}; staff roles may update
 * {@code fullName}, {@code dateOfBirth}, {@code yearOfBirth}, {@code phone}, and {@code email}.
 * Records only changed field names (never raw PII) in {@code history_event}.
 */
@Service
public class UpdateMeUseCase {

	private static final ZoneId PROFILE_ZONE = ZoneId.of("Asia/Ho_Chi_Minh");

	private final UserRepository userRepository;
	private final CredentialService credentialService;
	private final StaffUnitLookupReader unitLookupReader;
	private final StorageService storageService;
	private final HistoryService historyService;
	private final Clock clock;

	UpdateMeUseCase(
		UserRepository userRepository,
		CredentialService credentialService,
		StaffUnitLookupReader unitLookupReader,
		StorageService storageService,
		HistoryService historyService,
		Clock clock
	) {
		this.userRepository = userRepository;
		this.credentialService = credentialService;
		this.unitLookupReader = unitLookupReader;
		this.storageService = storageService;
		this.historyService = historyService;
		this.clock = clock;
	}

	@Transactional
	public MeResponse updateMe(AuthenticatedActor actor, UpdateMeRequest request) {
		Objects.requireNonNull(actor, "actor");
		UserEntity user = userRepository.findByIdForUpdate(actor.userId())
			.orElseThrow(() -> new BusinessException(ApiErrorCode.UNAUTHENTICATED, ApiErrorMessages.UNAUTHENTICATED));

		List<ApiErrorField> errors = new ArrayList<>();
		String fullName = AdminUserSupport.validateFullName(request.getFullName(), errors);

		if (user.getRole() == Role.RESIDENT) {
			if (request.hasDateOfBirth()) {
				errors.add(new ApiErrorField("dateOfBirth", "Người dân không thể cập nhật ngày sinh tại đây."));
			}
			if (request.hasYearOfBirth()) {
				errors.add(new ApiErrorField("yearOfBirth", "Người dân không thể cập nhật năm sinh tại đây."));
			}
			if (request.hasPhone()) {
				errors.add(new ApiErrorField("phone", "Người dân đổi số điện thoại qua luồng đăng ký."));
			}
			if (request.hasEmail()) {
				errors.add(new ApiErrorField("email", "Người dân không thể cập nhật email tại đây."));
			}
			AdminUserSupport.throwIfInvalid(errors);

			if (!Objects.equals(user.getFullName(), fullName)) {
				user.updateFullName(fullName);
				userRepository.saveAndFlush(user);
				historyService.recordAccount(
					HistoryActor.user(actor.userId()),
					new HistoryEventPayload.AccountProfileUpdatedPayload(user.getId(), List.of("fullName"))
				);
			}
		}
		else {
			LocalDate today = LocalDate.now(clock.withZone(PROFILE_ZONE));
			int currentYear = today.getYear();
			LocalDate dateOfBirth = user.getDateOfBirth();
			Integer yearOfBirth = user.getYearOfBirth();

			if (request.hasDateOfBirth() && request.hasYearOfBirth()) {
				LocalDate requestedDate = AdminUserSupport.validateDateOfBirth(request.getDateOfBirth(), today, errors);
				Integer requestedYear = AdminUserSupport.validateYearOfBirth(request.getYearOfBirth(), currentYear, errors);
				if (requestedDate != null && requestedYear != null && requestedDate.getYear() != requestedYear) {
					errors.add(new ApiErrorField("dateOfBirth", "Ngày sinh và năm sinh không khớp."));
				}
				dateOfBirth = requestedDate;
				yearOfBirth = requestedDate != null ? requestedDate.getYear() : requestedYear;
			}
			else if (request.hasDateOfBirth()) {
				LocalDate requestedDate = AdminUserSupport.validateDateOfBirth(request.getDateOfBirth(), today, errors);
				dateOfBirth = requestedDate;
				yearOfBirth = requestedDate != null ? requestedDate.getYear() : null;
			}
			else if (request.hasYearOfBirth()) {
				Integer requestedYear = AdminUserSupport.validateYearOfBirth(request.getYearOfBirth(), currentYear, errors);
				yearOfBirth = requestedYear;
				if (requestedYear == null || (dateOfBirth != null && dateOfBirth.getYear() != requestedYear)) {
					dateOfBirth = null;
				}
			}

			String phone = request.hasPhone()
				? AdminUserSupport.validatePhone(request.getPhone(), errors)
				: user.getPhone();
			String email = request.hasEmail()
				? AdminUserSupport.validateEmail(request.getEmail(), errors)
				: user.getEmail();
			AdminUserSupport.throwIfInvalid(errors);

			List<String> changedFields = new ArrayList<>(5);
			if (!Objects.equals(user.getFullName(), fullName)) {
				changedFields.add("fullName");
			}
			if (!Objects.equals(user.getDateOfBirth(), dateOfBirth)) {
				changedFields.add("dateOfBirth");
			}
			if (!Objects.equals(user.getYearOfBirth(), yearOfBirth)) {
				changedFields.add("yearOfBirth");
			}
			if (!Objects.equals(user.getPhone(), phone)) {
				changedFields.add("phone");
			}
			if (!Objects.equals(user.getEmail(), email)) {
				changedFields.add("email");
			}
			if (!changedFields.isEmpty()) {
				user.updateOwnProfile(fullName, yearOfBirth, dateOfBirth, phone, email);
				userRepository.saveAndFlush(user);
				historyService.recordAccount(
					HistoryActor.user(actor.userId()),
					new HistoryEventPayload.AccountProfileUpdatedPayload(user.getId(), changedFields)
				);
			}
		}

		boolean mustChangePassword = credentialService.findCredential(user.getId())
			.map(CredentialSnapshot::mustChangePassword)
			.orElse(false);
		return AdminUserSupport.toMeResponse(user, mustChangePassword, unitLookupReader, storageService);
	}
}
