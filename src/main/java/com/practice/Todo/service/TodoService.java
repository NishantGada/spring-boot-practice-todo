package com.practice.Todo.service;

import com.practice.Todo.DTO.TodoCreateRequest;
import com.practice.Todo.DTO.TodoResponse;
import com.practice.Todo.DTO.TodoUpdateRequest;
import com.practice.Todo.entity.Todo;
import com.practice.Todo.repository.TodoRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

/**
 * Service class for Todo business logic.
 *
 * WHY A SERVICE LAYER?
 *
 * 1. BUSINESS LOGIC:
 *    - Controllers handle HTTP (request/response)
 *    - Services handle business rules
 *    - Repositories handle data access
 *
 * 2. REUSABILITY:
 *    - Multiple controllers can use the same service
 *    - Logic isn't duplicated
 *
 * 3. TESTABILITY:
 *    - Easy to test business logic without HTTP layer
 *    - Can mock the repository
 *
 * 4. TRANSACTIONS:
 *    - Services manage database transactions
 *    - Ensures data consistency
 *
 * @Service tells Spring this is a service component.
 * @Slf4j is Lombok magic - creates a logger instance automatically.
 * @RequiredArgsConstructor is Lombok magic - creates constructor for final fields.
 */
@Service  // Marks this as a Spring service component
@Slf4j  // Creates a logger: log.info(), log.error(), etc.
@RequiredArgsConstructor  // Creates constructor for final fields (dependency injection)
public class TodoService {

    /**
     * Dependency injection via constructor.
     *
     * WHY FINAL?
     * - Immutable reference (can't be reassigned)
     * - Required at construction (must be provided)
     * - Thread-safe
     *
     * WHY CONSTRUCTOR INJECTION?
     * - Best practice (over @Autowired field injection)
     * - Makes dependencies explicit
     * - Easier to test (can pass mock in constructor)
     *
     * @RequiredArgsConstructor creates this constructor automatically:
     * public TodoService(TodoRepository todoRepository) {
     *     this.todoRepository = todoRepository;
     * }
     */
    private final TodoRepository todoRepository;

    /**
     * Create a new todo.
     *
     * @Transactional ensures this method runs in a database transaction.
     * If anything fails, changes are rolled back.
     *
     * FLOW:
     * 1. Create new Todo entity
     * 2. Set fields from request
     * 3. Set default for completed if not provided
     * 4. Save to database (generates id and timestamps)
     * 5. Convert entity to response DTO
     * 6. Return response
     *
     * Why log?
     * - Debugging
     * - Monitoring
     * - Audit trail
     */
    @Transactional  // Database transaction management
    public TodoResponse createTodo(TodoCreateRequest request) {
        // Log the operation (good practice for debugging)
        log.info("Creating new todo with title: {}", request.getTitle());

        // Create new entity
        Todo todo = new Todo();
        todo.setTitle(request.getTitle());
        todo.setDescription(request.getDescription());

        // Set default if not provided
        // != null checks if the field was provided in the request
        todo.setCompleted(request.getCompleted() != null
                ? request.getCompleted()
                : false);

        // Save to database
        // save() returns the saved entity (with generated id and timestamps)
        Todo savedTodo = todoRepository.save(todo);

        log.info("Todo created successfully with id: {}", savedTodo.getId());

        // Convert entity to response DTO
        return TodoResponse.from(savedTodo);
    }

    /**
     * Get all todos.
     *
     * @Transactional(readOnly = true) optimizes for read operations.
     *
     * STREAM API:
     * - findAll() returns List<Todo>
     * - .stream() converts to a Stream (for functional operations)
     * - .map() transforms each Todo to TodoResponse
     * - .collect() gathers results into a List
     *
     * This is FUNCTIONAL PROGRAMMING style (common in modern Java).
     */
    @Transactional(readOnly = true)  // Optimization for read-only operations
    public List<TodoResponse> getAllTodos() {
        log.info("Fetching all todos");

        // Get all todos from database
        List<Todo> todos = todoRepository.findAll();

        log.info("Found {} todos", todos.size());

        // Convert list of entities to list of DTOs
        // METHOD REFERENCE: TodoResponse::from is shorthand for todo -> TodoResponse.from(todo)
        return todos.stream()
                .map(TodoResponse::from)  // Transform each Todo to TodoResponse
                .collect(Collectors.toList());  // Collect into a List
    }

