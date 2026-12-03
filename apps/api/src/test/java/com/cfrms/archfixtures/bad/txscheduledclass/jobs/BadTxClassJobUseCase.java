package com.cfrms.archfixtures.bad.txscheduledclass.jobs;

import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.transaction.annotation.Transactional;

@Transactional
public class BadTxClassJobUseCase {

	@Scheduled(fixedDelay = 1000)
	public void run() {
	}
}
