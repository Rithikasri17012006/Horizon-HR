package com.horizonhr.logging;

import java.util.Locale;

/**
 * Helper utilities to keep logs free of passwords, tokens, unnecessary PII,
 * and CRLF log-injection characters.
 */
public final class LogSanitizer {

    private static final String REDACTED = "[REDACTED]";

    private LogSanitizer() {
    }

    /**
     * Masks an email address so logs keep domain context without full PII.
     * Example: "priya.nair@horizonhr.com" -> "p***@horizonhr.com".
     */
    public static String maskEmail(String email) {
        if (email == null || email.isBlank()) {
            return "[EMPTY]";
        }
        String sanitized = stripControlChars(email.trim()).toLowerCase(Locale.ROOT);
        int atIndex = sanitized.indexOf('@');
        if (atIndex <= 0 || atIndex == sanitized.length() - 1) {
            return REDACTED;
        }
        String domain = sanitized.substring(atIndex);
        return sanitized.charAt(0) + "***" + domain;
    }

    /**
     * Always replaces secrets (passwords, API keys, JWT/session tokens) with a constant placeholder.
     */
    public static String redactSecret() {
        return REDACTED;
    }

    /**
     * Strips CR, LF, and tab characters to prevent forged log entries (log injection).
     */
    public static String stripControlChars(String input) {
        if (input == null) {
            return "";
        }
        return input.replace('\r', '_').replace('\n', '_').replace('\t', '_');
    }
}
