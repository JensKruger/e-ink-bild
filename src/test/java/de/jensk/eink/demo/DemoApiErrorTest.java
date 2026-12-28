package de.jensk.eink.demo;

import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertTrue;

import de.jensk.eink.ImageRenderer;
import de.jensk.eink.events.EventProvider;
import de.jensk.eink.weather.WeatherProvider;
import de.jensk.eink.weather.WeatherService;
import java.nio.file.Files;
import java.nio.file.Path;
import javax.imageio.ImageIO;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

/** Das Profil schaltet über die Profilgruppe auch die übrigen Demodaten ein. */
@SpringBootTest
@ActiveProfiles("demo-api-fehler")
class DemoApiErrorTest {

    @Autowired
    private WeatherProvider provider;
    @Autowired
    private WeatherService weather;
    @Autowired
    private EventProvider events;
    @Autowired
    private ImageRenderer renderer;

    @Test
    void showsDemoEventsWithoutWeather() throws Exception {
        assertInstanceOf(DemoFailingWeatherProvider.class, provider);
        assertInstanceOf(DemoEventProvider.class, events);
        assertTrue(weather.latest().isEmpty());

        Path directory = Files.createDirectories(Path.of("target", "samples"));
        ImageIO.write(renderer.render(), "png", directory.resolve("demo-api-fehler.png").toFile());
    }
}
