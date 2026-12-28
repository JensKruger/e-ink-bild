package de.jensk.eink.render;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import de.jensk.eink.weather.WeatherCondition;
import java.awt.image.BufferedImage;
import java.time.LocalDate;
import org.junit.jupiter.api.Test;

/** Misst mit den echten Schriften, ob die längsten Texte in ihre Spalten passen. */
class LayoutTest {

    private static final int GAP = 8;
    private static final int ICON_LEFT = Canvas.RIGHT - WeatherIcons.LARGE_SIZE;

    private final Canvas canvas = new Canvas(new BufferedImage(800, 480, BufferedImage.TYPE_BYTE_BINARY));

    @Test
    void currentWeatherFits() {
        assertTrue(Canvas.LEFT + canvas.heroWidth("\u221218°") + GAP <= Canvas.CENTER);
        for (WeatherCondition condition : WeatherCondition.values()) {
            assertFits(condition.word(true), ICON_LEFT - Canvas.CENTER - GAP);
        }
        assertFits(Texts.highLow(-12, -18), ICON_LEFT - Canvas.CENTER - GAP);
        assertFits("Stand 08:08", ICON_LEFT - Canvas.CENTER - GAP);
    }

    @Test
    void allDatesFit() {
        for (int day = 0; day < 366; day++) {
            String date = Texts.date(LocalDate.of(2027, 1, 1).plusDays(day));
            assertTrue(Canvas.LEFT + canvas.heroWidth(date) <= Canvas.RIGHT, date);
            assertTrue(canvas.width(date, Canvas.LARGE) <= ICON_LEFT - Canvas.CENTER - GAP, date);
            assertTrue(canvas.width(date, Canvas.BODY) <= Canvas.MIDDLE - Canvas.LEFT - GAP, date);
        }
    }

    @Test
    void forecastFits() {
        int available = Canvas.MIDDLE - Canvas.LEFT - ForecastStrip.VALUES_OFFSET - GAP;
        assertTrue(canvas.width(Texts.highLow(-12, -18), Canvas.SMALL) <= available);
    }

    @Test
    void eventsFitAndLongTextsAreShortened() {
        assertEquals("Küche putzen", canvas.fit("Küche putzen", Canvas.BODY, EventList.TASK_WIDTH));
        String shortened = canvas.fit("Kellerabteil entrümpeln und Sperrmüll anmelden", Canvas.BODY,
                EventList.TASK_WIDTH);
        assertTrue(shortened.endsWith("…"));
        assertTrue(canvas.width(shortened, Canvas.BODY) <= EventList.TASK_WIDTH);
    }

    @Test
    void curveDoesNotOvershoot() {
        MonotoneCurve curve = new MonotoneCurve(new double[] {0, 0, 10, 10, 3});
        for (double x = 0; x <= 4; x += 0.01) {
            assertTrue(curve.at(x) >= -1e-9 && curve.at(x) <= 10 + 1e-9);
        }
        assertEquals(10, curve.at(2), 1e-9);
        assertEquals(3, curve.at(4), 1e-9);
    }

    @Test
    void formatsTemperatures() {
        assertEquals("0°", Texts.degrees(-0.4));
        assertEquals("\u22123°", Texts.degrees(-3.2));
    }

    private void assertFits(String text, int available) {
        assertTrue(canvas.width(text, Canvas.LARGE) <= available, text);
    }
}
