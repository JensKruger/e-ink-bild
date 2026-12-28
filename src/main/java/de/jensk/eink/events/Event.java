package de.jensk.eink.events;

import java.time.LocalDate;

public record Event(LocalDate date, String person, String task) {
}
