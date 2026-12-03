package com.cfrms.archfixtures.bad.ctrlwrongprefix.modules.a;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/admin/groups")
class AdminWrongPrefixController {

	@GetMapping
	public OfficerOtherDto get() {
		return new OfficerOtherDto("x");
	}
}

record OfficerOtherDto(String name) {
}
