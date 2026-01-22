package com.practice.Todo.DTO;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * Response DTO for returning Todo data.
 *
 * This is what we send back to the client.
 * Includes all fields including auto-generated ones (id, timestamps).
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class TodoResponse {

    /**
     * All fields are included in the response.
     * These match what the client needs to see.
     */
    private Long id;
    private String title;
    private String description;
    private Boolean completed;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    /**
     * Factory method to create a response from an entity.
     *
     * This is a STATIC METHOD (belongs to the class, not an instance).
     * It converts Entity -> DTO.
     *
     * Why static?
     * - We can call it without creating an object: TodoResponse.from(entity)
     * - It's a utility method that doesn't need instance state
     *
     * This is the FACTORY PATTERN - encapsulates object creation.
     */
    public static TodoResponse from(com.practice.Todo.entity.Todo todo) {
        // Create a new TodoResponse with data from the Todo entity
        return new TodoResponse(
                todo.getId(),
                todo.getTitle(),
                todo.getDescription(),
                todo.getCompleted(),
                todo.getCreatedAt(),
                todo.getUpdatedAt()
        );
    }
}