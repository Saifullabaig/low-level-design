package loggingframework.logappender;

import loggingframework.LogMessage;

/**
 * Concrete Strategy intended to persist log records to a database.
 *
 * <p>NOTE: simulated. It prints the record to standard output with a
 * {@code DatabaseAppender::} prefix; no database connection exists.
 */
public class DatabaseAppender implements LogAppender{

    @Override
    public void append(LogMessage logMessage) {
        System.out.print("DatabaseAppender::");
        System.out.println(logMessage);
    }
}
