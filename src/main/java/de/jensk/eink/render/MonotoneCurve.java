package de.jensk.eink.render;

/**
 * Glatte Kurve durch Werte im Abstand 1 (Fritsch-Carlson). Sie schwingt zwischen den Stützstellen
 * nicht über und zeigt deshalb keine Temperaturen, die nicht vorhergesagt sind.
 */
final class MonotoneCurve {

    private final double[] values;
    private final double[] slopes;

    MonotoneCurve(double[] values) {
        if (values.length < 2) {
            throw new IllegalArgumentException("Mindestens zwei Werte nötig");
        }
        this.values = values.clone();
        this.slopes = slopes(values);
    }

    double at(double position) {
        int i = Math.clamp((int) Math.floor(position), 0, values.length - 2);
        double t = position - i;
        double t2 = t * t;
        double t3 = t2 * t;
        return (2 * t3 - 3 * t2 + 1) * values[i] + (t3 - 2 * t2 + t) * slopes[i]
                + (3 * t2 - 2 * t3) * values[i + 1] + (t3 - t2) * slopes[i + 1];
    }

    private static double[] slopes(double[] values) {
        int last = values.length - 1;
        double[] slopes = new double[values.length];
        slopes[0] = values[1] - values[0];
        slopes[last] = values[last] - values[last - 1];
        for (int i = 1; i < last; i++) {
            double before = values[i] - values[i - 1];
            double after = values[i + 1] - values[i];
            // Harmonisches Mittel; an Hoch- und Tiefpunkten waagerecht.
            slopes[i] = before * after <= 0 ? 0 : 2 * before * after / (before + after);
        }
        return slopes;
    }
}
