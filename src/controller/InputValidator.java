package controller;

import model.ValidationException;

/**
 * Checks the text the user typed into the screens.
 * Keeping these checks here means the screens (views) contain no validation logic.
 */
public class InputValidator {

    /** Makes sure a field is not empty. */
    public static String requireText(String value, String field) throws ValidationException {
        if (value == null || value.isBlank()) {
            throw new ValidationException(field + " is required.");
        }
        return value.trim();
    }

    /** Turns text like "1500" or "1,500.50" into a number and checks it is a valid amount. */
    public static double parseAmount(String text, String field) throws ValidationException {
        String cleaned = requireText(text, field).replace(",", "");
        double value;
        try {
            value = Double.parseDouble(cleaned);
        } catch (NumberFormatException e) {
            throw new ValidationException(field + " must be a number, for example 250.00");
        }
        if (value <= 0) {
            throw new ValidationException(field + " must be greater than zero.");
        }
        // Money only has cents, so at most two decimal places
        if (Math.abs(value * 100 - Math.round(value * 100)) > 0.000001) {
            throw new ValidationException(field + " cannot have more than two decimal places.");
        }
        return value;
    }

    /** Like parseAmount, but an empty box means 0 (used for the optional opening deposit). */
    public static double parseOptionalAmount(String text, String field) throws ValidationException {
        if (text == null || text.isBlank()) {
            return 0;
        }
        return parseAmount(text, field);
    }

    /** Turns text into a number that may be 0 but not negative (used for company turnover). */
    public static double parseNonNegative(String text, String field) throws ValidationException {
        if (text == null || text.isBlank()) {
            return 0;
        }
        try {
            double value = Double.parseDouble(text.replace(",", "").trim());
            if (value < 0) {
                throw new ValidationException(field + " cannot be negative.");
            }
            return value;
        } catch (NumberFormatException e) {
            throw new ValidationException(field + " must be a number.");
        }
    }
}

