package com.cfrms.api.core.auth;

import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

@Converter
class ClientTypeConverter implements AttributeConverter<ClientType, String> {

	@Override
	public String convertToDatabaseColumn(ClientType attribute) {
		return attribute == null ? null : attribute.wireValue();
	}

	@Override
	public ClientType convertToEntityAttribute(String dbData) {
		if (dbData == null) {
			return null;
		}
		return ClientType.fromWireValue(dbData)
			.orElseThrow(() -> new IllegalArgumentException("Unknown client_type in DB: " + dbData));
	}
}
