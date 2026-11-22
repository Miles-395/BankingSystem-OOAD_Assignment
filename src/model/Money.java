package model;

/** Small helper for rounding monetary values to cents. */
public final class Money {
    private Money() {
    }

    public static double round(double amount) {
        return Math.round(amount * 100.0) / 100.0;
    }

    public static String format(double amount) {
        return String.format("BWP %,.2f", amount);
    }
}


