package com.cfrms.archfixtures.valid.modules.beta;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.cfrms.archfixtures.valid.core.shared.CoreWriter;

@Service
public class BetaUseCase {

	private final CoreWriter coreWriter;

	public BetaUseCase(CoreWriter coreWriter) {
		this.coreWriter = coreWriter;
	}

	@Transactional
	public void run() {
		coreWriter.writeWithinTransaction();
	}
}
