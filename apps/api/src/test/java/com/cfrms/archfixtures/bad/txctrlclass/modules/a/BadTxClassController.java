package com.cfrms.archfixtures.bad.txctrlclass.modules.a;

import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@Transactional
@RequestMapping("/api/v1/config")
public class BadTxClassController {

	@GetMapping
	public void ok() {
	}
}
