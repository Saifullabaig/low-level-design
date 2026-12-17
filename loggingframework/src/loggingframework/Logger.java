package loggingframework;

import loggingframework.logappender.ConsoleAppender;

/**
 * The logging facade clients call: filters messages by {@link LogLevel} and forwards the
 * ones that pass to the configured {@link loggingframework.logappender.LogAppender}.
 *
 * <p>Patterns: eagerly initialised Singleton (created at class load, which the JVM makes
 * thread-safe), and the context of the {@code LogAppender} Strategy: the destination is
 * whatever appender the current {@link LoggerConfig} holds. Defaults to {@code INFO} on the
 * console.
 *
 * <p>Thread-safety: {@code config} is a plain field swapped by {@link #setConfig}, with no
 * {@code volatile} or locking, so other threads may keep seeing the old config for a while.
 * Appenders are not synchronized either.
 */
public class Logger {
    private static final Logger instance = new Logger();
    private LoggerConfig config;

    private Logger(){
        config = new LoggerConfig(LogLevel.INFO, new ConsoleAppender());
    }

    public static Logger getInstance(){
        return instance;
    }
    /**
     * Replaces the active configuration, changing both the minimum level and the
     * destination at once.
     *
     * @param config the new level and appender
     */
    public void setConfig(LoggerConfig config){
        this.config = config;
    }
    /**
     * Logs {@code message} if {@code level} is at or above the configured minimum level.
     *
     * @param level the message severity
     * @param message the text to log
     */
    public void log(LogLevel level, String message){
        if(level.ordinal() >= config.getLogLevel().ordinal()){
            LogMessage logMessage = new LogMessage(level, message);
            config.getLogAppender().append(logMessage);
        }
    }
    public void debug(String message){
        log(LogLevel.DEBUG, message);
    }
    public void info(String message) {
        log(LogLevel.INFO, message);
    }

    public void warning(String message) {
        log(LogLevel.WARNING, message);
    }

    public void error(String message) {
        log(LogLevel.ERROR, message);
    }

    public void fatal(String message) {
        log(LogLevel.FATAL, message);
    }
}
