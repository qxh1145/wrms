package com.cfrms.archfixtures.valid.modules.alpha;

import java.time.Instant;
import java.time.LocalDate;

public record AdminAlphaDto(String title, Instant createdAt, LocalDate dueDate) {
}
