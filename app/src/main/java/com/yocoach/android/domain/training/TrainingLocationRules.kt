package com.yocoach.android.domain.training

object TrainingLocationRules {
    fun allowsEquipment(trainingLocation: String, equipment: String): Boolean =
        trainingLocation.uppercase() != "HOME" || equipment.uppercase() == "BODYWEIGHT"
}