    /**
     * Get a single todo by id.
     *
     * findById() returns Optional<Todo> (might not exist).
     *
     * OPTIONAL:
     * - Container that may or may not contain a value
     * - Avoids NullPointerException
     * - Forces you to handle "not found" case
     *
     * .orElseThrow() throws exception if todo not found.
     */
    @Transactional(readOnly = true)
    public TodoResponse getTodoById(Long id) {
        log.info("Fetching todo with id: {}", id);

        // Find by id, throw exception if not found
        // Lambda expression: () -> ... is a function that creates the exception
        Todo todo = todoRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Todo not found with id: " + id));

        return TodoResponse.from(todo);
    }

    /**
     * Update an existing todo.
     *
     * PARTIAL UPDATE:
     * - Only update fields that are provided (not null)
     * - Other fields remain unchanged
     *
     * This is industry standard for PATCH endpoints.
     */
    @Transactional
    public TodoResponse updateTodo(Long id, TodoUpdateRequest request) {
        log.info("Updating todo with id: {}", id);

        // Find existing todo
        Todo todo = todoRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Todo not found with id: " + id));

        // Update only provided fields (partial update)
        // Check each field - if not null, update it
        if (request.getTitle() != null) {
            todo.setTitle(request.getTitle());
            log.debug("Updated title to: {}", request.getTitle());
        }

        if (request.getDescription() != null) {
            todo.setDescription(request.getDescription());
            log.debug("Updated description");
        }

        if (request.getCompleted() != null) {
            todo.setCompleted(request.getCompleted());
            log.debug("Updated completed status to: {}", request.getCompleted());
        }

        // Save changes
        // updatedAt timestamp is automatically updated by @UpdateTimestamp
        Todo updatedTodo = todoRepository.save(todo);

        log.info("Todo updated successfully with id: {}", id);

        return TodoResponse.from(updatedTodo);
    }

    /**
     * Delete a todo.
     *
     * WHY CHECK IF EXISTS?
     * - Better error message for client
     * - Explicit validation
     * - Consistent error handling
     */
    @Transactional
    public void deleteTodo(Long id) {
        log.info("Deleting todo with id: {}", id);

        // Check if exists first (better error message)
        if (!todoRepository.existsById(id)) {
            throw new RuntimeException("Todo not found with id: " + id);
        }

        // Delete by id
        todoRepository.deleteById(id);

        log.info("Todo deleted successfully with id: {}", id);
    }

    /**
     * Get todos by completion status.
     *
     * Uses custom repository method we defined.
     */
    @Transactional(readOnly = true)
    public List<TodoResponse> getTodosByStatus(Boolean completed) {
        log.info("Fetching todos with completed status: {}", completed);

        List<Todo> todos = todoRepository.findByCompleted(completed);

        log.info("Found {} todos with completed status: {}", todos.size(), completed);

        return todos.stream()
                .map(TodoResponse::from)
                .collect(Collectors.toList());
    }

    /**
     * Search todos by keyword in title.
     *
     * Uses custom repository method with LIKE query.
     */
    @Transactional(readOnly = true)
    public List<TodoResponse> searchTodos(String keyword) {
        log.info("Searching todos with keyword: {}", keyword);

        List<Todo> todos = todoRepository.findByTitleContainingIgnoreCase(keyword);

        log.info("Found {} todos matching keyword: {}", todos.size(), keyword);

        return todos.stream()
                .map(TodoResponse::from)
                .collect(Collectors.toList());
    }

    /**
     * Mark a todo as completed.
     *
     * This demonstrates using domain logic from the entity.
     */
    @Transactional
    public TodoResponse markAsCompleted(Long id) {
        log.info("Marking todo as completed with id: {}", id);

        Todo todo = todoRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Todo not found with id: " + id));

        // Use entity's domain logic method
        todo.markAsCompleted();

        Todo updatedTodo = todoRepository.save(todo);

        log.info("Todo marked as completed with id: {}", id);

        return TodoResponse.from(updatedTodo);
    }
}
