package de.jensk.eink.events;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Stream;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

/** Fester Putzplan: Jede Serie wiederholt sich alle vier Wochen. */
@Component
@Profile("!demo")
public class HardcodedEventProvider implements EventProvider {

    private static final int PERIOD_DAYS = 28;

    private static final List<Event> SERIES = List.of(
            new Event(LocalDate.of(2027, 1, 2), "Jens", "Bad putzen"),
            new Event(LocalDate.of(2027, 1, 9), "Luisa", "Küche putzen"),
            new Event(LocalDate.of(2027, 1, 16), "Luisa", "Bad putzen"),
            new Event(LocalDate.of(2027, 1, 23), "Jens", "Küche putzen"));

    @Override
    public List<Event> upcoming(LocalDate from, int count) {
        return SERIES.stream()
                .flatMap(first -> occurrences(first, from).limit(count))
                .sorted(Comparator.comparing(Event::date))
                .limit(count)
                .toList();
    }

    private static Stream<Event> occurrences(Event first, LocalDate from) {
        long daysSinceStart = Math.max(0, ChronoUnit.DAYS.between(first.date(), from));
        long periods = Math.ceilDiv(daysSinceStart, PERIOD_DAYS);
        return Stream.iterate(first.date().plusDays(periods * PERIOD_DAYS), date -> date.plusDays(PERIOD_DAYS))
                .map(date -> new Event(date, first.person(), first.task()));
    }
}
