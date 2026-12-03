package com.cfrms.archfixtures.bad.txmandatoryoutside.modules.a;

import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

public class BadMandatoryInModuleUseCase {

	@Transactional(propagation = Propagation.MANDATORY)
	public void run() {
	}
}
