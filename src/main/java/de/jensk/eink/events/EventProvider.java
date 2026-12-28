package de.jensk.eink.events;

import java.time.LocalDate;
import java.util.List;

public interface EventProvider {

    /** Liefert die nächsten Ereignisse ab dem angegebenen Tag (einschließlich), zeitlich sortiert. */
    List<Event> upcoming(LocalDate from, int count);
}
