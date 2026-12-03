package com.cfrms.archfixtures.bad.springevents.modules.a;

import org.springframework.context.ApplicationEventPublisher;
import org.springframework.context.event.EventListener;

public class BadEventComponent {

	private final ApplicationEventPublisher publisher;

	public BadEventComponent(ApplicationEventPublisher publisher) {
		this.publisher = publisher;
	}

	@EventListener
	public void onEvent(Object event) {
	}
}
