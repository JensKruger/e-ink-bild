package de.jensk.eink.weather;

/** Wetterlage nach WMO-Code: Das Symbol zeigt die Gruppe, das Wort die Nuance. */
public enum WeatherCondition {

    CLEAR(Symbol.CLEAR, "Sonnig", "Klar"),
    MOSTLY_CLEAR(Symbol.CLEAR, "Heiter", "Klar"),
    PARTLY_CLOUDY(Symbol.CLOUD, "Wolkig"),
    OVERCAST(Symbol.CLOUD, "Bedeckt"),
    FOG(Symbol.FOG, "Nebel"),
    DRIZZLE(Symbol.RAIN, "Nieselregen"),
    FREEZING_RAIN(Symbol.RAIN, "Eisregen"),
    RAIN(Symbol.RAIN, "Regen"),
    SHOWERS(Symbol.RAIN, "Schauer"),
    SNOW(Symbol.SNOW, "Schnee"),
    THUNDERSTORM(Symbol.THUNDERSTORM, "Gewitter");

    public enum Symbol { CLEAR, CLOUD, FOG, RAIN, SNOW, THUNDERSTORM }

    private final Symbol symbol;
    private final String dayWord;
    private final String nightWord;

    WeatherCondition(Symbol symbol, String word) {
        this(symbol, word, word);
    }

    WeatherCondition(Symbol symbol, String dayWord, String nightWord) {
        this.symbol = symbol;
        this.dayWord = dayWord;
        this.nightWord = nightWord;
    }

    public Symbol symbol() {
        return symbol;
    }

    public boolean wet() {
        return symbol == Symbol.RAIN || symbol == Symbol.SNOW || symbol == Symbol.THUNDERSTORM;
    }

    public String word(boolean daylight) {
        return daylight ? dayWord : nightWord;
    }

    public static WeatherCondition ofWmoCode(int code) {
        return switch (code) {
            case 0 -> CLEAR;
            case 1 -> MOSTLY_CLEAR;
            case 2 -> PARTLY_CLOUDY;
            case 3 -> OVERCAST;
            case 45, 48 -> FOG;
            case 51, 53, 55 -> DRIZZLE;
            case 56, 57, 66, 67 -> FREEZING_RAIN;
            case 61, 63, 65 -> RAIN;
            case 80, 81, 82 -> SHOWERS;
            case 71, 73, 75, 77, 85, 86 -> SNOW;
            case 95, 96, 97, 99 -> THUNDERSTORM;
            default -> throw new IllegalArgumentException("Unbekannter Wettercode: " + code);
        };
    }
}
