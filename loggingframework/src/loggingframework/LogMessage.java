package loggingframework;

/**
 * An immutable log record: level, text and the creation time in epoch milliseconds.
 * {@link #toString()} is the format every appender writes.
 */
public class LogMessage {
    private final LogLevel level;
    private final String message;
    private final long timestamp;

    public LogMessage(LogLevel level, String message){
        this.level = level;
        this.message = message;
        this.timestamp = System.currentTimeMillis();
    }

    public LogLevel getLevel(){
        return level;
    }
    public String getMessage(){
        return message;
    }
    public long getTimestamp(){
        return timestamp;
    }
    /** Formats the record as {@code [LEVEL] <epochMillis> - <message>}. */
    @Override
    public String toString(){
        return "[" + level + "] " + timestamp + " - " + message;
    }
}
