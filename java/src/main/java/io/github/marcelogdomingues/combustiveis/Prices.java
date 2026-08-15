package io.github.marcelogdomingues.combustiveis;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** Helpers for DGEG price strings and common fuel-type ids. */
public final class Prices {

    private Prices() {
    }

    /** Common fuel-type ids. */
    public static final int GASOLINA_95 = 3201;
    public static final int GASOLINA_95_ESPECIAL = 3205;
    public static final int GASOLINA_98 = 3400;
    public static final int GASOLEO_SIMPLES = 2101;
    public static final int GASOLEO_ESPECIAL = 2105;
    public static final int GASOLEO_COLORIDO = 2150;

    private static final Pattern PRICE = Pattern.compile("(\\d+),(\\d+)");

    /**
     * Parse a DGEG localized price string into a double.
     *
     * <pre>Prices.parse("1,889 €")       // 1.889
     * Prices.parse("1,889 €/litro") // 1.889</pre>
     *
     * @return the price, or {@link Double#NaN} if it can't be parsed.
     */
    public static double parse(String price) {
        if (price == null || price.isEmpty()) {
            return Double.NaN;
        }
        Matcher m = PRICE.matcher(price.replaceAll("\\s", ""));
        if (m.find()) {
            return Double.parseDouble(m.group(1) + "." + m.group(2));
        }
        try {
            return Double.parseDouble(price.replace(",", "."));
        } catch (NumberFormatException e) {
            return Double.NaN;
        }
    }
}
