package com.practice.Todo.entity;

// Import statements: bringing in classes we need
import jakarta.persistence.*;  // JPA annotations
import jakarta.validation.constraints.NotBlank;  // Validation
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;  // Lombok annotations
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;

/**
 * Entity class representing a Todo item.
 *
 * @Entity tells Spring this class maps to a database table.
 * @Data is Lombok magic - generates getters, setters, toString, equals, hashCode.
 * @NoArgsConstructor generates a constructor with no parameters (required by JPA).
 * @AllArgsConstructor generates a constructor with all fields as parameters.
 */
@Entity  // This is a JPA entity - maps to a database table
@Data  // Lombok: generates getters, setters, toString, equals, hashCode
@NoArgsConstructor  // Lombok: generates no-argument constructor
@AllArgsConstructor  // Lombok: generates constructor with all fields
@Table(name = "todos")  // Optional: specify table name (default would be "todo")
public class Todo {

    /**
     * Primary Key
     *
     * @Id marks this field as the primary key.
     * @GeneratedValue tells JPA to auto-generate this value.
     * GenerationType.IDENTITY means use database's auto-increment feature.
     *
     * Why Long and not long? Long can be null (useful before saving to DB).
     */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * Title field
     *
     * @NotBlank ensures this field is not null, not empty, and not just whitespace.
     * @Size limits the length (good for database column sizing).
     * @Column is optional but explicit - defines database column properties.
     *
     * Why String? In Java, String is immutable and perfect for text data.
     */
    @NotBlank(message = "Title cannot be empty")
    @Size(min = 1, max = 100, message = "Title must be between 1 and 100 characters")
    @Column(nullable = false, length = 100)
    private String title;

    /**
     * Description field
     *
     * @Column(length = 500) creates a VARCHAR(500) in the database.
     * columnDefinition = "TEXT" would create a TEXT column for unlimited length.
     */
    @Size(max = 500, message = "Description cannot exceed 500 characters")
    @Column(length = 500)
    private String description;

    /**
     * Completion status
     *
     * Using Boolean (object) instead of boolean (primitive) because:
     * - Can be null if needed (though we default to false)
     * - More flexible for future changes
     *
     * @Column(nullable = false) means database won't accept null.
     */
    @Column(nullable = false)
    private Boolean completed = false;  // Default value

    /**
     * Creation timestamp
     *
     * @CreationTimestamp is Hibernate magic - automatically sets this when entity is created.
     * @Column(updatable = false) means this field never changes after creation.
     *
     * LocalDateTime is Java 8+ date/time API (better than old Date class).
     */
    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    /**
     * Update timestamp
     *
     * @UpdateTimestamp automatically updates this field whenever entity is modified.
     *
     * Why track timestamps? Auditing, debugging, sorting by recency.
     */
    @UpdateTimestamp
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    /**
     * Business logic method
     *
     * Not all methods need to be getters/setters. This is domain logic.
     * It encapsulates the "mark as complete" behavior.
     */
    public void markAsCompleted() {
        this.completed = true;
    }

    /**
     * Business logic method
     */
    public void markAsIncomplete() {
        this.completed = false;
    }
}
