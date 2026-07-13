package com.sleeppet.domain.pet;

import static org.junit.Assert.assertEquals;

import com.sleeppet.domain.model.PetType;
import org.junit.Test;

public class PetVisualStateTest {
    @Test
    public void supportedPetTypesMatchDemoScope() {
        assertEquals(3, PetType.values().length);
        assertEquals(PetType.CAT, PetType.valueOf("CAT"));
        assertEquals(PetType.DOG, PetType.valueOf("DOG"));
        assertEquals(PetType.JELLYFISH, PetType.valueOf("JELLYFISH"));
    }

    @Test
    public void supportedPosesMatchVisualSystemScope() {
        assertEquals(8, PetPose.values().length);
        assertEquals(PetPose.NORMAL, PetPose.valueOf("NORMAL"));
        assertEquals(PetPose.YAWNING, PetPose.valueOf("YAWNING"));
        assertEquals(PetPose.WAITING_SITTING, PetPose.valueOf("WAITING_SITTING"));
        assertEquals(PetPose.WAITING_WITH_PILLOW, PetPose.valueOf("WAITING_WITH_PILLOW"));
        assertEquals(PetPose.WAITING_WITH_BLANKET, PetPose.valueOf("WAITING_WITH_BLANKET"));
        assertEquals(PetPose.WAITING_AT_SCREEN_EDGE, PetPose.valueOf("WAITING_AT_SCREEN_EDGE"));
        assertEquals(PetPose.SLEEPING_CURLED, PetPose.valueOf("SLEEPING_CURLED"));
        assertEquals(PetPose.SLEEPING_WITH_FLOWER, PetPose.valueOf("SLEEPING_WITH_FLOWER"));
    }

    @Test
    public void visualStateKeepsAccessorySeparateFromPose() {
        PetVisualState state = new PetVisualState(
            PetType.CAT,
            PetPose.WAITING_WITH_PILLOW,
            PetAccessory.SLEEP_HAT
        );

        assertEquals(PetType.CAT, state.getPetType());
        assertEquals(PetPose.WAITING_WITH_PILLOW, state.getPose());
        assertEquals(PetAccessory.SLEEP_HAT, state.getAccessory());
    }
}
