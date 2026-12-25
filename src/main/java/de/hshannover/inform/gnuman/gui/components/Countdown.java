package de.hshannover.inform.gnuman.gui.components;

import javafx.animation.Interpolator;
import javafx.animation.KeyFrame;
import javafx.animation.KeyValue;
import javafx.animation.Timeline;
import javafx.geometry.Bounds;
import javafx.scene.effect.DropShadow;
import javafx.scene.layout.Pane;
import javafx.scene.paint.Color;
import javafx.scene.shape.Arc;
import javafx.scene.shape.ArcType;
import javafx.scene.shape.Circle;
import javafx.scene.shape.StrokeLineCap;
import javafx.scene.text.Font;
import javafx.scene.text.Text;
import javafx.scene.text.TextBoundsType;
import javafx.util.Duration;

/**
 * An animated countdown. Shows the remaining seconds in a circle that empties until the time is up.
 * @author Marc Herschel
 */

public class Countdown extends Pane {
    private static final double STROKE_WIDTH = 6, POP_SCALE = 1.4, POP_MILLIS = 300;
    private static final Color COLOR = Color.rgb(255, 42, 153);

    private final Timeline timeline = new Timeline();

    /**
     * @param seconds to count down from
     * @param size width and height of the circle
     * @param onFinished called once the time is up
     */
    public Countdown(int seconds, double size, Runnable onFinished) {
        double center = size / 2, radius = (size - STROKE_WIDTH) / 2;
        setPrefSize(size, size);

        Circle track = new Circle(center, center, radius, Color.TRANSPARENT);
        track.setStroke(COLOR.deriveColor(0, 1, 1, 0.25));
        track.setStrokeWidth(STROKE_WIDTH);

        Arc remaining = new Arc(center, center, radius, radius, 90, 360);
        remaining.setType(ArcType.OPEN);
        remaining.setFill(Color.TRANSPARENT);
        remaining.setStroke(COLOR);
        remaining.setStrokeWidth(STROKE_WIDTH);
        remaining.setStrokeLineCap(StrokeLineCap.ROUND);
        remaining.setEffect(new DropShadow(12, COLOR));

        Text number = new Text();
        number.setFont(Font.loadFont(getClass().getResourceAsStream("/css/fonts/menu.ttf"), size * 0.45));
        number.setFill(Color.WHITE);
        number.setBoundsType(TextBoundsType.VISUAL);
        showNumber(number, seconds, center);

        getChildren().addAll(track, remaining, number);

        for(int i = 0; i < seconds; i++) {
            int left = seconds - i;
            Duration second = Duration.seconds(i);
            timeline.getKeyFrames().addAll(
                new KeyFrame(second, e -> showNumber(number, left, center), new KeyValue(number.scaleXProperty(), POP_SCALE), new KeyValue(number.scaleYProperty(), POP_SCALE)),
                new KeyFrame(second.add(Duration.millis(POP_MILLIS)), new KeyValue(number.scaleXProperty(), 1, Interpolator.EASE_OUT), new KeyValue(number.scaleYProperty(), 1, Interpolator.EASE_OUT)),
                new KeyFrame(second.add(Duration.millis(999)), new KeyValue(number.scaleXProperty(), 1), new KeyValue(number.scaleYProperty(), 1))
            );
        }
        timeline.getKeyFrames().add(new KeyFrame(Duration.seconds(seconds), new KeyValue(remaining.lengthProperty(), 0, Interpolator.LINEAR)));
        timeline.setOnFinished(e -> { showNumber(number, 0, center); onFinished.run(); });
    }

    public void start() { timeline.play(); }

    //The font has uneven spacing, so center the visible part of the digit.
    private static void showNumber(Text number, int value, double center) {
        number.setText(String.valueOf(value));
        Bounds bounds = number.getLayoutBounds();
        number.setX(number.getX() + center - bounds.getCenterX());
        number.setY(number.getY() + center - bounds.getCenterY());
    }
}
