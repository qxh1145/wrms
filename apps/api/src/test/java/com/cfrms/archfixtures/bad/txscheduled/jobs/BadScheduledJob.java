package com.cfrms.archfixtures.bad.txscheduled.jobs;

import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.transaction.annotation.Transactional;

public class BadScheduledJob {

	@Scheduled(fixedDelay = 1000)
	@Transactional
	public void run() {
	}
}
