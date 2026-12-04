package logic;

import java.util.Locale;

import model.RoomObject;

/**
 * Formatting helpers shared by the rules so violation messages are consistent.
 */
final class RuleText {

    private RuleText() {
    }

    /**
     * Formats an object as {@code Type 'Name'}, or just the type when the name equals the type.
     *
     * @param object the object
     * @return the label
     */
    static String label(RoomObject object) {
        return object.getName().equals(object.getTypeName())
                ? object.getTypeName()
                : object.getTypeName() + " '" + object.getName() + "'";
    }

    /**
     * Formats a length in whole centimeters.
     *
     * @param value the length in cm
     * @return for example {@code "60 cm"}
     */
    static String cm(double value) {
        return String.format(Locale.ROOT, "%.0f cm", value);
    }

    /**
     * Formats a money amount with thousands separators and two decimals.
     *
     * @param value the amount
     * @return for example {@code "12,500.00"}
     */
    static String money(double value) {
        return String.format(Locale.US, "%,.2f", value);
    }
}
