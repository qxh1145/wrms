package com.cfrms.archfixtures.bad.nestedreturned.modules.a;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/config")
public class NestedReturnedController {

	@GetMapping
	public ReturnedNestedPayload get() {
		return new ReturnedNestedPayload("ok");
	}

	public record ReturnedNestedPayload(String status) {
	}
}
