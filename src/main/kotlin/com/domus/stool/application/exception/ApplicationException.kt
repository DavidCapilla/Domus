package com.domus.stool.application.exception

import com.domus.stool.core.BowelMovementId
import com.domus.stool.core.DomainException

open class ApplicationException(message: String, cause: Throwable? = null) : RuntimeException(message, cause)

class ValidationException(
    val field: String,
    val reason: String,
) : ApplicationException("Validation failed for '$field': $reason")

open class NotFoundException(
    val entity: String,
    val idOrKey: String,
) : ApplicationException("$entity '$idOrKey' not found")

class BowelMovementNotFoundException(id: BowelMovementId) :
    NotFoundException("BowelMovement", id.value.toString())

internal fun DomainException.toValidationException(): ValidationException =
    ValidationException(field ?: "domain", reason)

internal inline fun <T> translatingDomainErrors(block: () -> T): T =
    try {
        block()
    } catch (ex: DomainException) {
        throw ex.toValidationException()
    }
