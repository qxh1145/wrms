package com.cfrms.archfixtures.bad.txnorollbackname.modules.a;

import org.springframework.transaction.annotation.Transactional;

public class BadNoRollbackNameUseCase {

	@Transactional(noRollbackForClassName = "java.lang.RuntimeException")
	public void execute() {
	}
}
