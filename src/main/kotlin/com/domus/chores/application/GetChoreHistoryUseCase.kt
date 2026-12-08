package com.domus.chores.application

import com.domus.chores.core.HistoryEvent
import com.domus.chores.core.HistoryRepository
import org.springframework.stereotype.Service
import java.util.UUID

@Service
class GetChoreHistoryUseCase(
    private val historyRepository: HistoryRepository,
) {
    fun getHistory(choreId: UUID): List<HistoryEvent> = historyRepository.findByChoreId(choreId)
}
