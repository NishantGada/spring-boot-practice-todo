package com.practice.Todo.DTO;

import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Request DTO for updating an existing Todo.
 *
 * Why separate from Create?
 * - All fields are optional in updates (partial updates)
 * - You might want to update just title, just description, or just status
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class TodoUpdateRequest {

    /**
     * All fields are optional for updates.
     * We only update fields that are provided (not null).
     *
     * No @NotBlank here because fields are optional.
     */
    @Size(min = 1, max = 100, message = "Title must be between 1 and 100 characters")
    private String title;

    @Size(max = 500, message = "Description cannot exceed 500 characters")
    private String description;

    private Boolean completed;
}