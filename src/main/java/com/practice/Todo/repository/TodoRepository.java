package com.practice.Todo.repository;

import com.practice.Todo.entity.Todo;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * Repository interface for Todo entity.
 *
 * WHY AN INTERFACE?
 * We only define method signatures. Spring Data JPA creates the implementation
 * automatically at runtime. This is called "Spring Magic" or "Proxy Pattern".
 *
 * @Repository tells Spring this is a data access component.
 *
 * EXTENDS JpaRepository:
 * JpaRepository<Todo, Long> means:
 * - Todo: The entity type we're managing
 * - Long: The type of the primary key (id field)
 *
 * JpaRepository provides built-in methods:
 * - save(Todo todo)
 * - findById(Long id)
 * - findAll()
 * - deleteById(Long id)
 * - count()
 * - existsById(Long id)
 * - and many more!
 */
@Repository  // Marks this as a Spring Data repository
public interface TodoRepository extends JpaRepository<Todo, Long> {

    /**
     * Custom query method to find todos by completion status.
     *
     * SPRING DATA JPA MAGIC:
     * Spring parses the method name and generates SQL automatically!
     *
     * Method naming convention:
     * - findBy: SELECT query
     * - Completed: Field name to filter by
     *
     * Generated SQL:
     * SELECT * FROM todos WHERE completed = ?
     *
     * Why this works:
     * 1. Spring sees "findBy" prefix
     * 2. Spring sees "Completed" (matches Todo.completed field)
     * 3. Spring generates the query automatically
     *
     * Return type List<Todo> means it can return multiple results.
     */
    List<Todo> findByCompleted(Boolean completed);

    /**
     * Find todos by title containing a keyword (case-insensitive search).
     *
     * Method naming:
     * - findBy: SELECT query
     * - Title: Field to search
     * - ContainingIgnoreCase: LIKE '%keyword%' with case-insensitive search
     *
     * Generated SQL:
     * SELECT * FROM todos WHERE LOWER(title) LIKE LOWER('%keyword%')
     *
     * This is useful for search functionality.
     */
    List<Todo> findByTitleContainingIgnoreCase(String keyword);

    /**
     * Find todos by title containing keyword AND completion status.
     *
     * Method naming:
     * - And: Combines conditions with AND operator
     *
     * Generated SQL:
     * SELECT * FROM todos
     * WHERE LOWER(title) LIKE LOWER('%keyword%')
     * AND completed = ?
     *
     * You can also use:
     * - Or: For OR conditions
     * - OrderBy: For sorting
     * - Between: For range queries
     * - LessThan, GreaterThan: For comparisons
     */
    List<Todo> findByTitleContainingIgnoreCaseAndCompleted(
            String keyword,
            Boolean completed
    );

    /**
     * Count todos by completion status.
     *
     * Generated SQL:
     * SELECT COUNT(*) FROM todos WHERE completed = ?
     *
     * Why Long return type? count() returns a number, Long is standard for counts.
     */
    Long countByCompleted(Boolean completed);

    // NOTE: If you need complex queries that can't be expressed with method names,
    // you can use @Query annotation with JPQL or native SQL:
    //
    // @Query("SELECT t FROM Todo t WHERE t.completed = :completed ORDER BY t.createdAt DESC")
    // List<Todo> findCompletedTodosSortedByDate(@Param("completed") Boolean completed);
}
