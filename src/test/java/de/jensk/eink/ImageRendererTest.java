package de.jensk.eink;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import de.jensk.eink.events.HardcodedEventProvider;
import de.jensk.eink.weather.Weather;
import de.jensk.eink.weather.WeatherCondition;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.function.IntToDoubleFunction;
import javax.imageio.ImageIO;
import org.junit.jupiter.api.Test;

/** Zeichnet Beispielbilder nach target/samples, um das Layout mit bloßem Auge zu prüfen. */
class ImageRendererTest {

    private static final int BLACK = 0xFF000000;

    @Test
    void rendersSamples() throws IOException {
        ZonedDateTime afternoon = at(2026, 12, 28, 14);
        sample("regen", afternoon, weather(afternoon, WeatherCondition.RAIN, true,
                i -> 2.5 + 1.5 * Math.sin(i / 3.0), i -> i < 2 ? 0 : i < 5 ? 0.3 : i < 8 ? 1.2 : i < 10 ? 3 : 0));
        ZonedDateTime summer = at(2027, 7, 10, 9);
        sample("sonne-heute", summer, weather(summer, WeatherCondition.CLEAR, true,
                i -> 17 + 14 * Math.sin(i / 4.5), i -> 0));
        ZonedDateTime frost = at(2027, 1, 8, 7);
        sample("frost-morgen", frost, weather(frost, WeatherCondition.SNOW, true,
                i -> -18 + 0.6 * i, i -> i < 6 ? 0.8 : 0));
        ZonedDateTime night = at(2027, 3, 3, 23);
        sample("nacht", night, weather(night, WeatherCondition.PARTLY_CLOUDY, false, i -> 6 - 0.3 * i, i -> 0));
        sample("klare-nacht", night, weather(night, WeatherCondition.CLEAR, false, i -> 6 - 0.3 * i, i -> 0));
        sample("wolkig", summer, weather(summer, WeatherCondition.PARTLY_CLOUDY, true, i -> 20 + i / 2.0, i -> 0));
        sample("gewitter", summer, weather(summer, WeatherCondition.THUNDERSTORM, true,
                i -> i < 5 ? 29 : 19, i -> i > 4 && i < 8 ? 6 : 0));
        sample("nebel", afternoon, weather(afternoon, WeatherCondition.FOG, true, i -> 4, i -> 0));
        sample("veraltet", afternoon.plusHours(5), weather(afternoon, WeatherCondition.OVERCAST, true,
                i -> 4 + i / 5.0, i -> 0));
        sample("ohne-wetter", afternoon, null);
    }

    @Test
    void staysIdenticalWithinTheSameHour() {
        ZonedDateTime now = at(2026, 12, 28, 14);
        Weather weather = weather(now, WeatherCondition.RAIN, true, i -> i, i -> 1);
        byte[] first = MonochromeEncoder.encode(render(now, weather));
        byte[] later = MonochromeEncoder.encode(render(now.plusMinutes(59), weather));
        assertArrayEquals(first, later);
    }

    private static void sample(String name, ZonedDateTime now, Weather weather) throws IOException {
        BufferedImage image = render(now, weather);
        Path directory = Files.createDirectories(Path.of("target", "samples"));
        ImageIO.write(image, "png", directory.resolve(name + ".png").toFile());

        assertEquals(48_000, MonochromeEncoder.encode(image).length);
        for (int y = 0; y < ImageRenderer.HEIGHT; y++) {
            for (int x = 0; x < ImageRenderer.WIDTH; x++) {
                boolean margin = x < 28 || x >= 772 || y < 24 || y >= 462;
                assertTrue(!margin || image.getRGB(x, y) != BLACK, name + ": Rand verletzt bei " + x + "," + y);
            }
        }
    }

    private static BufferedImage render(ZonedDateTime now, Weather weather) {
        return ImageRenderer.render(now, Optional.ofNullable(weather),
                new HardcodedEventProvider().upcoming(now.toLocalDate(), 3));
    }

    private static Weather weather(ZonedDateTime start, WeatherCondition condition, boolean daylight,
                                   IntToDoubleFunction temperature, IntToDoubleFunction precipitation) {
        List<Weather.Hour> hours = new ArrayList<>();
        double max = Double.NEGATIVE_INFINITY;
        double min = Double.POSITIVE_INFINITY;
        for (int i = 0; i < 24; i++) {
            double value = temperature.applyAsDouble(i);
            max = Math.max(max, value);
            min = Math.min(min, value);
            hours.add(new Weather.Hour(start.plusHours(i).toInstant(), value,
                    precipitation.applyAsDouble(i), condition, daylight));
        }
        LocalDate today = start.toLocalDate();
        WeatherCondition[] preview = {condition, WeatherCondition.PARTLY_CLOUDY, WeatherCondition.CLEAR,
                WeatherCondition.SNOW};
        List<Weather.Day> days = new ArrayList<>();
        for (int i = 0; i < 4; i++) {
            days.add(new Weather.Day(today.plusDays(i), max - i, min - i, preview[i]));
        }
        return new Weather(start.toInstant(),
                new Weather.Current(temperature.applyAsDouble(0), condition, daylight), hours, days);
    }

    private static ZonedDateTime at(int year, int month, int day, int hour) {
        return ZonedDateTime.of(year, month, day, hour, 0, 0, 0, ZoneId.of("Europe/Berlin"));
    }
}
