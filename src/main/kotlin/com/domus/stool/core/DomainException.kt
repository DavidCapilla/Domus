package com.domus.stool.core

open class DomainException(
    message: String,
    val field: String? = null,
    val reason: String = message,
) : RuntimeException(message)
