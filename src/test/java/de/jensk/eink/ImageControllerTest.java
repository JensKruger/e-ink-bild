package de.jensk.eink;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import de.jensk.eink.events.HardcodedEventProvider;
import de.jensk.eink.weather.WeatherService;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneId;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

class ImageControllerTest {

    private final Clock clock = Clock.fixed(Instant.parse("2026-12-28T13:00:00Z"), ZoneId.of("Europe/Berlin"));
    private final WeatherService noWeather = new WeatherService(() -> {
        throw new IllegalStateException("offline");
    }, clock);
    private final MockMvc mvc = MockMvcBuilders.standaloneSetup(new ImageController(
            new ImageRenderer(noWeather, new HardcodedEventProvider(), clock))).build();

    @Test
    void servesImageAndAnswers304ForKnownEtag() throws Exception {
        MockHttpServletResponse first = mvc.perform(get("/image.bin"))
                .andExpect(status().isOk())
                .andReturn().getResponse();
        String etag = first.getHeader(HttpHeaders.ETAG);
        assertEquals(48_000, first.getContentAsByteArray().length);
        assertNotNull(etag);

        mvc.perform(get("/image.bin").header(HttpHeaders.IF_NONE_MATCH, etag))
                .andExpect(status().isNotModified())
                .andExpect(content().bytes(new byte[0]));
        mvc.perform(get("/image.bin").header(HttpHeaders.IF_NONE_MATCH, "\"alt\""))
                .andExpect(status().isOk());
    }

    @Test
    void servesPngPreview() throws Exception {
        mvc.perform(get("/image.png"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.IMAGE_PNG));
    }
}
