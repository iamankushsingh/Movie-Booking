package com.moviebooking.dto;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("API Response DTO Tests")
class ApiResponseTest {

    @Test
    @DisplayName("Should create successful response with message and data")
    void testSuccessResponseWithData() {
        String message = "Success";
        Object data = "test data";
        
        ApiResponse response = ApiResponse.success(message, data);
        
        assertTrue(response.isSuccess());
        assertEquals(message, response.getMessage());
        assertEquals(data, response.getData());
    }

    @Test
    @DisplayName("Should create successful response with message only")
    void testSuccessResponseMessageOnly() {
        String message = "Success";
        
        ApiResponse response = ApiResponse.success(message);
        
        assertTrue(response.isSuccess());
        assertEquals(message, response.getMessage());
        assertNull(response.getData());
    }

    @Test
    @DisplayName("Should create error response")
    void testErrorResponse() {
        String message = "Error";
        
        ApiResponse response = ApiResponse.error(message);
        
        assertFalse(response.isSuccess());
        assertEquals(message, response.getMessage());
        assertNull(response.getData());
    }

    @Test
    @DisplayName("Should create response with constructor")
    void testConstructorWithAllParams() {
        boolean success = false;
        String message = "Test message";
        Object data = "test data";
        
        ApiResponse response = new ApiResponse(success, message, data);
        
        assertFalse(response.isSuccess());
        assertEquals(message, response.getMessage());
        assertEquals(data, response.getData());
    }

    @Test
    @DisplayName("Should set and get properties")
    void testSettersAndGetters() {
        ApiResponse response = new ApiResponse();
        
        response.setSuccess(true);
        response.setMessage("Updated");
        response.setData("new data");
        
        assertTrue(response.isSuccess());
        assertEquals("Updated", response.getMessage());
        assertEquals("new data", response.getData());
    }

    @Test
    @DisplayName("Should create empty response")
    void testEmptyConstructor() {
        ApiResponse response = new ApiResponse();
        
        assertFalse(response.isSuccess());
        assertNull(response.getMessage());
        assertNull(response.getData());
    }

    @Test
    @DisplayName("Should handle null data")
    void testNullData() {
        ApiResponse response = new ApiResponse(true, "message", null);
        
        assertTrue(response.isSuccess());
        assertEquals("message", response.getMessage());
        assertNull(response.getData());
    }

    @Test
    @DisplayName("Should handle different data types")
    void testDifferentDataTypes() {
        ApiResponse stringResponse = ApiResponse.success("msg", "string");
        ApiResponse intResponse = ApiResponse.success("msg", 123);
        ApiResponse boolResponse = ApiResponse.success("msg", true);
        
        assertEquals("string", stringResponse.getData());
        assertEquals(123, intResponse.getData());
        assertEquals(true, boolResponse.getData());
    }
}
