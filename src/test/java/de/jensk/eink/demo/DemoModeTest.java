package de.jensk.eink.demo;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;

import de.jensk.eink.ImageRenderer;
import de.jensk.eink.MonochromeEncoder;
import de.jensk.eink.events.EventProvider;
import de.jensk.eink.weather.WeatherProvider;
import java.awt.image.BufferedImage;
import java.nio.file.Files;
import java.nio.file.Path;
import javax.imageio.ImageIO;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

/** Startet die ganze Anwendung im Demomodus und legt das Bild in target/samples ab. */
@SpringBootTest
@ActiveProfiles("demo")
class DemoModeTest {

    @Autowired
    private WeatherProvider weather;
    @Autowired
    private EventProvider events;
    @Autowired
    private ImageRenderer renderer;

    @Test
    void usesOnlyDemoDataAndAlwaysDrawsTheSameImage() throws Exception {
        assertInstanceOf(DemoWeatherProvider.class, weather);
        assertInstanceOf(DemoEventProvider.class, events);

        BufferedImage image = renderer.render();
        assertArrayEquals(MonochromeEncoder.encode(image), MonochromeEncoder.encode(renderer.render()));
        Path directory = Files.createDirectories(Path.of("target", "samples"));
        ImageIO.write(image, "png", directory.resolve("demo.png").toFile());
    }
}
