package de.hshannover.inform.gnuman.gui.components;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import javafx.animation.AnimationTimer;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.Image;
import de.hshannover.inform.gnuman.app.modules.Textures;

/**
 * Transparent overlay that throws game items through the air. Only visible and animated while there is confetti.
 * @author Marc Herschel
 */

public class ConfettiCanvas extends Canvas {
    private static final int PIECES_PER_BURST = 90, MAX_PIECES = 450;
    private static final double GRAVITY = 520, MAX_STEP = 0.05;

    private final Random random = new Random();
    private final List<Piece> pieces = new ArrayList<>();
    private final Image[] images;
    private final AnimationTimer timer;
    private long lastFrame;

    private static class Piece {
        Image image;
        double x, y, speedX, speedY, angle, spin, size;
    }

    public ConfettiCanvas() {
        images = new Image[] {
                Textures.loadStaticImage("game/food.png"),
                Textures.loadStaticImage("game/powerup.png"),
                Textures.loadStaticImage("game/bonus.png"),
                Textures.loadStaticImage("game/gplv3.png"),
                Textures.loadStaticImage("game/life.png")
        };
        timer = new AnimationTimer() {
            @Override
            public void handle(long now) {
                double delta = lastFrame == 0 ? 0 : Math.min((now - lastFrame) / 1e9, MAX_STEP);
                lastFrame = now;
                update(delta);
            }
        };
        setMouseTransparent(true);
        setVisible(false);
    }

    /**
     * Throw confetti.
     * @param x x-Coordinate to start from.
     * @param y y-Coordinate to start from.
     */
    public void burst(double x, double y) {
        for(int i = 0; i < PIECES_PER_BURST && pieces.size() < MAX_PIECES; i++) {
            Piece p = new Piece();
            p.image = images[random.nextInt(images.length)];
            p.x = x;
            p.y = y;
            p.speedX = -520 + random.nextDouble() * 700;
            p.speedY = -520 + random.nextDouble() * 420;
            p.angle = random.nextDouble() * 360;
            p.spin = -270 + random.nextDouble() * 540;
            p.size = p.image == images[0] ? 8 : 18 + random.nextDouble() * 18;
            pieces.add(p);
        }
        setVisible(true);
        timer.start();
    }

    /**
     * Remove all confetti and stop the animation.
     */
    public void clear() {
        timer.stop();
        lastFrame = 0;
        pieces.clear();
        getGraphicsContext2D().clearRect(0, 0, getWidth(), getHeight());
        setVisible(false);
    }

    private void update(double delta) {
        pieces.removeIf(p -> p.y > getHeight() + p.size);
        if(pieces.isEmpty()) { clear(); return; }
        GraphicsContext g = getGraphicsContext2D();
        g.clearRect(0, 0, getWidth(), getHeight());
        for(Piece p : pieces) {
            p.speedY += GRAVITY * delta;
            p.x += p.speedX * delta;
            p.y += p.speedY * delta;
            p.angle += p.spin * delta;
            double height = p.size * p.image.getHeight() / p.image.getWidth();
            g.save();
            g.translate(p.x, p.y);
            g.rotate(p.angle);
            g.drawImage(p.image, -p.size / 2, -height / 2, p.size, height);
            g.restore();
        }
    }
}
