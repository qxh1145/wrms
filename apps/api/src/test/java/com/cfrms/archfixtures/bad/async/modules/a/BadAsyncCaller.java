package com.cfrms.archfixtures.bad.async.modules.a;

import org.springframework.scheduling.annotation.Async;

public class BadAsyncCaller {

	@Async
	public void fireAndForget() {
	}
}
