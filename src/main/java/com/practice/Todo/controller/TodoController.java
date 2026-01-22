package com.practice.Todo.controller;

import com.practice.Todo.DTO.ApiResponse;
import com.practice.Todo.DTO.TodoCreateRequest;
import com.practice.Todo.DTO.TodoResponse;
import com.practice.Todo.DTO.TodoUpdateRequest;
import com.practice.Todo.service.TodoService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * REST Controller for Todo API.
 *
 * CONTROLLER'S JOB:
 * 1. Receive HTTP requests
 * 2. Validate input
 * 3. Call service layer
 * 4. Return HTTP responses
 *
 * CONTROLLER SHOULD NOT:
 * - Contain business logic
 * - Access database directly
 * - Handle transactions
 *
 * @RestController = @Controller + @ResponseBody
 * - @Controller: Marks this as a Spring MVC controller
 * - @ResponseBody: Automatically serializes return values to JSON
 *
 * @RequestMapping: Base URL path for all endpoints in this controller
 * @Slf4j: Lombok logger
 * @RequiredArgsConstructor: Constructor injection
 */
@RestController  // REST controller with automatic JSON serialization
@RequestMapping("/api/todos")  // Base path: all endpoints start with /api/todos
@Slf4j  // Logging
@RequiredArgsConstructor  // Constructor injection
public class TodoController {

    /**
     * Inject the service layer.
     *
     * Controller depends on Service, Service depends on Repository.
     * This is DEPENDENCY INJECTION - Spring provides these dependencies.
     */
    private final TodoService todoService;

    /**
     * CREATE - POST /api/todos
     *
     * @PostMapping: Handles POST requests
     * @RequestBody: Deserializes JSON from request body to Java object
     * @Valid: Triggers validation (checks @NotBlank, @Size, etc.)
     *
     * ResponseEntity: Spring class for building HTTP responses
     * - Contains status code, headers, and body
     *
     * FLOW:
     * 1. Client sends POST request with JSON body
     * 2. Spring deserializes JSON to TodoCreateRequest
     * 3. @Valid triggers validation
     * 4. If validation passes, controller calls service
     * 5. Service creates todo and returns DTO
     * 6. Controller wraps in ApiResponse
     * 7. Spring serializes to JSON and returns with 201 status
     *
     * Example request:
     * POST /api/todos
     * {
     *   "title": "Buy groceries",
     *   "description": "Milk, eggs, bread"
     * }
     *
     * Example response (201 Created):
     * {
     *   "success": true,
     *   "message": "Todo created successfully",
     *   "data": {
     *     "id": 1,
     *     "title": "Buy groceries",
     *     "description": "Milk, eggs, bread",
     *     "completed": false,
     *     "createdAt": "2024-01-21T10:30:00",
     *     "updatedAt": "2024-01-21T10:30:00"
     *   }
     * }
     */
    @PostMapping
    public ResponseEntity<ApiResponse<TodoResponse>> createTodo(
            @Valid @RequestBody TodoCreateRequest request) {

        log.info("Received request to create todo");

        // Call service to create todo
        TodoResponse response = todoService.createTodo(request);

        // Wrap in ApiResponse and return with 201 Created status
        // ResponseEntity.status() sets HTTP status code
        return ResponseEntity
                .status(HttpStatus.CREATED)  // 201
                .body(ApiResponse.success("Todo created successfully", response));
    }

    /**
     * READ ALL - GET /api/todos
     *
     * @GetMapping: Handles GET requests
     *
     * No @RequestBody because GET requests don't have a body.
     *
     * Example request:
     * GET /api/todos
     *
     * Example response (200 OK):
     * {
     *   "success": true,
     *   "message": "Todos retrieved successfully",
     *   "data": [
     *     { "id": 1, "title": "Todo 1", ... },
     *     { "id": 2, "title": "Todo 2", ... }
     *   ]
     * }
     */
    @GetMapping
    public ResponseEntity<ApiResponse<List<TodoResponse>>> getAllTodos() {
        log.info("Received request to get all todos");

        List<TodoResponse> todos = todoService.getAllTodos();

        // 200 OK is the default, but we can be explicit
        return ResponseEntity.ok(
                ApiResponse.success("Todos retrieved successfully", todos)
        );
    }

    /**
     * READ ONE - GET /api/todos/{id}
     *
     * @PathVariable: Extracts value from URL path
     *
     * {id} in @GetMapping matches parameter name "id"
     *
     * Example request:
     * GET /api/todos/1
     *
     * Path variable "id" = 1 is extracted and passed to method.
     *
     * Example response (200 OK):
     * {
     *   "success": true,
     *   "message": "Todo retrieved successfully",
     *   "data": { "id": 1, "title": "Todo 1", ... }
     * }
     */
    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<TodoResponse>> getTodoById(
            @PathVariable Long id) {

        log.info("Received request to get todo with id: {}", id);

        TodoResponse todo = todoService.getTodoById(id);

        return ResponseEntity.ok(
                ApiResponse.success("Todo retrieved successfully", todo)
        );
    }

