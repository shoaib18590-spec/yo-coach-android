package com.yocoach.android.domain.training

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class TrainingLocationRulesTest {
    @Test fun homeTrainingAllowsOnlyBodyweightExercises() {
        assertTrue(TrainingLocationRules.allowsEquipment("HOME", "BODYWEIGHT"))
        assertFalse(TrainingLocationRules.allowsEquipment("HOME", "DUMBBELL"))
        assertFalse(TrainingLocationRules.allowsEquipment("HOME", "MACHINE"))
        assertFalse(TrainingLocationRules.allowsEquipment("HOME", "CABLE"))
    }

    @Test fun gymAndOtherLocationsAllowAvailableEquipment() {
        assertTrue(TrainingLocationRules.allowsEquipment("GYM", "MACHINE"))
        assertTrue(TrainingLocationRules.allowsEquipment("GYM", "BARBELL"))
        assertTrue(TrainingLocationRules.allowsEquipment("OTHER", "DUMBBELL"))
    }
}
