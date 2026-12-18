package com.yocoach.android.domain.coach

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class PaidAiRoutingPolicyTest {
    @Test
    fun freeAndOnDeviceProvidersRemainAvailableWithoutPaidApproval() {
        assertTrue(PaidAiRoutingPolicy.isAllowed(false, false, false))
    }

    @Test
    fun paidProvidersRequireBothMasterSwitchAndIndividualApproval() {
        assertFalse(PaidAiRoutingPolicy.isAllowed(true, false, false))
        assertFalse(PaidAiRoutingPolicy.isAllowed(true, true, false))
        assertFalse(PaidAiRoutingPolicy.isAllowed(true, false, true))
        assertTrue(PaidAiRoutingPolicy.isAllowed(true, true, true))
    }
}
