package model;

import java.util.List;
import java.util.Objects;

/**
 * Immutable outcome of analyzing a room: the overall score (0 to 100), every violation found,
 * and the budget figures at the time of analysis.
 */
public final class AnalysisResult {

    /** Lowest possible score. */
    public static final int MIN_SCORE = 0;
    /** Highest possible score (no problems found). */
    public static final int MAX_SCORE = 100;

    private final int score;
    private final List<RuleViolation> violations;
    private final double totalCost;
    private final double budget;
    private final boolean fengShuiEnabled;

    /**
     * Creates an analysis result.
     *
     * @param score           overall score in {@code [0, 100]}
     * @param violations      all violations found (copied)
     * @param totalCost       total furniture cost
     * @param budget          room budget (0 means none set)
     * @param fengShuiEnabled whether Feng Shui rules were evaluated
     * @throws IllegalArgumentException if {@code score} is out of range
     * @throws NullPointerException     if {@code violations} is null
     */
    public AnalysisResult(int score, List<RuleViolation> violations, double totalCost, double budget,
                          boolean fengShuiEnabled) {
        if (score < MIN_SCORE || score > MAX_SCORE) {
            throw new IllegalArgumentException("score must be between 0 and 100: " + score);
        }
        this.score = score;
        this.violations = List.copyOf(Objects.requireNonNull(violations, "violations must not be null"));
        this.totalCost = totalCost;
        this.budget = budget;
        this.fengShuiEnabled = fengShuiEnabled;
    }

    /**
     * Returns the overall room score.
     *
     * @return a value from 0 to 100
     */
    public int getScore() {
        return score;
    }

    /**
     * Returns every violation found.
     *
     * @return an unmodifiable list
     */
    public List<RuleViolation> getViolations() {
        return violations;
    }

    /**
     * Returns only the violations of the given severity.
     *
     * @param severity the severity to filter by
     * @return a new list of matching violations
     */
    public List<RuleViolation> getViolations(Severity severity) {
        return violations.stream().filter(v -> v.getSeverity() == severity).toList();
    }

    /**
     * Counts the violations of the given severity.
     *
     * @param severity the severity to count
     * @return the number of matching violations
     */
    public long countBySeverity(Severity severity) {
        return violations.stream().filter(v -> v.getSeverity() == severity).count();
    }

    /**
     * Tells whether any {@link Severity#ERROR} violations were found.
     *
     * @return {@code true} if at least one error exists
     */
    public boolean hasErrors() {
        return countBySeverity(Severity.ERROR) > 0;
    }

    /**
     * Returns the total cost of all priced objects.
     *
     * @return the total cost
     */
    public double getTotalCost() {
        return totalCost;
    }

    /**
     * Returns the room budget.
     *
     * @return the budget (0 means none set)
     */
    public double getBudget() {
        return budget;
    }

    /**
     * Returns how much budget is left; negative when over budget.
     *
     * @return {@code budget - totalCost}
     */
    public double getRemainingBudget() {
        return budget - totalCost;
    }

    /**
     * Tells whether Feng Shui rules were included in this analysis.
     *
     * @return {@code true} if Feng Shui mode was on
     */
    public boolean isFengShuiEnabled() {
        return fengShuiEnabled;
    }
}
