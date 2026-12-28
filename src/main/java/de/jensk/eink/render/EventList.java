package de.jensk.eink.render;

import de.jensk.eink.events.Event;
import java.awt.geom.RoundRectangle2D;
import java.time.LocalDate;
import java.util.List;

/** Untere Bildhälfte: die nächsten Ereignisse. */
public final class EventList {

    public static final int MAX_EVENTS = 3;

    static final int PERSON_WIDTH = 184;
    static final int TASK_WIDTH = Canvas.RIGHT - Canvas.CENTER;

    private static final int TITLE_BASELINE = 344;
    private static final int FIRST_BASELINE = 384;
    private static final int ROW_HEIGHT = 35;

    private EventList() {
    }

    public static void draw(Canvas canvas, List<Event> events, LocalDate today) {
        canvas.text("Anstehende Ereignisse", Canvas.SMALL, Canvas.LEFT, TITLE_BASELINE);
        if (events.isEmpty()) {
            canvas.text("Nichts geplant", Canvas.BODY, Canvas.LEFT, FIRST_BASELINE);
        }
        for (int i = 0; i < Math.min(MAX_EVENTS, events.size()); i++) {
            Event event = events.get(i);
            int baseline = FIRST_BASELINE + i * ROW_HEIGHT;
            drawDate(canvas, event.date(), today, baseline);
            canvas.text(canvas.fit(event.person(), Canvas.BODY, PERSON_WIDTH), Canvas.BODY, Canvas.MIDDLE, baseline);
            canvas.text(canvas.fit(event.task(), Canvas.BODY, TASK_WIDTH), Canvas.BODY, Canvas.CENTER, baseline);
        }
    }

    private static void drawDate(Canvas canvas, LocalDate date, LocalDate today, int baseline) {
        if (date.equals(today)) {
            int width = canvas.width("Heute", Canvas.BODY);
            canvas.fill(new RoundRectangle2D.Double(Canvas.LEFT - 10, baseline - 26, width + 20, 32, 16, 16));
            canvas.whiteText("Heute", Canvas.BODY, Canvas.LEFT, baseline);
        } else {
            String text = date.equals(today.plusDays(1)) ? "Morgen" : Texts.date(date);
            canvas.text(text, Canvas.BODY, Canvas.LEFT, baseline);
        }
    }
}
