package com.cfrms.archfixtures.bad.txnonusecase.modules.a;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class BadDomainService {

	@Transactional
	public void doWork() {
	}
}
