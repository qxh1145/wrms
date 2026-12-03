package com.cfrms.archfixtures.bad.txrequiresnew.modules.a;

import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

public class BadRequiresNewUseCase {

	@Transactional(propagation = Propagation.REQUIRES_NEW)
	public void execute() {
	}
}
