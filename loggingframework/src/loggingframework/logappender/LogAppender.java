package loggingframework.logappender;
import loggingframework.LogMessage;
/**
 * Strategy interface for a log destination.
 *
 * <p>{@link loggingframework.Logger} formats nothing itself and simply hands each accepted
 * {@link LogMessage} to the current appender, so new destinations are added by implementing
 * this interface ({@link ConsoleAppender}, {@link FileAppender}, {@link DatabaseAppender}).
 */
public interface LogAppender {
    /**
     * Writes one log record to this destination.
     *
     * @param logMessage the record to write
     */
    void append(LogMessage logMessage);
}
