package com.cfrms.api.core.auth;

import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

interface CredentialRepository extends JpaRepository<CredentialEntity, UUID> {
}
