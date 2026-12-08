package com.domus.chores.core

class ChoreAlreadyExistsException(
    val name: String,
    val chore: Chore? = null,
) : RuntimeException("Chore '$name' already exists" + (chore?.let { " [${it.describe()}]" } ?: ""))
