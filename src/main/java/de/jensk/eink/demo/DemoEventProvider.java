package de.jensk.eink.demo;

import de.jensk.eink.events.Event;
import de.jensk.eink.events.EventProvider;
import java.time.LocalDate;
import java.util.List;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

/** Zeigt alle drei Datumsformen: Heute, Morgen und ein späterer Tag. */
@Component
@Profile("demo")
public class DemoEventProvider implements EventProvider {

    @Override
    public List<Event> upcoming(LocalDate from, int count) {
        return List.of(
                        new Event(from, "Jens", "Küche putzen"),
                        new Event(from.plusDays(1), "Luisa", "Grillen"),
                        new Event(from.plusDays(7), "Jens", "Bad putzen"))
                .stream().limit(count).toList();
    }
}
