package com.domus.stool.core

import java.time.LocalDate

interface IrritantExposureRepository {

    fun save(exposure: IrritantExposure): IrritantExposure

    fun findById(id: IrritantExposureId): IrritantExposure?

    fun findByDateAndIrritant(date: LocalDate, irritant: Irritant): IrritantExposure?

    fun findByDate(date: LocalDate): List<IrritantExposure>

    fun findByDateBetween(from: LocalDate, to: LocalDate): List<IrritantExposure>

    fun delete(id: IrritantExposureId): Boolean

    fun deleteByDateAndIrritant(date: LocalDate, irritant: Irritant): Boolean
}
