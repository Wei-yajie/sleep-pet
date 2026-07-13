package com.sleeppet.domain.pet

object CharacterAnimationContract {
    const val STATE_MACHINE_NAME = "CharacterStateMachine"
    const val STATE_ID_INPUT = "stateId"
    const val TRIGGER_TAP = "triggerTap"
    const val TRIGGER_YAWN = "triggerYawn"
    const val TRIGGER_WAKE_UP = "triggerWakeUp"
    const val TRIGGER_ENTER = "triggerEnter"
    const val TRIGGER_EXIT = "triggerExit"
    const val IS_SLEEPING_INPUT = "isSleeping"
    const val IS_REDUCED_MOTION_INPUT = "isReducedMotion"
    const val IS_PAUSED_INPUT = "isPaused"

    fun stateIdFor(pose: PetPose): Int {
        return when (pose) {
            PetPose.NORMAL -> 0
            PetPose.YAWNING -> 1
            PetPose.WAITING_SITTING -> 2
            PetPose.WAITING_WITH_PILLOW -> 3
            PetPose.WAITING_WITH_BLANKET -> 4
            PetPose.WAITING_AT_SCREEN_EDGE -> 5
            PetPose.SLEEPING_CURLED -> 6
            PetPose.SLEEPING_WITH_FLOWER -> 7
        }
    }
}
