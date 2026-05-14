package com.guvi.projects.StockFlow.exception;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class BadRequestExceptionTest {

    @Test
    void constructor_ShouldSetMessage() {
        String errorMessage = "Invalid request parameters";
        BadRequestException exception = new BadRequestException(errorMessage);

        assertEquals(errorMessage, exception.getMessage());
    }

    @Test
    void constructor_ShouldHandleNullMessage() {
        BadRequestException exception = new BadRequestException(null);

        assertNull(exception.getMessage());
    }

    @Test
    void constructor_ShouldHandleEmptyMessage() {
        BadRequestException exception = new BadRequestException("");

        assertEquals("", exception.getMessage());
    }
}