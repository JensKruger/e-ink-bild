package de.jensk.eink.weather;

import java.net.http.HttpClient;
import java.time.Clock;
import java.time.Duration;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Profile;
import org.springframework.http.client.JdkClientHttpRequestFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

/** Wetterdaten von https://open-meteo.com (CC BY 4.0). Private Nutzung ist ohne API-Key erlaubt. */
@Component
@Profile("!demo")
public class OpenMeteoClient implements WeatherProvider {

    private static final Duration TIMEOUT = Duration.ofSeconds(5);
    private static final String URL = "https://api.open-meteo.com/v1/forecast"
            + "?latitude={latitude}&longitude={longitude}"
            + "&current=temperature_2m,weather_code,is_day"
            + "&hourly=temperature_2m,precipitation,weather_code,is_day"
            + "&daily=temperature_2m_max,temperature_2m_min,weather_code"
            + "&forecast_days=5&timezone={timezone}&timeformat=unixtime";

    private final RestClient http;
    private final Clock clock;
    private final double latitude;
    private final double longitude;

    public OpenMeteoClient(Clock clock,
                           @Value("${weather.latitude}") double latitude,
                           @Value("${weather.longitude}") double longitude) {
        this.clock = clock;
        this.latitude = latitude;
        this.longitude = longitude;
        JdkClientHttpRequestFactory factory = new JdkClientHttpRequestFactory(
                HttpClient.newBuilder().connectTimeout(TIMEOUT).build());
        factory.setReadTimeout(TIMEOUT);
        this.http = RestClient.builder().requestFactory(factory).build();
    }

    @Override
    public Weather fetch() {
        OpenMeteoResponse response = http.get()
                .uri(URL, latitude, longitude, clock.getZone().getId())
                .retrieve()
                .body(OpenMeteoResponse.class);
        if (response == null) {
            throw new IllegalStateException("Leere Antwort von Open-Meteo");
        }
        return response.toWeather(clock.instant(), clock.getZone());
    }
}
