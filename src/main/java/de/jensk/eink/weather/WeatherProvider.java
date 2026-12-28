package de.jensk.eink.weather;

public interface WeatherProvider {

    /** Ruft das Wetter ab. Wirft eine RuntimeException, wenn das nicht gelingt. */
    Weather fetch();
}
