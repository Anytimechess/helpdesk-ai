package com.helpdeskai.common.util;

import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

/** Shared pagination helper methods across modules. */
public final class PaginationUtils {

	private PaginationUtils() {
	}

	/** Clamps page size into {@code [1, maxPageSize]} to guard against oversized list queries. */
	public static Pageable clampPageSize(Pageable pageable, int maxPageSize) {
		int safeSize = Math.min(Math.max(pageable.getPageSize(), 1), maxPageSize);
		return PageRequest.of(pageable.getPageNumber(), safeSize, pageable.getSort());
	}
}
