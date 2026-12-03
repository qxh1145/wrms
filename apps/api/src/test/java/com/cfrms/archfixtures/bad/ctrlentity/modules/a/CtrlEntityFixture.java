package com.cfrms.archfixtures.bad.ctrlentity.modules.a;

import java.util.List;
import java.util.UUID;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;

@Entity
class SampleEntity {
	@Id
	private UUID id;
}

@RestController
@RequestMapping("/api/v1/admin/items")
class AdminBadEntityController {

	@GetMapping("/direct")
	public SampleEntity direct() {
		return new SampleEntity();
	}

	@GetMapping("/wrapped")
	public ResponseEntity<List<SampleEntity>> wrapped() {
		return ResponseEntity.ok(List.of());
	}
}
