package com.practice.Todo.DTO;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * WHY DTOs (Data Transfer Objects)?
 *
 * 1. SEPARATION OF CONCERNS:
 *    - Entity = How data is stored in database
 *    - DTO = How data is sent/received in API
 *
 * 2. SECURITY:
 *    - Don't expose internal entity structure
 *    - Hide sensitive fields
 *    - Control what users can modify
 *
 * 3. FLEXIBILITY:
 *    - API can change without changing database
 *    - Database can change without breaking API
 *
 * 4. VALIDATION:
 *    - Different validation rules for create vs update
 *    - Control what's required in each operation
 */

/**
 * Request DTO for creating a new Todo.
 *
 * This is what the client sends when creating a todo.
 * Notice: No id, no timestamps - these are auto-generated.
 */
@Data  // Lombok: getters, setters, toString, equals, hashCode
@NoArgsConstructor  // Needed for JSON deserialization
@AllArgsConstructor  // Convenience constructor
public class TodoCreateRequest {

    /**
     * Title is required for creation.
     * @NotBlank ensures it's not empty/null/whitespace.
     */
    @NotBlank(message = "Title is required")
    @Size(min = 1, max = 100, message = "Title must be between 1 and 100 characters")
    private String title;

    /**
     * Description is optional.
     * No @NotBlank, so it can be null or empty.
     */
    @Size(max = 500, message = "Description cannot exceed 500 characters")
    private String description;

    /**
     * Completed status is optional in request.
     * Default will be false if not provided.
     */
    private Boolean completed;
}
