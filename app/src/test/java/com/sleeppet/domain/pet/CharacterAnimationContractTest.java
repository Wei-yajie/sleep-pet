package com.sleeppet.domain.pet;

import static org.junit.Assert.assertEquals;

import org.junit.Test;

public class CharacterAnimationContractTest {
    @Test
    public void exposesStableRuntimeNamesForFutureAnimationAssets() {
        assertEquals("CharacterStateMachine", CharacterAnimationContract.STATE_MACHINE_NAME);
        assertEquals("stateId", CharacterAnimationContract.STATE_ID_INPUT);
        assertEquals("triggerTap", CharacterAnimationContract.TRIGGER_TAP);
        assertEquals("triggerYawn", CharacterAnimationContract.TRIGGER_YAWN);
        assertEquals("triggerWakeUp", CharacterAnimationContract.TRIGGER_WAKE_UP);
        assertEquals("triggerEnter", CharacterAnimationContract.TRIGGER_ENTER);
        assertEquals("triggerExit", CharacterAnimationContract.TRIGGER_EXIT);
        assertEquals("isSleeping", CharacterAnimationContract.IS_SLEEPING_INPUT);
        assertEquals("isReducedMotion", CharacterAnimationContract.IS_REDUCED_MOTION_INPUT);
        assertEquals("isPaused", CharacterAnimationContract.IS_PAUSED_INPUT);
    }

    @Test
    public void mapsEveryPublicPoseToStableStateId() {
        assertEquals(0, CharacterAnimationContract.INSTANCE.stateIdFor(PetPose.NORMAL));
        assertEquals(1, CharacterAnimationContract.INSTANCE.stateIdFor(PetPose.YAWNING));
        assertEquals(2, CharacterAnimationContract.INSTANCE.stateIdFor(PetPose.WAITING_SITTING));
        assertEquals(3, CharacterAnimationContract.INSTANCE.stateIdFor(PetPose.WAITING_WITH_PILLOW));
        assertEquals(4, CharacterAnimationContract.INSTANCE.stateIdFor(PetPose.WAITING_WITH_BLANKET));
        assertEquals(5, CharacterAnimationContract.INSTANCE.stateIdFor(PetPose.WAITING_AT_SCREEN_EDGE));
        assertEquals(6, CharacterAnimationContract.INSTANCE.stateIdFor(PetPose.SLEEPING_CURLED));
        assertEquals(7, CharacterAnimationContract.INSTANCE.stateIdFor(PetPose.SLEEPING_WITH_FLOWER));
    }
}
