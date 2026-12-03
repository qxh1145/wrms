package com.cfrms.archfixtures.bad.ctrlsharedaudience.modules.a;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/config")
class SharedReturningAudienceController {

	@GetMapping
	public ResidentBadDto get() {
		return new ResidentBadDto("x");
	}
}

record ResidentBadDto(String name) {
}
