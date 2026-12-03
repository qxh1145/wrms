package com.cfrms.archfixtures.valid.modules.alpha;

import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

import org.springframework.data.repository.Repository;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.cfrms.archfixtures.valid.core.api.PageResult;
import com.cfrms.archfixtures.valid.core.shared.CoreWriter;
import com.cfrms.archfixtures.valid.integrations.ai.AiAnalyzeRequest;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;

@Entity
class AlphaEntity {

	@Id
	private UUID id;

	private Instant createdAt;
}

interface AlphaRepository extends Repository<AlphaEntity, UUID> {
}

@Service
class AlphaUseCase {

	private final AlphaRepository repository;
	private final CoreWriter coreWriter;

	AlphaUseCase(AlphaRepository repository, CoreWriter coreWriter) {
		this.repository = repository;
		this.coreWriter = coreWriter;
	}

	@Transactional
	public InternalAlphaResult execute(AiAnalyzeRequest ignored) {
		coreWriter.writeWithinTransaction();
		return new InternalAlphaResult(UUID.randomUUID());
	}

	// Internal nested record not named *Dto/*Request/*Response and not exposed on HTTP API.
	record InternalAlphaResult(UUID id) {
	}
}

@RestController
@RequestMapping("/api/v1/admin/alpha")
class AdminAlphaController {

	@GetMapping
	public ResponseEntity<PageResult<AdminAlphaDto>> list() {
		return ResponseEntity.ok(new PageResult<>(1, 20, List.of(), 0));
	}

	@PostMapping
	public AdminAlphaDto create(@RequestBody AdminAlphaRequest request) {
		return new AdminAlphaDto(request.title(), Instant.now(), LocalDate.now());
	}
}

@RestController
@RequestMapping("/api/v1/config")
class SharedConfigController {

	@GetMapping
	public ResponseEntity<SharedConfigResponse> config() {
		return ResponseEntity.ok(new SharedConfigResponse("1.0"));
	}
}
