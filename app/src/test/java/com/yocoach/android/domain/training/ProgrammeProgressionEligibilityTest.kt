package com.yocoach.android.domain.training

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ProgrammeProgressionEligibilityTest {
    private val successful = ProgrammeLoadEvidence(3, 3, true, 3, 20.0, 20.0)

    @Test
    fun requiresTwoCompletedSessionsAtTheSavedProgrammeLoadAndReadyCheckIn() {
        assertTrue(ProgrammeProgressionEligibility.canPrepareProposal(
            20.0, listOf(successful, successful), RecoveryReadiness.READY, false
        ))
    }

    @Test
    fun blocksWhenEitherSessionMissesRepsOrUsesDifferentLoad() {
        assertFalse(ProgrammeProgressionEligibility.canPrepareProposal(
            20.0, listOf(successful, successful.copy(repTargetsMet = false)), RecoveryReadiness.READY, false
        ))
        assertFalse(ProgrammeProgressionEligibility.canPrepareProposal(
            20.0, listOf(successful, successful.copy(minLoggedLoadKilograms = 17.5, maxLoggedLoadKilograms = 17.5)), RecoveryReadiness.READY, false
        ))
    }

    @Test
    fun blocksWithoutTwoSessionsReadinessOrWhenPainIsReported() {
        assertFalse(ProgrammeProgressionEligibility.canPrepareProposal(20.0, listOf(successful), RecoveryReadiness.READY, false))
        assertFalse(ProgrammeProgressionEligibility.canPrepareProposal(20.0, listOf(successful, successful), RecoveryReadiness.UNKNOWN, false))
        assertFalse(ProgrammeProgressionEligibility.canPrepareProposal(20.0, listOf(successful, successful), RecoveryReadiness.READY, true))
    }

    @Test
    fun lowEnergyOrHighSorenessBlocksProposalEvenWhenReadyWasSelected() {
        assertFalse(ProgrammeProgressionEligibility.canPrepareProposal(
            20.0, listOf(successful, successful), RecoveryReadiness.READY, false,
            recoveryConcernReported = true
        ))
    }

    @Test
    fun blocksMissingOrInvalidProgrammeLoadAndIncompleteSets() {
        assertFalse(ProgrammeProgressionEligibility.canPrepareProposal(null, listOf(successful, successful), RecoveryReadiness.READY, false))
        assertFalse(ProgrammeProgressionEligibility.canPrepareProposal(Double.NaN, listOf(successful, successful), RecoveryReadiness.READY, false))
        assertFalse(ProgrammeProgressionEligibility.canPrepareProposal(20.0, listOf(successful.copy(completedSets = 2), successful), RecoveryReadiness.READY, false))
        assertFalse(ProgrammeProgressionEligibility.canPrepareProposal(20.0, listOf(successful.copy(loggedLoadSetCount = 2), successful), RecoveryReadiness.READY, false))
    }
}
