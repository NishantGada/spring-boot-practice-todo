package com.practice.Todo;

import com.practice.Todo.DTO.ApiResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.HashMap;
import java.util.Map;

/**
 * Global exception handler for the entire application.
 *
 * @RestControllerAdvice:
 * - Applies to all @RestController classes
 * - Intercepts exceptions thrown by controllers
 * - Provides centralized exception handling
 * - Combination of @ControllerAdvice + @ResponseBody
 *
 * WHY GLOBAL EXCEPTION HANDLING?
 *
 * 1. CONSISTENCY:
 *    - All errors return the same response structure
 *    - Clients know what to expect
 *
 * 2. DRY (Don't Repeat Yourself):
 *    - Exception handling logic in one place
 *    - Controllers don't need try-catch blocks
 *
 * 3. SEPARATION OF CONCERNS:
 *    - Controllers focus on happy path
 *    - Exception handler deals with errors
 *
 * 4. CLEANER CODE:
 *    - No clutter in business logic
 *    - Easy to maintain and test
 *
 * HOW IT WORKS:
 * 1. Exception is thrown in controller/service
 * 2. Spring catches it before returning to client
 * 3. Looks for @ExceptionHandler method matching exception type
 * 4. Calls the handler method
 * 5. Returns handler's response to client
 */
@RestControllerAdvice  // Global exception handling for REST controllers
@Slf4j  // Logging
public class GlobalExceptionHandler {

    /**
     * Handle validation errors.
     *
     * @ExceptionHandler: Tells Spring to call this method when specified exception occurs
     *
     * MethodArgumentNotValidException:
     * - Thrown when @Valid fails in controller
     * - Contains details about which fields failed validation
     *
     * FLOW:
     * 1. Client sends invalid data (e.g., empty title)
     * 2. @Valid annotation triggers validation
     * 3. Validation fails
     * 4. MethodArgumentNotValidException is thrown
     * 5. Spring routes to this handler
     * 6. We extract field errors and return 400 Bad Request
     *
     * Example response (400 Bad Request):
     * {
     *   "success": false,
     *   "message": "Validation failed",
     *   "data": {
     *     "title": "Title cannot be empty",
     *     "description": "Description cannot exceed 500 characters"
     *   }
     * }
     */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ApiResponse<Map<String, String>>> handleValidationErrors(
            MethodArgumentNotValidException ex) {

        // Log the validation error
        log.error("Validation error: {}", ex.getMessage());

        // Extract field errors into a map
        // Map<fieldName, errorMessage>
        Map<String, String> errors = new HashMap<>();

        // Loop through all field errors
        // getBindingResult() contains validation results
        // getAllErrors() returns list of all errors
        ex.getBindingResult().getAllErrors().forEach((error) -> {
            // Cast to FieldError to get field name
            String fieldName = ((FieldError) error).getField();
            // Get the error message from the annotation
            String errorMessage = error.getDefaultMessage();
            // Add to map
            errors.put(fieldName, errorMessage);
        });

        // Return 400 Bad Request with validation errors
        return ResponseEntity
                .status(HttpStatus.BAD_REQUEST)  // 400
                .body(ApiResponse.success("Validation failed", errors));
    }

    /**
     * Handle generic runtime exceptions.
     *
     * RuntimeException:
     * - Base class for unchecked exceptions
     * - Includes NullPointerException, IllegalArgumentException, etc.
     * - We throw it in service when todo not found
     *
     * In production, you'd create custom exceptions:
     * - TodoNotFoundException
     * - DuplicateTodoException
     * - etc.
     *
     * And have separate handlers for each.
     *
     * Example response (404 Not Found):
     * {
     *   "success": false,
     *   "message": "Todo not found with id: 999",
     *   "data": null
     * }
     */
    @ExceptionHandler(RuntimeException.class)
    public ResponseEntity<ApiResponse<Void>> handleRuntimeException(
            RuntimeException ex) {

        // Log the full stack trace (important for debugging)
        log.error("Runtime exception occurred", ex);

        // Determine status code based on error message
        // This is a simple approach; production code would use custom exceptions
        HttpStatus status = ex.getMessage().contains("not found")
                ? HttpStatus.NOT_FOUND  // 404
                : HttpStatus.INTERNAL_SERVER_ERROR;  // 500

        // Return error response
        return ResponseEntity
                .status(status)
                .body(ApiResponse.error(ex.getMessage()));
    }

    /**
     * Catch-all handler for unexpected exceptions.
     *
     * Exception.class catches EVERYTHING (checked and unchecked).
     * This is your safety net.
     *
     * In production:
     * - Log full details
     * - Don't expose internal error details to client
     * - Return generic message
     * - Alert monitoring system
     *
     * Example response (500 Internal Server Error):
     * {
     *   "success": false,
     *   "message": "An unexpected error occurred",
     *   "data": null
     * }
     */
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ApiResponse<Void>> handleGenericException(
            Exception ex) {

        // Log with full stack trace
        log.error("Unexpected error occurred", ex);

        // Return generic error (don't expose internal details)
        return ResponseEntity
                .status(HttpStatus.INTERNAL_SERVER_ERROR)  // 500
                .body(ApiResponse.error("An unexpected error occurred"));
    }
}

/**
 * EXCEPTION HANDLING BEST PRACTICES:
 *
 * 1. CUSTOM EXCEPTIONS:
 *    Create specific exception classes for your domain:
 *    - TodoNotFoundException extends RuntimeException
 *    - InvalidTodoStatusException extends RuntimeException
 *
 * 2. EXCEPTION HIERARCHY:
 *    Handle specific exceptions first, then generic ones.
 *    Spring matches most specific handler first.
 *
 * 3. LOGGING:
 *    Always log exceptions with stack traces.
 *    Use appropriate log levels (ERROR for exceptions).
 *
 * 4. CLIENT-FRIENDLY MESSAGES:
 *    Don't expose internal details or stack traces to clients.
 *    Provide actionable error messages.
 *
 * 5. STATUS CODES:
 *    Use appropriate HTTP status codes:
 *    - 400: Bad request (validation errors)
 *    - 404: Resource not found
 *    - 409: Conflict (e.g., duplicate)
 *    - 500: Server error
 *
 * 6. CONSISTENT RESPONSE STRUCTURE:
 *    All errors follow same ApiResponse structure.
 *    Makes it easy for clients to handle errors.
 *
 * EXAMPLE CUSTOM EXCEPTION:
 *
 * @ResponseStatus(HttpStatus.NOT_FOUND)
 * public class TodoNotFoundException extends RuntimeException {
 *     public TodoNotFoundException(Long id) {
 *         super("Todo not found with id: " + id);
 *     }
 * }
 */
