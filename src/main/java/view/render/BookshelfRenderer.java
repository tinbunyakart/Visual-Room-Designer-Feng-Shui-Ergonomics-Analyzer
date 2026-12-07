package view.render;

import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;
import model.Bookshelf;

/**
 * Draws a bookshelf: a solid back panel, vertical shelf dividers splitting it into one bay per
 * shelf, and colored book spines lined up toward the open front.
 */
public class BookshelfRenderer implements ObjectRenderer<Bookshelf> {

    private static final Color BODY = Color.web("#e2c9a6");
    private static final Color OUTLINE = Color.web("#7a5634");
    private static final Color[] SPINES = {
        Color.web("#e76f51"), Color.web("#2a9d8f"), Color.web("#e9c46a"), Color.web("#264653"), Color.web("#9b5de5")
    };

    /**
     * Creates a stateless bookshelf renderer.
     */
    public BookshelfRenderer() {
        super();
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public void render(GraphicsContext gc, Bookshelf bookshelf, double w, double h) {
        double left = -w / 2;
        double top = -h / 2;
        RenderUtils.roundedBox(gc, left, top, w, h, 2, BODY, OUTLINE);
        RenderUtils.line(gc, left, top + 1.5, w / 2, top + 1.5, 3, OUTLINE);

        int bays = Math.max(1, bookshelf.getShelfCount());
        double bayW = w / bays;
        double bookTop = top + h * 0.2;
        double bookH = h * 0.62;
        for (int i = 0; i < bays; i++) {
            double bayLeft = left + i * bayW;
            if (i > 0) {
                RenderUtils.line(gc, bayLeft, top + 2, bayLeft, h / 2 - 2, 1.5, OUTLINE);
            }
            int books = 3;
            double bookW = (bayW - 6) / books;
            for (int b = 0; b < books; b++) {
                gc.setFill(SPINES[(i * books + b) % SPINES.length]);
                gc.fillRect(bayLeft + 3 + b * bookW, bookTop + (b % 2) * h * 0.05, Math.max(1, bookW - 1),
                        bookH - (b % 2) * h * 0.05);
            }
        }
    }
}
