package com.guvi.projects.StockFlow.exception;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ResourceNotFoundExceptionTest {

    @Test
    void constructor_ShouldSetMessage() {
        String errorMessage = "Product not found with id 123";
        ResourceNotFoundException exception = new ResourceNotFoundException(errorMessage);

        assertEquals(errorMessage, exception.getMessage());
    }

    @Test
    void constructor_ShouldHandleNullMessage() {
        ResourceNotFoundException exception = new ResourceNotFoundException(null);

        assertNull(exception.getMessage());
    }

    @Test
    void constructor_ShouldHandleEmptyMessage() {
        ResourceNotFoundException exception = new ResourceNotFoundException("");

        assertEquals("", exception.getMessage());
    }
}