package com.domus.stool.application

import com.domus.stool.core.BowelMovement
import com.domus.stool.core.BowelMovementId
import com.domus.stool.core.BowelMovementRepository
import com.domus.stool.core.DailyContext
import com.domus.stool.core.DailyContextRepository
import com.domus.stool.core.Irritant
import com.domus.stool.core.IrritantExposure
import com.domus.stool.core.IrritantExposureId
import com.domus.stool.core.IrritantExposureRepository
import java.time.Clock
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.ZoneOffset

class InMemoryBowelMovementRepository : BowelMovementRepository {

    private val items = linkedMapOf<BowelMovementId, BowelMovement>()

    override fun save(bm: BowelMovement): BowelMovement {
        items[bm.id] = bm
        return bm
    }

    override fun findById(id: BowelMovementId): BowelMovement? = items[id]

    override fun delete(id: BowelMovementId): Boolean = items.remove(id) != null

    override fun findByOccurredAtBetween(from: Instant, to: Instant): List<BowelMovement> =
        items.values
            .filter { !it.occurredAt.isBefore(from) && !it.occurredAt.isAfter(to) }
            .sortedBy { it.occurredAt }

    fun all(): List<BowelMovement> = items.values.toList()

    fun reset() {
        items.clear()
    }
}

class InMemoryDailyContextRepository : DailyContextRepository {

    private val items = linkedMapOf<LocalDate, DailyContext>()

    override fun save(ctx: DailyContext): DailyContext {
        items[ctx.date] = ctx
        return ctx
    }

    override fun findByDate(date: LocalDate): DailyContext? = items[date]

    override fun deleteByDate(date: LocalDate): Boolean = items.remove(date) != null

    override fun findByDateBetween(from: LocalDate, to: LocalDate): List<DailyContext> =
        items.values.filter { !it.date.isBefore(from) && !it.date.isAfter(to) }

    fun all(): List<DailyContext> = items.values.toList()

    fun reset() {
        items.clear()
    }
}

class InMemoryIrritantExposureRepository : IrritantExposureRepository {

    private val items = linkedMapOf<Pair<LocalDate, Irritant>, IrritantExposure>()

    override fun save(exposure: IrritantExposure): IrritantExposure {
        items[exposure.date to exposure.irritant] = exposure
        return exposure
    }

    override fun findById(id: IrritantExposureId): IrritantExposure? =
        items.values.find { it.id == id }

    override fun findByDateAndIrritant(date: LocalDate, irritant: Irritant): IrritantExposure? =
        items[date to irritant]

    override fun findByDate(date: LocalDate): List<IrritantExposure> =
        items.values.filter { it.date == date }

    override fun findByDateBetween(from: LocalDate, to: LocalDate): List<IrritantExposure> =
        items.values.filter { !it.date.isBefore(from) && !it.date.isAfter(to) }

    override fun delete(id: IrritantExposureId): Boolean {
        val key = items.entries.find { it.value.id == id }?.key ?: return false
        items.remove(key)
        return true
    }

    override fun deleteByDateAndIrritant(date: LocalDate, irritant: Irritant): Boolean =
        items.remove(date to irritant) != null

    fun all(): List<IrritantExposure> = items.values.toList()

    fun reset() {
        items.clear()
    }
}

class MutableClock(
    var current: Instant = DEFAULT_NOW,
) : Clock() {

    override fun getZone(): ZoneId = ZoneOffset.UTC

    override fun withZone(zone: ZoneId): Clock = this

    override fun instant(): Instant = current
}
