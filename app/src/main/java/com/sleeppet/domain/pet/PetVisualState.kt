package com.sleeppet.domain.pet

import com.sleeppet.domain.model.PetType

data class PetVisualState(
    val petType: PetType,
    val pose: PetPose = PetPose.NORMAL,
)
