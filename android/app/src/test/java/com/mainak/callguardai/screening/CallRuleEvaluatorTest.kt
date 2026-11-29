package com.mainak.callguardai.screening

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class CallRuleEvaluatorTest {
    private val vip = "+919876543210"
    private val blocked = "+919876543211"

    @Test fun explicitVipIsAllowed() {
        val result = CallRuleEvaluator.evaluate(vip, setOf(vip), emptySet())
        assertEquals(ScreeningAction.ALLOW, result.action)
        assertEquals("allow", result.matchedRule)
        assertEquals("Explicit personal allow rule (this device)", result.reason)
        assertEquals(DecisionSource.USER_ALLOW_RULE, result.source)
        assertEquals(DecisionConfidence.EXPLICIT_USER_CHOICE, result.confidence)
    }

    @Test fun vipAllowRuleTakesPriorityOverBlockRule() {
        val result = CallRuleEvaluator.evaluate(vip, setOf(vip), setOf(vip))
        assertEquals(ScreeningAction.ALLOW, result.action)
        assertEquals("allow", result.matchedRule)
    }

    @Test fun explicitBlockRuleRejectsCaller() {
        val result = CallRuleEvaluator.evaluate(blocked, emptySet(), setOf(blocked))
        assertEquals(ScreeningAction.REJECT, result.action)
        assertEquals("block", result.matchedRule)
        assertEquals("Number is in your personal block list (this device only)", result.reason)
        assertEquals(DecisionSource.USER_BLOCK_RULE, result.source)
        assertEquals(DecisionConfidence.EXPLICIT_USER_CHOICE, result.confidence)
    }

    @Test fun unknownCallerIsAllowedBySafeDefault() {
        val result = CallRuleEvaluator.evaluate("+919876543212", setOf(vip), setOf(blocked))
        assertEquals(ScreeningAction.ALLOW, result.action)
        assertNull(result.matchedRule)
        assertEquals("No matching rule; caller identity/reputation is unknown and allowed by safe default", result.reason)
    }

    @Test fun designatedIndianSeriesIsNotAutomaticallyLabelledOrBlocked() {
        val result = CallRuleEvaluator.evaluate(
            "+911400123456",
            emptySet(),
            emptySet(),
            isDesignatedSeries = true
        )
        assertEquals(ScreeningAction.ALLOW, result.action)
        assertNull(result.matchedRule)
        assertEquals(DecisionSource.REGULATORY_SERIES_GUARD, result.source)
        assertEquals(DecisionConfidence.POLICY_ONLY, result.confidence)
    }

    @Test fun explicitPersonalBlockStillAppliesToDesignatedSeriesWherePermitted() {
        val result = CallRuleEvaluator.evaluate(
            "+911400123456",
            emptySet(),
            setOf("+911400123456"),
            isDesignatedSeries = true
        )
        assertEquals(ScreeningAction.REJECT, result.action)
        assertEquals(DecisionSource.USER_BLOCK_RULE, result.source)
    }

    @Test fun vipRuleStillOverridesDesignatedSeriesAndBlock() {
        val number = "+911400123456"
        val result = CallRuleEvaluator.evaluate(number, setOf(number), setOf(number), true)
        assertEquals(ScreeningAction.ALLOW, result.action)
        assertEquals(DecisionSource.USER_ALLOW_RULE, result.source)
    }

    @Test fun missingCallerIdIsAllowedBySafeDefault() {
        val result = CallRuleEvaluator.evaluate(null, setOf(vip), setOf(blocked))
        assertEquals(ScreeningAction.ALLOW, result.action)
        assertNull(result.matchedRule)
        assertEquals("Caller ID unavailable or invalid; allowed by safe default", result.reason)
    }

    @Test fun blankCallerIdIsAllowedBySafeDefault() {
        val result = CallRuleEvaluator.evaluate("  ", setOf(vip), setOf(blocked))
        assertEquals(ScreeningAction.ALLOW, result.action)
        assertNull(result.matchedRule)
    }
}

class IndiaNumberPolicyTest {
    @org.junit.Test fun indiaDesignatedPrefixesAreRecognized() {
        listOf("+911401234567", "+911600123456", "+911601123456").forEach {
            org.junit.Assert.assertTrue(IndiaNumberPolicy.isDesignatedSeries(it, "IN"))
        }
    }

    @org.junit.Test fun otherRegionsAndUnlistedPrefixesAreNotClassified() {
        org.junit.Assert.assertFalse(IndiaNumberPolicy.isDesignatedSeries("+911401234567", "US"))
        org.junit.Assert.assertFalse(IndiaNumberPolicy.isDesignatedSeries("+919876543210", "IN"))
        org.junit.Assert.assertFalse(IndiaNumberPolicy.isDesignatedSeries(null, "IN"))
    }
}
