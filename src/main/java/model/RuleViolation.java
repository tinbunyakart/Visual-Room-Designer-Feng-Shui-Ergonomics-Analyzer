package model;

import java.util.List;
import java.util.Objects;

/**
 * Immutable description of one problem found by an analysis rule, with an actionable
 * recommendation for fixing it and the ids of the objects involved (so the view can highlight them).
 */
public final class RuleViolation {

    private final String ruleName;
    private final Severity severity;
    private final String message;
    private final String recommendation;
    private final List<String> objectIds;

    /**
     * Creates a violation.
     *
     * @param ruleName       name of the rule that produced it, non-blank
     * @param severity       how serious it is
     * @param message        what is wrong, non-blank
     * @param recommendation how to fix it, non-blank
     * @param objectIds      ids of the objects involved (copied; may be empty)
     * @throws NullPointerException     if any argument is null
     * @throws IllegalArgumentException if a text argument is blank
     */
    public RuleViolation(String ruleName, Severity severity, String message, String recommendation,
                         List<String> objectIds) {
        this.ruleName = requireText(ruleName, "ruleName");
        this.severity = Objects.requireNonNull(severity, "severity must not be null");
        this.message = requireText(message, "message");
        this.recommendation = requireText(recommendation, "recommendation");
        this.objectIds = List.copyOf(Objects.requireNonNull(objectIds, "objectIds must not be null"));
    }

    /**
     * Returns the name of the rule that produced this violation.
     *
     * @return the rule name
     */
    public String getRuleName() {
        return ruleName;
    }

    /**
     * Returns the severity.
     *
     * @return the severity
     */
    public Severity getSeverity() {
        return severity;
    }

    /**
     * Returns the description of the problem.
     *
     * @return the message
     */
    public String getMessage() {
        return message;
    }

    /**
     * Returns the actionable advice for fixing the problem.
     *
     * @return the recommendation
     */
    public String getRecommendation() {
        return recommendation;
    }

    /**
     * Returns the ids of the objects involved.
     *
     * @return an unmodifiable list of ids
     */
    public List<String> getObjectIds() {
        return objectIds;
    }

    /**
     * Tells whether the given object is involved in this violation.
     *
     * @param objectId the object id
     * @return {@code true} if it is listed
     */
    public boolean involves(String objectId) {
        return objectIds.contains(objectId);
    }

    /**
     * Returns a one-line summary: severity, rule, message and recommendation.
     *
     * @return a readable string
     */
    @Override
    public String toString() {
        return "[" + severity + "] " + ruleName + ": " + message + " -> " + recommendation;
    }

    private static String requireText(String value, String field) {
        Objects.requireNonNull(value, field + " must not be null");
        if (value.isBlank()) {
            throw new IllegalArgumentException(field + " must not be blank");
        }
        return value;
    }
}
