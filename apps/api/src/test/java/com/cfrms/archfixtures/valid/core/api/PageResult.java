package com.cfrms.archfixtures.valid.core.api;

import java.util.List;

public record PageResult<T>(int page, int pageSize, List<T> items, long total) {
}
