package com.sleeppet.ui.components.character

import androidx.annotation.DrawableRes
import com.sleeppet.R
import com.sleeppet.domain.model.PetType
import com.sleeppet.domain.pet.PetPose

internal object CharacterAvatarAssets {
    @DrawableRes
    fun fallbackResource(
        character: PetType,
        state: PetPose,
    ): Int {
        return when (character) {
            PetType.CAT -> when (state) {
                PetPose.NORMAL -> R.drawable.pet_cat_normal
                PetPose.YAWNING -> R.drawable.pet_cat_yawning
                PetPose.WAITING_SITTING -> R.drawable.pet_cat_waiting_sitting
                PetPose.WAITING_WITH_PILLOW -> R.drawable.pet_cat_waiting_with_pillow
                PetPose.WAITING_WITH_BLANKET -> R.drawable.pet_cat_waiting_with_blanket
                PetPose.WAITING_AT_SCREEN_EDGE -> R.drawable.pet_cat_waiting_at_screen_edge
                PetPose.SLEEPING_CURLED -> R.drawable.pet_cat_sleeping_curled
                PetPose.SLEEPING_WITH_FLOWER -> R.drawable.pet_cat_sleeping_with_flower
            }
            PetType.DOG -> when (state) {
                PetPose.NORMAL -> R.drawable.pet_dog_normal
                PetPose.YAWNING -> R.drawable.pet_dog_yawning
                PetPose.WAITING_SITTING -> R.drawable.pet_dog_waiting_sitting
                PetPose.WAITING_WITH_PILLOW -> R.drawable.pet_dog_waiting_with_pillow
                PetPose.WAITING_WITH_BLANKET -> R.drawable.pet_dog_waiting_with_blanket
                PetPose.WAITING_AT_SCREEN_EDGE -> R.drawable.pet_dog_waiting_at_screen_edge
                PetPose.SLEEPING_CURLED -> R.drawable.pet_dog_sleeping_curled
                PetPose.SLEEPING_WITH_FLOWER -> R.drawable.pet_dog_sleeping_with_flower
            }
            PetType.JELLYFISH -> when (state) {
                PetPose.NORMAL -> R.drawable.pet_jellyfish_normal
                PetPose.YAWNING -> R.drawable.pet_jellyfish_yawning
                PetPose.WAITING_SITTING -> R.drawable.pet_jellyfish_waiting_sitting
                PetPose.WAITING_WITH_PILLOW -> R.drawable.pet_jellyfish_waiting_with_pillow
                PetPose.WAITING_WITH_BLANKET -> R.drawable.pet_jellyfish_waiting_with_blanket
                PetPose.WAITING_AT_SCREEN_EDGE -> R.drawable.pet_jellyfish_waiting_at_screen_edge
                PetPose.SLEEPING_CURLED -> R.drawable.pet_jellyfish_sleeping_curled
                PetPose.SLEEPING_WITH_FLOWER -> R.drawable.pet_jellyfish_sleeping_with_flower
            }
        }
    }
}
