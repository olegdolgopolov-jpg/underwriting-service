package com.huspy.template.web.config

import com.huspy.template.core.DomainException
import java.time.Clock
import java.time.OffsetDateTime
import org.slf4j.LoggerFactory
import org.springframework.http.HttpHeaders
import org.springframework.http.HttpStatus
import org.springframework.http.HttpStatusCode
import org.springframework.http.ResponseEntity
import org.springframework.validation.FieldError
import org.springframework.validation.ObjectError
import org.springframework.web.bind.MethodArgumentNotValidException
import org.springframework.web.bind.annotation.ControllerAdvice
import org.springframework.web.bind.annotation.ExceptionHandler
import org.springframework.web.context.request.WebRequest
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler

@ControllerAdvice
class GlobalExceptionHandler(
    private val clock: Clock,
) : ResponseEntityExceptionHandler() {
    private val errorLogger = LoggerFactory.getLogger(GlobalExceptionHandler::class.java)

    @ExceptionHandler(value = [DomainException::class])
    fun handleDomainException(domainException: DomainException): ResponseEntity<DomainExceptionResponse>? {
        if (domainException is DomainException.Unexpected) {
            errorLogger.error("Unexpected domain error occurred: {}", domainException.message, domainException)
        }

        return ResponseEntity
            .status(domainException.getHttpStatus())
            .body(DomainExceptionResponse(domainException, clock))
    }

    override fun handleMethodArgumentNotValid(
        ex: MethodArgumentNotValidException,
        headers: HttpHeaders,
        status: HttpStatusCode,
        request: WebRequest,
    ): ResponseEntity<in Any>? {
        val stringBuilder = StringBuilder()
        ex
            .bindingResult
            .allErrors
            .forEach { error: ObjectError? ->
                val fieldName = (error as FieldError).field
                val errorMessage = error.defaultMessage
                stringBuilder.append(String.format("%s -> %s; ", fieldName, errorMessage))
            }

        return ResponseEntity
            .status(HttpStatus.UNPROCESSABLE_ENTITY)
            .body(
                DomainExceptionResponse(
                    stringBuilder.toString(),
                    MethodArgumentNotValidException::class.java.simpleName,
                    OffsetDateTime.now(clock).toString(),
                ),
            )
    }

//    @ExceptionHandler(value = [AuthorizationDeniedException::class])
//    fun handleAccessDenied(ex: AuthorizationDeniedException): ResponseEntity<DomainExceptionResponse> =
//        throw DomainException.Forbidden(
//            message = ex.message ?: "Access Denied",
//            cause = ex,
//        )

    @ExceptionHandler(value = [Throwable::class])
    fun handleThrowable(unexpectedException: Throwable): ResponseEntity<DomainExceptionResponse>? {
        errorLogger.error("Unexpected error occurred: {}", unexpectedException.message, unexpectedException)

        val domainException =
            DomainException.Unexpected(
                message = unexpectedException.message ?: "Unknown error",
                cause = unexpectedException,
            )

        return ResponseEntity
            .status(HttpStatus.INTERNAL_SERVER_ERROR)
            .body(DomainExceptionResponse(domainException, clock))
    }

    @ExceptionHandler(value = [IllegalArgumentException::class, IllegalStateException::class])
    fun handleConflict(
        ex: RuntimeException?,
        request: WebRequest?,
    ): ResponseEntity<Any>? {
        val errorResponse =
            ErrorResponse(
                message = ex?.message ?: "",
                status = HttpStatus.BAD_REQUEST.value(),
                error = HttpStatus.BAD_REQUEST.reasonPhrase,
                timestamp = System.currentTimeMillis().toString(),
            )
        return handleExceptionInternal(
            ex!!,
            errorResponse,
            HttpHeaders(),
            HttpStatus.BAD_REQUEST,
            request!!,
        )
    }

    data class ErrorResponse(
        val message: String,
        val status: Int,
        val error: String,
        val timestamp: String,
    )

    class DomainExceptionResponse(
        val message: String,
        val errorType: String,
        val timestamp: String,
    ) {
        constructor(domainException: DomainException, clock: Clock) : this(
            message = domainException.message,
            errorType = domainException::class.java.simpleName,
            timestamp = OffsetDateTime.now(clock).toString(),
        )
    }

    private fun DomainException.getHttpStatus(): HttpStatus =
        when (this) {
            is DomainException.Conflict -> HttpStatus.CONFLICT
            is DomainException.Forbidden -> HttpStatus.FORBIDDEN
            is DomainException.NotFound -> HttpStatus.NOT_FOUND
            is DomainException.Unauthorized -> HttpStatus.UNAUTHORIZED
            is DomainException.Unexpected -> HttpStatus.INTERNAL_SERVER_ERROR
            is DomainException.UnprocessableEntity -> HttpStatus.UNPROCESSABLE_ENTITY
        }
}
