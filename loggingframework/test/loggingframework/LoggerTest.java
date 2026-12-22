package loggingframework;

import loggingframework.logappender.ConsoleAppender;
import loggingframework.logappender.FileAppender;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class LoggerTest {
    private final Logger logger = Logger.getInstance();

    @AfterEach
    void restoreDefaultConfig() {
        logger.setConfig(new LoggerConfig(LogLevel.INFO, new ConsoleAppender()));
    }

    @Test
    void messagesBelowTheConfiguredLevelAreDropped() {
        List<LogLevel> received = new ArrayList<>();
        logger.setConfig(new LoggerConfig(LogLevel.WARNING, message -> received.add(message.getLevel())));

        logger.debug("no");
        logger.info("no");
        logger.warning("yes");
        logger.error("yes");
        logger.fatal("yes");

        assertEquals(List.of(LogLevel.WARNING, LogLevel.ERROR, LogLevel.FATAL), received);
    }

    @Test
    void swappingTheConfigChangesTheDestination() {
        List<String> first = new ArrayList<>();
        List<String> second = new ArrayList<>();

        logger.setConfig(new LoggerConfig(LogLevel.INFO, message -> first.add(message.getMessage())));
        logger.info("one");
        logger.setConfig(new LoggerConfig(LogLevel.INFO, message -> second.add(message.getMessage())));
        logger.info("two");

        assertEquals(List.of("one"), first);
        assertEquals(List.of("two"), second);
    }

    @Test
    void fileAppenderAddsOneLinePerMessage(@TempDir Path directory) throws IOException {
        Path file = directory.resolve("test.log");
        logger.setConfig(new LoggerConfig(LogLevel.DEBUG, new FileAppender(file.toString())));

        logger.debug("first");
        logger.error("second");

        List<String> lines = Files.readAllLines(file);
        assertEquals(2, lines.size());
        assertTrue(lines.get(0).startsWith("[DEBUG] ") && lines.get(0).endsWith(" - first"), lines.get(0));
        assertTrue(lines.get(1).startsWith("[ERROR] ") && lines.get(1).endsWith(" - second"), lines.get(1));
    }
}
