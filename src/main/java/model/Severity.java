package model;

/**
 * How serious a {@link RuleViolation} is. Each level carries the number of points it subtracts
 * from the 100-point room score.
 */
public enum Severity {
    /** Advice only; does not lower the score. */
    INFO(0),
    /** A real usability or comfort problem. */
    WARNING(10),
    /** A blocking problem such as overlapping furniture, a blocked door or an exceeded budget. */
    ERROR(25);

    private final int penalty;

    Severity(int penalty) {
        this.penalty = penalty;
    }

    /**
     * Returns the number of points this severity subtracts from the room score.
     *
     * @return the penalty in points
     */
    public int getPenalty() {
        return penalty;
    }
}
