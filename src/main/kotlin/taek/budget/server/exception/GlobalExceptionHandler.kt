package taek.budget.server.exception

import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.ExceptionHandler
import org.springframework.web.bind.annotation.RestControllerAdvice
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler
import taek.budget.server.dto.ErrorDetail
import taek.budget.server.dto.ErrorResponse

/**
 * Global exception handler for all API endpoints
 * Ensures all error responses follow the standard format:
 * {
 *   "error": {
 *     "code": "string",
 *     "message": "string"
 *   }
 * }
 */
@RestControllerAdvice
class GlobalExceptionHandler : ResponseEntityExceptionHandler() {

    /**
     * Handle custom BadRequestException (400)
     */
    @ExceptionHandler(BadRequestException::class)
    fun handleBadRequest(ex: BadRequestException): ResponseEntity<ErrorResponse> {
        val error = ErrorResponse(
            error = ErrorDetail(
                code = ex.code,
                message = ex.message
            )
        )
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(error)
    }

    /**
     * Handle IllegalArgumentException as 400 Bad Request
     */
    @ExceptionHandler(IllegalArgumentException::class)
    fun handleIllegalArgument(ex: IllegalArgumentException): ResponseEntity<ErrorResponse> {
        val error = ErrorResponse(
            error = ErrorDetail(
                code = "invalid_argument",
                message = ex.message ?: "Invalid argument provided"
            )
        )
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(error)
    }

    /**
     * Handle all other exceptions as 500 Internal Server Error
     */
    @ExceptionHandler(Exception::class)
    fun handleGenericException(ex: Exception): ResponseEntity<ErrorResponse> {
        logger.error("Unhandled exception", ex)
        val error = ErrorResponse(
            error = ErrorDetail(
                code = "internal_server_error",
                message = null
            )
        )
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(error)
    }
}

/**
 * Custom exception for Bad Request (400) responses
 */
class BadRequestException(
    val code: String,
    override val message: String
) : RuntimeException(message)
