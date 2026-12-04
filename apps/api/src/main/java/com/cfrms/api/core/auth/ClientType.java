package com.cfrms.api.core.auth;

import java.util.Optional;

/**
 * Client surface identifiers carried by {@code X-Client} and stored in {@code session.client_type}
 * (AD-5 rules 2 and 3).
 */
public enum ClientType {

	WEB("web", "web"),
	MINI_APP("mini_app", "Zalo Mini App"),
	MOBILE("mobile", "app mobile");

	private final String wireValue;
	private final String displayName;

	ClientType(String wireValue, String displayName) {
		this.wireValue = wireValue;
		this.displayName = displayName;
	}

	public String wireValue() {
		return wireValue;
	}

	public String displayName() {
		return displayName;
	}

	public boolean usesCookie() {
		return this == WEB;
	}

	public boolean usesBearerToken() {
		return this != WEB;
	}

	public String wrongPlatformMessage() {
		return switch (this) {
			case WEB -> "Tài khoản này dùng WRMS trên web, không dùng trên nền tảng này.";
			case MINI_APP -> "Tài khoản Người dân dùng Zalo Mini App, không dùng trên nền tảng này.";
			case MOBILE -> "Tài khoản Cán bộ phòng ban dùng app mobile, không dùng trên nền tảng này.";
		};
	}

	public static Optional<ClientType> fromWireValue(String value) {
		if (value == null || value.isBlank()) {
			return Optional.empty();
		}
		for (ClientType type : values()) {
			if (type.wireValue.equals(value)) {
				return Optional.of(type);
			}
		}
		return Optional.empty();
	}
}
