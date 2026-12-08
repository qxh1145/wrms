package com.cfrms.api.jobs;

import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

interface JobRunRepository extends JpaRepository<JobRunEntity, UUID> {
}