    /**
     * UPDATE - PUT /api/todos/{id}
     *
     * @PutMapping: Handles PUT requests (full/partial updates)
     *
     * Both @PathVariable (from URL) and @RequestBody (from JSON body).
     *
     * PUT vs PATCH:
     * - PUT: Replace entire resource
     * - PATCH: Partial update
     *
     * We're doing partial updates, so PATCH would be more semantically correct.
     * But PUT is more commonly used in practice.
     *
     * Example request:
     * PUT /api/todos/1
     * {
     *   "title": "Updated title"
     * }
     *
     * Example response (200 OK):
     * {
     *   "success": true,
     *   "message": "Todo updated successfully",
     *   "data": { "id": 1, "title": "Updated title", ... }
     * }
     */
    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<TodoResponse>> updateTodo(
            @PathVariable Long id,
            @Valid @RequestBody TodoUpdateRequest request) {

        log.info("Received request to update todo with id: {}", id);

        TodoResponse updatedTodo = todoService.updateTodo(id, request);

        return ResponseEntity.ok(
                ApiResponse.success("Todo updated successfully", updatedTodo)
        );
    }

    /**
     * DELETE - DELETE /api/todos/{id}
     *
     * @DeleteMapping: Handles DELETE requests
     *
     * Service returns void, so we just return success message.
     *
     * Example request:
     * DELETE /api/todos/1
     *
     * Example response (200 OK):
     * {
     *   "success": true,
     *   "message": "Todo deleted successfully",
     *   "data": null
     * }
     *
     * Could also return 204 No Content (empty body).
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteTodo(@PathVariable Long id) {
        log.info("Received request to delete todo with id: {}", id);

        todoService.deleteTodo(id);

        return ResponseEntity.ok(
                ApiResponse.success("Todo deleted successfully")
        );
    }

    /**
     * FILTER BY STATUS - GET /api/todos/status/{completed}
     *
     * Custom endpoint for filtering.
     *
     * @PathVariable Boolean: Spring automatically converts string to Boolean
     * - "true" -> true
     * - "false" -> false
     *
     * Example request:
     * GET /api/todos/status/true
     *
     * Returns all completed todos.
     */
    @GetMapping("/status/{completed}")
    public ResponseEntity<ApiResponse<List<TodoResponse>>> getTodosByStatus(
            @PathVariable Boolean completed) {

        log.info("Received request to get todos with completed status: {}", completed);

        List<TodoResponse> todos = todoService.getTodosByStatus(completed);

        return ResponseEntity.ok(
                ApiResponse.success(
                        "Todos retrieved successfully",
                        todos
                )
        );
    }

    /**
     * SEARCH - GET /api/todos/search?keyword=grocery
     *
     * @RequestParam: Extracts query parameter from URL
     *
     * Query parameters come after ? in the URL.
     *
     * Example request:
     * GET /api/todos/search?keyword=grocery
     *
     * @RequestParam(required = false): Makes parameter optional
     * If not provided, keyword will be null.
     *
     * We could add defaultValue:
     * @RequestParam(required = false, defaultValue = "") String keyword
     */
    @GetMapping("/search")
    public ResponseEntity<ApiResponse<List<TodoResponse>>> searchTodos(
            @RequestParam(required = false) String keyword) {

        log.info("Received request to search todos with keyword: {}", keyword);

        // Handle empty keyword
        if (keyword == null || keyword.trim().isEmpty()) {
            return ResponseEntity
                    .badRequest()  // 400 Bad Request
                    .body(ApiResponse.error("Keyword parameter is required"));
        }

        List<TodoResponse> todos = todoService.searchTodos(keyword);

        return ResponseEntity.ok(
                ApiResponse.success("Search completed successfully", todos)
        );
    }

    /**
     * MARK AS COMPLETED - PATCH /api/todos/{id}/complete
     *
     * @PatchMapping: Semantic for partial updates
     *
     * This is a specialized update operation.
     * Could also be done via PUT with {"completed": true}.
     *
     * Example request:
     * PATCH /api/todos/1/complete
     *
     * No request body needed - the action is clear from the URL.
     */
    @PatchMapping("/{id}/complete")
    public ResponseEntity<ApiResponse<TodoResponse>> markAsCompleted(
            @PathVariable Long id) {

        log.info("Received request to mark todo as completed with id: {}", id);

        TodoResponse todo = todoService.markAsCompleted(id);

        return ResponseEntity.ok(
                ApiResponse.success("Todo marked as completed", todo)
        );
    }
}

/**
 * KEY CONCEPTS SUMMARY:
 *
 * 1. HTTP METHODS (REST conventions):
 *    - POST: Create
 *    - GET: Read
 *    - PUT/PATCH: Update
 *    - DELETE: Delete
 *
 * 2. HTTP STATUS CODES:
 *    - 200 OK: Success
 *    - 201 Created: Resource created
 *    - 400 Bad Request: Invalid input
 *    - 404 Not Found: Resource doesn't exist
 *    - 500 Internal Server Error: Server error
 *
 * 3. ANNOTATIONS:
 *    - @RestController: REST API controller
 *    - @RequestMapping: Base URL
 *    - @GetMapping, @PostMapping, etc.: HTTP methods
 *    - @PathVariable: From URL path
 *    - @RequestParam: From query string
 *    - @RequestBody: From request body (JSON)
 *    - @Valid: Trigger validation
 *
 * 4. NAMING CONVENTIONS:
 *    - Controller methods: Verb + noun (createTodo, getTodoById)
 *    - URL paths: Plural nouns (/todos, not /todo)
 *    - HTTP methods indicate the action
 *
 * 5. SEPARATION OF CONCERNS:
 *    - Controller: HTTP handling
 *    - Service: Business logic
 *    - Repository: Data access
 *    - Entity: Data model
 *    - DTO: Data transfer
 */
