package com.mainak.callguardai.screening

enum class DecisionSource {
    USER_ALLOW_RULE,
    USER_BLOCK_RULE,
    REGULATORY_SERIES_GUARD,
    NO_MATCH
}

enum class DecisionConfidence {
    EXPLICIT_USER_CHOICE,
    POLICY_ONLY,
    UNKNOWN
}

data class ScreeningDecision(
    val action: ScreeningAction,
    val reason: String,
    val matchedRule: String? = null,
    val source: DecisionSource = DecisionSource.NO_MATCH,
    val confidence: DecisionConfidence = DecisionConfidence.UNKNOWN
)

/**
 * Pure, deterministic call-rule evaluation. Local user choices take precedence.
 * A designated Indian series is never itself treated as evidence of spam.
 */
object CallRuleEvaluator {
    fun evaluate(
        number: String?,
        allowedNumbers: Set<String>,
        blockedNumbers: Set<String>,
        isDesignatedSeries: Boolean = false
    ): ScreeningDecision {
        if (number.isNullOrBlank()) {
            return ScreeningDecision(
                ScreeningAction.ALLOW,
                "Caller ID unavailable or invalid; allowed by safe default"
            )
        }
        if (number in allowedNumbers) {
            return ScreeningDecision(
                ScreeningAction.ALLOW,
                "Explicit personal allow rule (this device)",
                "allow",
                DecisionSource.USER_ALLOW_RULE,
                DecisionConfidence.EXPLICIT_USER_CHOICE
            )
        }
        if (number in blockedNumbers) {
            return ScreeningDecision(
                ScreeningAction.REJECT,
                "Number is in your personal block list (this device only)",
                "block",
                DecisionSource.USER_BLOCK_RULE,
                DecisionConfidence.EXPLICIT_USER_CHOICE
            )
        }
        if (isDesignatedSeries) {
            return ScreeningDecision(
                ScreeningAction.ALLOW,
                "Designated Indian commercial/government number series; no automatic spam label or block",
                source = DecisionSource.REGULATORY_SERIES_GUARD,
                confidence = DecisionConfidence.POLICY_ONLY
            )
        }
        return ScreeningDecision(
            ScreeningAction.ALLOW,
            "No matching rule; caller identity/reputation is unknown and allowed by safe default"
        )
    }
}
