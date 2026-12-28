package de.jensk.eink;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;

import java.awt.image.BufferedImage;
import org.junit.jupiter.api.Test;

class MonochromeEncoderTest {

    private static final int BLACK = 0x000000;
    private static final int WHITE = 0xFFFFFF;

    @Test
    void setsBlackPixelsMsbFirstRowByRow() {
        BufferedImage image = new BufferedImage(16, 2, BufferedImage.TYPE_INT_RGB);
        for (int y = 0; y < 2; y++) {
            for (int x = 0; x < 16; x++) {
                image.setRGB(x, y, WHITE);
            }
        }
        image.setRGB(0, 0, BLACK);
        image.setRGB(15, 0, BLACK);
        image.setRGB(9, 1, BLACK);

        assertArrayEquals(new byte[] {(byte) 0x80, 0x01, 0x00, 0x40}, MonochromeEncoder.encode(image));
    }

    @Test
    void rendersFullDisplaySize() {
        assertEquals(48_000, MonochromeEncoder.encode(new ImageRenderer().render()).length);
    }
}
