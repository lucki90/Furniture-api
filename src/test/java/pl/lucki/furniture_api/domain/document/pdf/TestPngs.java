package pl.lucki.furniture_api.domain.document.pdf;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.UncheckedIOException;
import javax.imageio.ImageIO;

/** Obrazy PNG do testów widoków oferty: prosty rysunek prostokątów na białym tle. */
public final class TestPngs {

    private TestPngs() {
    }

    public static byte[] drawing(int width, int height) {
        BufferedImage image = new BufferedImage(width, height, BufferedImage.TYPE_INT_RGB);
        Graphics2D graphics = image.createGraphics();
        graphics.setColor(Color.WHITE);
        graphics.fillRect(0, 0, width, height);
        graphics.setColor(new Color(55, 65, 81));
        graphics.setStroke(new BasicStroke(Math.max(1f, width / 400f)));
        graphics.drawRect(width / 20, height / 10, width * 9 / 10, height * 4 / 5);
        int cabinets = 5;
        for (int index = 1; index < cabinets; index++) {
            int x = width / 20 + index * (width * 9 / 10) / cabinets;
            graphics.drawLine(x, height / 10, x, height * 9 / 10);
        }
        graphics.dispose();
        try (ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            ImageIO.write(image, "png", out);
            return out.toByteArray();
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }
}
