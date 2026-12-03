package com.cfrms.archfixtures.bad.datetimedto.modules.a;

import java.time.LocalDateTime;
import java.util.List;

public record BadDateTimeDto(List<LocalDateTime> timestamps) {
}
