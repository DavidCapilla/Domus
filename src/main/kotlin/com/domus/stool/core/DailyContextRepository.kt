package com.domus.stool.core

import java.time.LocalDate

interface DailyContextRepository {

    fun save(ctx: DailyContext): DailyContext

    fun findByDate(date: LocalDate): DailyContext?

    fun deleteByDate(date: LocalDate): Boolean

    fun findByDateBetween(from: LocalDate, to: LocalDate): List<DailyContext>
}
