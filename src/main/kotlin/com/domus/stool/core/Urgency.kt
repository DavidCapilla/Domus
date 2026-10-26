package com.domus.stool.core

enum class Urgency(
    val level: Int,
    val label: String,
) {
    NONE(0, "None"),
    MILD(1, "Mild"),
    URGENT(2, "Urgent"),
    EXTREME(3, "Extreme"),
}
