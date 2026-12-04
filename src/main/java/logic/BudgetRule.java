package logic;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;

import model.Furniture;
import model.Room;
import model.RuleViolation;
import model.Severity;

/**
 * Compares the total furniture cost with the room budget. Going over budget is an
 * {@link Severity#ERROR} that names the most expensive item; using {@value #NEAR_LIMIT_RATIO}
 * or more of the budget is an {@link Severity#INFO} notice. A budget of 0 means "no budget"
 * and disables the check.
 */
public class BudgetRule implements RoomRule {

    /** Display name of this rule. */
    public static final String NAME = "Budget";
    /** Fraction of the budget above which a near-limit notice is given. */
    public static final double NEAR_LIMIT_RATIO = 0.9;

    /**
     * Creates the rule.
     */
    public BudgetRule() {
        super();
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public String getName() {
        return NAME;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public RuleCategory getCategory() {
        return RuleCategory.GENERAL;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public List<RuleViolation> evaluate(Room room) {
        List<RuleViolation> violations = new ArrayList<>();
        double budget = room.getBudget();
        if (budget <= 0) {
            return violations;
        }
        double total = room.getTotalCost();
        if (total > budget) {
            Furniture priciest = room.getFurniture().stream()
                    .max(Comparator.comparingDouble(Furniture::getPrice))
                    .orElseThrow();
            violations.add(new RuleViolation(NAME, Severity.ERROR,
                    String.format("Total cost %s exceeds the budget of %s by %s.",
                            RuleText.money(total), RuleText.money(budget), RuleText.money(total - budget)),
                    String.format("Remove or replace the most expensive item, %s (%s), or raise the budget.",
                            RuleText.label(priciest), RuleText.money(priciest.getPrice())),
                    List.of(priciest.getId())));
        } else if (total >= budget * NEAR_LIMIT_RATIO) {
            violations.add(new RuleViolation(NAME, Severity.INFO,
                    String.format(Locale.ROOT, "Total cost uses %.0f%% of the budget (%s left).",
                            total / budget * 100, RuleText.money(budget - total)),
                    "Keep some budget in reserve for delivery and accessories.",
                    List.of()));
        }
        return violations;
    }
}
