package de.jensk.eink.render;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import de.jensk.eink.weather.WeatherCondition;
import java.awt.image.BufferedImage;
import java.time.LocalDate;
import java.util.stream.IntStream;
import org.junit.jupiter.api.Test;

/** Misst mit den echten Schriften, ob die längsten Texte in ihre Spalten passen. */
class LayoutTest {

    private static final int GAP = 8;

    private final Canvas canvas = new Canvas(new BufferedImage(800, 480, BufferedImage.TYPE_BYTE_BINARY));

    @Test
    void currentWeatherFitsBesideTheDate() {
        double textX = Canvas.LEFT + canvas.heroWidth("\u221218°") + WeatherPanel.ICON_GAP + WeatherIcons.LARGE
                + WeatherPanel.TEXT_GAP;
        int widestDate = IntStream.range(0, 366)
                .map(day -> canvas.width(Texts.date(LocalDate.of(2027, 1, 1).plusDays(day)), Canvas.LARGE))
                .max().orElseThrow();
        double dateX = Canvas.RIGHT - widestDate;
        for (WeatherCondition condition : WeatherCondition.values()) {
            String word = condition.word(true);
            assertTrue(textX + canvas.width(word, Canvas.LARGE) + GAP <= dateX, word);
        }
        assertTrue(textX + canvas.width(Texts.highLow(-12, -18), Canvas.LARGE) <= Canvas.RIGHT);
    }

    @Test
    void allDatesFit() {
        for (int day = 0; day < 366; day++) {
            String date = Texts.date(LocalDate.of(2027, 1, 1).plusDays(day));
            assertTrue(Canvas.LEFT + canvas.width(date, Canvas.LABEL) + GAP <= EventList.TASK_X, date);
        }
    }

    @Test
    void forecastFits() {
        assertTrue(ForecastStrip.VALUES_X + canvas.width(Texts.highLow(-12, -18), Canvas.LABEL) <= Canvas.RIGHT);
    }

    @Test
    void eventsFitAndLongTextsAreShortened() {
        assertEquals("Küche putzen", canvas.fit("Küche putzen", Canvas.LABEL, EventList.TASK_WIDTH));
        String shortened = canvas.fit("Kellerabteil entrümpeln und Sperrmüll anmelden", Canvas.LABEL,
                EventList.TASK_WIDTH);
        assertTrue(shortened.endsWith("…"));
        assertTrue(canvas.width(shortened, Canvas.LABEL) <= EventList.TASK_WIDTH);
    }

    @Test
    void mapsPrecipitationToDropsAndFlakes() {
        int[] levels = {0, 0, 1, 1, 2, 2, 3, 3, 4, 4};
        assertLevels(WeatherCondition.RAIN, new double[] {0, 0.05, 0.1, 0.4, 0.5, 2.4, 2.5, 4.9, 5, 30}, levels);
        assertLevels(WeatherCondition.THUNDERSTORM, new double[] {0, 0.05, 0.1, 0.4, 0.5, 2.4, 2.5, 4.9, 5, 30},
                levels);
        assertLevels(WeatherCondition.SNOW, new double[] {0, 0.05, 0.1, 0.4, 0.5, 0.9, 1, 1.9, 2, 10}, levels);
    }

    private static void assertLevels(WeatherCondition condition, double[] millimeters, int[] levels) {
        for (int i = 0; i < levels.length; i++) {
            assertEquals(levels[i], WeatherIcons.level(condition, millimeters[i]),
                    condition + " " + millimeters[i] + " mm");
        }
    }

    @Test
    void barsUseTheFullRangeOnlyForRealDifferences() {
        assertEquals(20, WeatherPanel.barHeight(-10, -10, 10), 1e-9);
        assertEquals(66, WeatherPanel.barHeight(10, -10, 10), 1e-9);
        assertEquals(43,WeatherPanel.barHeight(4, 4, 4), 1e-9);
    }

    @Test
    void formatsTemperatures() {
        assertEquals("0°", Texts.degrees(-0.4));
        assertEquals("\u22123°", Texts.degrees(-3.2));
    }
}
