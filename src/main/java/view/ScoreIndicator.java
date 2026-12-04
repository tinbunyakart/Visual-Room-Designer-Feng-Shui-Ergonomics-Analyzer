package view;

import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.control.ProgressBar;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import model.AnalysisResult;
import model.Severity;

/**
 * Shows the overall room score as a large number and a {@link ProgressBar} whose color follows the
 * score: green for 80 and above, yellow from 50, red below 50.
 */
public class ScoreIndicator extends VBox {

    /** Scores at or above this are "good" (green). */
    public static final int GOOD_THRESHOLD = 80;
    /** Scores at or above this (and below good) are "medium" (yellow). */
    public static final int MEDIUM_THRESHOLD = 50;
    private static final String[] LEVEL_CLASSES = {"score-good", "score-medium", "score-bad"};

    private final Label value = new Label("100");
    private final ProgressBar bar = new ProgressBar(1);
    private final Label summary = new Label();

    /**
     * Builds the indicator.
     */
    public ScoreIndicator() {
        getStyleClass().add("score-indicator");
        setSpacing(6);
        Label caption = new Label("Room score");
        caption.getStyleClass().add("muted");
        value.getStyleClass().add("score-value");
        Label outOf = new Label("/ 100");
        outOf.getStyleClass().add("muted");
        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        HBox header = new HBox(6, caption, spacer, value, outOf);
        header.setAlignment(Pos.BASELINE_LEFT);
        bar.setMaxWidth(Double.MAX_VALUE);
        summary.getStyleClass().add("muted");
        getChildren().addAll(header, bar, summary);
    }

    /**
     * Displays an analysis result.
     *
     * @param result the result to show
     */
    public void setResult(AnalysisResult result) {
        int score = result.getScore();
        value.setText(Integer.toString(score));
        bar.setProgress(score / 100.0);
        String level = levelClass(score);
        bar.getStyleClass().removeAll(LEVEL_CLASSES);
        bar.getStyleClass().add(level);
        value.getStyleClass().removeAll(LEVEL_CLASSES);
        value.getStyleClass().add(level);
        summary.setText(String.format("%d errors, %d warnings, %d tips",
                result.countBySeverity(Severity.ERROR), result.countBySeverity(Severity.WARNING),
                result.countBySeverity(Severity.INFO)));
    }

    /**
     * Maps a score to its CSS color class.
     *
     * @param score the score
     * @return {@code score-good}, {@code score-medium} or {@code score-bad}
     */
    public static String levelClass(int score) {
        if (score >= GOOD_THRESHOLD) {
            return "score-good";
        }
        return score >= MEDIUM_THRESHOLD ? "score-medium" : "score-bad";
    }
}
