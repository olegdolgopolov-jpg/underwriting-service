package com.huspy.template.core

sealed class DomainException(
    override val message: String,
    override val cause: Throwable?,
) : RuntimeException(message, cause) {
    class Conflict(
        message: String,
        cause: Throwable?,
    ) : DomainException(message, cause)

    class Forbidden(
        message: String,
        cause: Throwable?,
    ) : DomainException(message, cause)

    class NotFound(
        message: String,
        cause: Throwable?,
    ) : DomainException(message, cause)

    class Unauthorized(
        message: String,
        cause: Throwable?,
    ) : DomainException(message, cause)

    class Unexpected(
        message: String,
        cause: Throwable?,
    ) : DomainException(message, cause)

    class UnprocessableEntity(
        message: String,
        cause: Throwable?,
    ) : DomainException(message, cause)
}
