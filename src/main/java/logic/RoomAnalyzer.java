package logic;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

import model.AnalysisResult;
import model.Room;
import model.RuleViolation;

/**
 * Evaluates a room against a list of {@link RoomRule}s and produces an {@link AnalysisResult}.
 *
 * <p>The analyzer depends only on the {@code RoomRule} interface: it calls
 * {@link RoomRule#evaluate(Room)} on every active rule without knowing its concrete class
 * (polymorphism). Feng Shui rules can be switched off as a group.</p>
 *
 * <p>The score starts at {@value AnalysisResult#MAX_SCORE} and each violation subtracts its
 * {@link model.Severity#getPenalty() severity penalty}, never going below 0.</p>
 */
public class RoomAnalyzer {

    private final List<RoomRule> rules;
    private boolean fengShuiEnabled = true;

    /**
     * Creates an analyzer with the default rule set ({@link #createDefaultRules()}).
     */
    public RoomAnalyzer() {
        this(createDefaultRules());
    }

    /**
     * Creates an analyzer with the given rules.
     *
     * @param rules the rules to evaluate (copied)
     * @throws NullPointerException if {@code rules} or any element is null
     */
    public RoomAnalyzer(List<RoomRule> rules) {
        Objects.requireNonNull(rules, "rules must not be null");
        rules.forEach(r -> Objects.requireNonNull(r, "rule must not be null"));
        this.rules = new ArrayList<>(rules);
    }

    /**
     * Creates the standard rule set: collision, walkway, door clearance, desk lighting, air
     * purifier and shoe rack placement, budget, and the Feng Shui bed and mirror rules.
     *
     * @return a new mutable list of rules
     */
    public static List<RoomRule> createDefaultRules() {
        return new ArrayList<>(List.of(
                new CollisionRule(),
                new WalkwayRule(),
                new DoorClearanceRule(),
                new DeskLightingRule(),
                new AirPurifierRule(),
                new ShoeRackPlacementRule(),
                new BudgetRule(),
                new BedDoorFengShuiRule(),
                new MirrorBedFengShuiRule()));
    }

    /**
     * Adds a rule.
     *
     * @param rule the rule to add
     * @throws NullPointerException if {@code rule} is null
     */
    public void addRule(RoomRule rule) {
        rules.add(Objects.requireNonNull(rule, "rule must not be null"));
    }

    /**
     * Removes a rule.
     *
     * @param rule the rule to remove
     * @return {@code true} if it was present
     */
    public boolean removeRule(RoomRule rule) {
        return rules.remove(rule);
    }

    /**
     * Returns all registered rules, active or not.
     *
     * @return an unmodifiable view
     */
    public List<RoomRule> getRules() {
        return Collections.unmodifiableList(rules);
    }

    /**
     * Returns the rules that will run in the next analysis.
     *
     * @return a new list of active rules
     */
    public List<RoomRule> getActiveRules() {
        return rules.stream().filter(this::isActive).toList();
    }

    /**
     * Tells whether a rule is active under the current settings.
     *
     * @param rule the rule
     * @return {@code false} only for Feng Shui rules while Feng Shui mode is off
     */
    public boolean isActive(RoomRule rule) {
        return fengShuiEnabled || rule.getCategory() != RuleCategory.FENG_SHUI;
    }

    /**
     * Tells whether Feng Shui rules are evaluated.
     *
     * @return {@code true} if Feng Shui mode is on (the default)
     */
    public boolean isFengShuiEnabled() {
        return fengShuiEnabled;
    }

    /**
     * Turns Feng Shui mode on or off.
     *
     * @param enabled {@code true} to evaluate Feng Shui rules
     */
    public void setFengShuiEnabled(boolean enabled) {
        this.fengShuiEnabled = enabled;
    }

    /**
     * Runs every active rule on the room and computes the overall score.
     *
     * @param room the room to analyze
     * @return the analysis result
     * @throws NullPointerException if {@code room} is null
     */
    public AnalysisResult analyze(Room room) {
        Objects.requireNonNull(room, "room must not be null");
        List<RuleViolation> violations = new ArrayList<>();
        for (RoomRule rule : getActiveRules()) {
            violations.addAll(rule.evaluate(room));
        }
        return new AnalysisResult(calculateScore(violations), violations, room.getTotalCost(),
                room.getBudget(), fengShuiEnabled);
    }

    /**
     * Computes {@code max(0, 100 - sum of penalties)}.
     *
     * @param violations the violations to score
     * @return the score in {@code [0, 100]}
     */
    public static int calculateScore(List<RuleViolation> violations) {
        int penalty = violations.stream().mapToInt(v -> v.getSeverity().getPenalty()).sum();
        return Math.max(AnalysisResult.MIN_SCORE, AnalysisResult.MAX_SCORE - penalty);
    }
}
