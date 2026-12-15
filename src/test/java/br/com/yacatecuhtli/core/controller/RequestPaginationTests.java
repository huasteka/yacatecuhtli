package br.com.yacatecuhtli.core.controller;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class RequestPaginationTests {

    @Test
    public void shouldKeepPageSettingsWithinLimits() {
        assertEquals(1, new RequestPagination(0, -1).getPageSize());
        assertEquals(0, new RequestPagination(0, -1).getCurrentPage());
        assertEquals(100, new RequestPagination(100_000, 3).getPageSize());
        assertEquals(3, new RequestPagination(100_000, 3).getCurrentPage());
        assertEquals(10, new RequestPagination().getPageSize());
    }

}
