package de.jensk.eink;

import de.jensk.eink.events.Event;
import de.jensk.eink.events.EventProvider;
import de.jensk.eink.render.Canvas;
import de.jensk.eink.render.EventList;
import de.jensk.eink.render.ForecastStrip;
import de.jensk.eink.render.WeatherPanel;
import de.jensk.eink.weather.Weather;
import de.jensk.eink.weather.WeatherService;
import java.awt.image.BufferedImage;
import java.time.Clock;
import java.time.LocalDate;
import java.time.ZonedDateTime;
import java.util.List;
import java.util.Optional;
import org.springframework.stereotype.Component;

/**
 * Zeichnet das Bild für das Display: oben das Wetter, unten die nächsten Ereignisse.
 * Es enthält bewusst keine Uhrzeit, sonst würde das Display bei jeder Abfrage neu zeichnen.
 */
@Component
public class ImageRenderer {

    public static final int WIDTH = 800;
    public static final int HEIGHT = 480;

    private final WeatherService weather;
    private final EventProvider events;
    private final Clock clock;

    public ImageRenderer(WeatherService weather, EventProvider events, Clock clock) {
        this.weather = weather;
        this.events = events;
        this.clock = clock;
    }

    public BufferedImage render() {
        ZonedDateTime now = ZonedDateTime.now(clock);
        return render(now, weather.latest(), events.upcoming(now.toLocalDate(), EventList.MAX_EVENTS));
    }

    static BufferedImage render(ZonedDateTime now, Optional<Weather> weather, List<Event> events) {
        BufferedImage image = new BufferedImage(WIDTH, HEIGHT, BufferedImage.TYPE_BYTE_BINARY);
        LocalDate today = now.toLocalDate();
        try (Canvas canvas = new Canvas(image)) {
            if (weather.isPresent()) {
                WeatherPanel.draw(canvas, weather.get(), now);
                ForecastStrip.draw(canvas, weather.get(), today);
            } else {
                WeatherPanel.drawUnavailable(canvas, now);
            }
            EventList.draw(canvas, events, today);
        }
        return image;
    }
}
