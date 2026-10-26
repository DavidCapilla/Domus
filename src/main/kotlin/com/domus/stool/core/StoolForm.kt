package com.domus.stool.core

enum class StoolForm(
    val sortOrder: Int,
    val bristolEquivalent: Double,
    val label: String,
) {
    HARD_LUMPS(1, 1.0, "Hard lumps"),
    LUMPY_SAUSAGE(2, 2.0, "Lumpy sausage"),
    SAUSAGE_WITH_CRACKS(3, 3.0, "Sausage with cracks"),
    SMOOTH_SOFT_SAUSAGE(4, 4.0, "Smooth soft sausage"),
    FORMED_BUT_SOFT(5, 4.5, "Formed but softer than normal"),
    SOFT_BLOBS(6, 5.0, "Soft blobs"),
    SEMI_FORMED_MUSHY(7, 5.5, "Semi-formed / mushy-ish"),
    MUSHY_NO_SHAPE(8, 6.0, "Mushy, no fixed shape"),
    LIQUID(9, 7.0, "Liquid"),
}
