package loggingframework;

/**
 * Severity levels in ascending order. {@link Logger} relies on declaration order
 * ({@link #ordinal()}): a message is logged when its level is at or above the configured
 * level, so do not reorder these constants.
 */
public enum LogLevel {
    DEBUG, INFO, WARNING, ERROR, FATAL
}
