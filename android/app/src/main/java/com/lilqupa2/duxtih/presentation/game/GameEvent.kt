package com.lilqupa2.duxtih.presentation.game

import com.lilqupa2.duxtih.domain.model.RunResult

sealed interface GameEvent {

    data class Finished(val result: RunResult) : GameEvent
}
