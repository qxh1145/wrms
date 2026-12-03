package com.cfrms.archfixtures.bad.ctrlunprefixed.modules.a;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/admin/groups")
class AdminUnprefixedController {

	@GetMapping
	public PlainSharedDto get() {
		return new PlainSharedDto("x");
	}
}

record PlainSharedDto(String name) {
}
