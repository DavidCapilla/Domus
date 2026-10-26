package com.domus.stool.adapters.persistence

internal fun String.toNullableInt(): Int? = if (isEmpty()) null else toInt()

internal fun String.toNullableBoolean(): Boolean? = if (isEmpty()) null else toBooleanStrict()

internal inline fun <reified T : Enum<T>> String.toNullableEnum(): T? =
    if (isEmpty()) null else enumValueOf<T>(this)

internal fun String.nullIfEmpty(): String? = ifEmpty { null }
