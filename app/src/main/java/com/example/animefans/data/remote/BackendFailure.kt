package com.example.animefans.data.remote

/**
 * Failures produced by the remote layer before the repository maps them to
 * user-facing messages.
 */
sealed class BackendFailure(
    message: String,
    cause: Throwable? = null
) : Exception(message, cause) {

    data class NetworkUnavailable(val detail: String? = null, val origin: Throwable? = null) :
        BackendFailure(detail ?: "Network is unavailable.", origin)

    data class RequestTimedOut(val detail: String? = null, val origin: Throwable? = null) :
        BackendFailure(detail ?: "The request timed out.", origin)

    data class ServerFailure(val code: Int, val detail: String? = null) :
        BackendFailure(detail ?: "Request failed with code $code")

    data class GraphQlFailure(val detail: String) :
        BackendFailure(detail)

    data class InvalidPayload(val detail: String, val origin: Throwable? = null) :
        BackendFailure(detail, origin)

    data class MissingData(val detail: String) :
        BackendFailure(detail)
}
