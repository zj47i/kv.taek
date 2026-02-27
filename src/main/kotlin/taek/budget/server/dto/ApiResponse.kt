package taek.budget.server.dto

/**
 * Standard API response wrapper for successful responses
 */
data class ApiResponse<T>(
    val data: T
)

/**
 * Standard API error response
 */
data class ErrorResponse(
    val error: ErrorDetail
)

/**
 * Error detail information
 */
data class ErrorDetail(
    val code: String,
    val message: String? = null
)
