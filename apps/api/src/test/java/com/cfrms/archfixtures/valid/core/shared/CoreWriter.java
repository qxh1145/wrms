package com.cfrms.archfixtures.valid.core.shared;

import java.time.Instant;
import java.time.LocalDate;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

@Service
public class CoreWriter {

	@Transactional(propagation = Propagation.MANDATORY)
	public void writeWithinTransaction() {
	}
}

class CoreSharedHelper {
	Instant timestamp;
	LocalDate calendarDate;
}
