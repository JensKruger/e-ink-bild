package de.jensk.eink.render;

import de.jensk.eink.events.Event;
import java.awt.geom.Line2D;
import java.time.LocalDate;
import java.util.List;

/** Unten links: die nächsten Ereignisse unter einer Trennlinie. */
public final class EventList {

    public static final int MAX_EVENTS = 3;

    static final int FIRST_BASELINE = 381;
    static final int ROW_HEIGHT = 36;
    static final int TASK_X = 172;
    static final int TASK_WIDTH = 166;
    static final int PERSON_X = 350;
    static final int PERSON_WIDTH = 118;

    private static final int LINE_Y = 340;

    private EventList() {
    }

    public static void draw(Canvas canvas, List<Event> events, LocalDate today) {
        canvas.stroke(new Line2D.Double(Canvas.LEFT, LINE_Y, Canvas.RIGHT, LINE_Y), Canvas.LINE);
        if (events.isEmpty()) {
            canvas.text("Nichts geplant", Canvas.LABEL, Canvas.LEFT, FIRST_BASELINE);
        }
        for (int i = 0; i < Math.min(MAX_EVENTS, events.size()); i++) {
            Event event = events.get(i);
            int baseline = FIRST_BASELINE + i * ROW_HEIGHT;
            canvas.text(date(event.date(), today), Canvas.LABEL, Canvas.LEFT, baseline);
            canvas.text(canvas.fit(event.task(), Canvas.LABEL, TASK_WIDTH), Canvas.LABEL, TASK_X, baseline);
            canvas.text(canvas.fit(event.person(), Canvas.LABEL, PERSON_WIDTH), Canvas.LABEL, PERSON_X, baseline);
        }
    }

    private static String date(LocalDate date, LocalDate today) {
        if (date.equals(today)) {
            return "Heute";
        }
        return date.equals(today.plusDays(1)) ? "Morgen" : Texts.date(date);
    }
}
