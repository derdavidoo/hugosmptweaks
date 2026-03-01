package de.derdavidoo.hugosmptweaks.pricing;

public final class PriceParser {

    private PriceParser() {
    }

    /**
     * Parses a price string that may contain thousands separators and either comma or dot decimals.
     */
    public static double parsePrice(String line) {
        String raw = line.replaceAll("[^0-9.,]", "");
        if (raw.isEmpty()) throw new NumberFormatException("Empty numeric content");

        boolean hasComma = raw.contains(",");
        boolean hasDot = raw.contains(".");

        if (hasComma && hasDot) {
            int lastComma = raw.lastIndexOf(',');
            int lastDot = raw.lastIndexOf('.');
            if (lastComma > lastDot) {
                raw = raw.replace(".", "");
                raw = raw.replace(",", ".");
            } else {
                raw = raw.replace(",", "");
            }
        } else if (hasComma) {
            raw = raw.replace(".", "");
            raw = raw.replace(",", ".");
        } else {
            int firstDot = raw.indexOf('.');
            int lastDot = raw.lastIndexOf('.');
            if (firstDot != -1 && firstDot != lastDot) {
                raw = raw.replace(".", "");
            }
        }

        return Double.parseDouble(raw);
    }
}
