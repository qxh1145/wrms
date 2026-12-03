package com.cfrms.archfixtures.bad.txctrlmethod.modules.a;

import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/config")
public class BadTxMethodController {

	@PostMapping
	@Transactional
	public void post() {
	}
}
