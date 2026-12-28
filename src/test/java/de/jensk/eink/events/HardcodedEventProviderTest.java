package de.jensk.eink.events;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.time.LocalDate;
import java.util.List;
import org.junit.jupiter.api.Test;

class HardcodedEventProviderTest {

    private final EventProvider provider = new HardcodedEventProvider();

    @Test
    void showsFirstThreeBeforeTheSeriesStart() {
        assertEquals(List.of(
                new Event(LocalDate.of(2027, 1, 2), "Jens", "Bad putzen"),
                new Event(LocalDate.of(2027, 1, 9), "Luisa", "Küche putzen"),
                new Event(LocalDate.of(2027, 1, 16), "Luisa", "Bad putzen")),
                provider.upcoming(LocalDate.of(2026, 12, 28), 3));
    }

    @Test
    void keepsEventOnItsDayAndDropsItAfterwards() {
        assertEquals(LocalDate.of(2027, 1, 2), provider.upcoming(LocalDate.of(2027, 1, 2), 3).getFirst().date());
        assertEquals(LocalDate.of(2027, 1, 9), provider.upcoming(LocalDate.of(2027, 1, 3), 3).getFirst().date());
    }

    @Test
    void repeatsEveryFourWeeks() {
        assertEquals(List.of(
                new Event(LocalDate.of(2027, 1, 23), "Jens", "Küche putzen"),
                new Event(LocalDate.of(2027, 1, 30), "Jens", "Bad putzen"),
                new Event(LocalDate.of(2027, 2, 6), "Luisa", "Küche putzen")),
                provider.upcoming(LocalDate.of(2027, 1, 17), 3));
    }

    @Test
    void staysWeeklyAcrossDaylightSavingAndNewYear() {
        LocalDate expected = LocalDate.of(2027, 1, 2);
        for (Event event : provider.upcoming(LocalDate.of(2027, 1, 1), 120)) {
            assertEquals(expected, event.date());
            expected = expected.plusWeeks(1);
        }
    }
}
