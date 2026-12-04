package view;

import javafx.scene.control.Spinner;
import javafx.scene.control.SpinnerValueFactory;

/**
 * Factory helpers for consistently configured input controls.
 */
public final class Controls {

    private Controls() {
    }

    /**
     * Creates an editable decimal spinner that also commits typed text when it loses focus.
     *
     * @param min     minimum value
     * @param max     maximum value
     * @param initial initial value
     * @param step    arrow-key / button step
     * @return the spinner
     */
    public static Spinner<Double> numberSpinner(double min, double max, double initial, double step) {
        Spinner<Double> spinner = new Spinner<>(min, max, initial, step);
        spinner.setEditable(true);
        spinner.setMaxWidth(Double.MAX_VALUE);
        spinner.focusedProperty().addListener((obs, was, focused) -> {
            if (!focused) {
                commitText(spinner);
            }
        });
        return spinner;
    }

    /**
     * Parses the spinner's editor text into its value; restores the old text if it is not a number.
     *
     * @param spinner the spinner
     */
    public static void commitText(Spinner<Double> spinner) {
        SpinnerValueFactory<Double> factory = spinner.getValueFactory();
        String text = spinner.getEditor().getText();
        try {
            Double value = factory.getConverter().fromString(text);
            if (value != null) {
                factory.setValue(value);
            }
        } catch (RuntimeException e) {
            spinner.getEditor().setText(factory.getConverter().toString(factory.getValue()));
        }
    }
}
