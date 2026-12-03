package com.cfrms.archfixtures.bad.txnorollback.modules.a;

import org.springframework.transaction.annotation.Transactional;

public class BadNoRollbackUseCase {

	@Transactional(noRollbackFor = RuntimeException.class)
	public void execute() {
	}
}
