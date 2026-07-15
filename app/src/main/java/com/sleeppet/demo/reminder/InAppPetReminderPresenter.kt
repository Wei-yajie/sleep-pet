package com.sleeppet.demo.reminder

import com.sleeppet.domain.platform.MinimizedPetModel
import com.sleeppet.domain.platform.PetReminderModel
import com.sleeppet.domain.platform.PetReminderPresenter
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

sealed interface PetReminderPresentationState {
    data object Hidden : PetReminderPresentationState
    data class Expanded(val model: PetReminderModel) : PetReminderPresentationState
    data class Minimized(val model: MinimizedPetModel) : PetReminderPresentationState
}

class InAppPetReminderPresenter : PetReminderPresenter {
    private val state = MutableStateFlow<PetReminderPresentationState>(PetReminderPresentationState.Hidden)

    val presentationState = state.asStateFlow()

    override fun showExpanded(model: PetReminderModel) {
        state.value = PetReminderPresentationState.Expanded(model)
    }

    override fun showMinimized(model: MinimizedPetModel) {
        state.value = PetReminderPresentationState.Minimized(model)
    }

    override fun hide() {
        state.value = PetReminderPresentationState.Hidden
    }
}
