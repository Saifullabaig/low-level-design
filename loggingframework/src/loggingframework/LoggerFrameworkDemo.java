package loggingframework;

import loggingframework.logappender.FileAppender;

/**
 * Demo scenario for the logging framework: logs with the default console/INFO config, then
 * switches to a DEBUG-level {@link FileAppender} writing {@code app.log}.
 */
public class LoggerFrameworkDemo {
    public static void run(){
        Logger logger  = Logger.getInstance();
        // Logging with default configuration
        logger.info("This is an information message");
        logger.warning("This is a warning message");
        logger.error("This is an error message");

        // Changing log level and appender
        LoggerConfig config = new LoggerConfig(LogLevel.DEBUG, new FileAppender("app.log"));
        logger.setConfig(config);

        logger.debug("This is a debug message");
        logger.info("This is an information message");
    }
}
