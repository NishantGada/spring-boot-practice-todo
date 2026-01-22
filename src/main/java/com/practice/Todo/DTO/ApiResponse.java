package com.practice.Todo.DTO;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Generic API response wrapper.
 *
 * Wraps all responses in a consistent structure.
 *
 * Example success response:
 * {
 *   "success": true,
 *   "message": "Todo created successfully",
 *   "data": { ... todo data ... }
 * }
 *
 * Example error response:
 * {
 *   "success": false,
 *   "message": "Todo not found",
 *   "data": null
 * }
 *
 * Why?
 * - Consistent API structure
 * - Client always knows what to expect
 * - Easy to handle success/error cases
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class ApiResponse<T> {

    /**
     * Generic type T allows this to work with any data type.
     *
     * ApiResponse<TodoResponse> - wraps a single todo
     * ApiResponse<List<TodoResponse>> - wraps a list of todos
     * ApiResponse<String> - wraps a simple message
     */
    private Boolean success;
    private String message;
    private T data;  // Generic type - can be anything

    /**
     * Static factory methods for common responses.
     *
     * These make it easy to create responses without remembering the structure.
     */

    /**
     * Create a success response with data.
     */
    public static <T> ApiResponse<T> success(String message, T data) {
        return new ApiResponse<>(true, message, data);
    }

    /**
     * Create a success response without data.
     */
    public static <T> ApiResponse<T> success(String message) {
        return new ApiResponse<>(true, message, null);
    }

    /**
     * Create an error response.
     */
    public static <T> ApiResponse<T> error(String message) {
        return new ApiResponse<>(false, message, null);
    }
}