import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.util.HashMap;
import java.util.Map;
import java.util.NoSuchElementException;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class InMemoryDatabaseTest {
    private DatabaseManager manager;
    private Database database;
    private Table users;

    @BeforeEach
    void setUp() {
        manager = new DatabaseManager();
        database = manager.createDatabase("app");
        users = database.createTable("users");
        users.insertEntry("1", new HashMap<>(Map.of("name", "Alice", "city", "Pune")));
    }

    private static String outputOf(Runnable action) {
        PrintStream original = System.out;
        ByteArrayOutputStream captured = new ByteArrayOutputStream();
        System.setOut(new PrintStream(captured, true));
        try {
            action.run();
        } finally {
            System.setOut(original);
        }
        return captured.toString();
    }

    @Test
    void creatingAnExistingDatabaseOrTableReturnsIt() {
        assertSame(database, manager.createDatabase("app"));
        assertSame(users, database.createTable("users"));
    }

    @Test
    void insertedRowCanBeRead() {
        assertEquals(Map.of("name", "Alice", "city", "Pune"), users.readEntry("1"));
    }

    @Test
    void duplicateKeyKeepsTheOriginalRow() {
        users.insertEntry("1", new HashMap<>(Map.of("name", "Mallory")));
        assertEquals("Alice", users.readEntry("1").get("name"));
    }

    @Test
    void updateMergesColumns() {
        users.updateEntry("1", new HashMap<>(Map.of("city", "Delhi")));
        assertEquals(Map.of("name", "Alice", "city", "Delhi"), users.readEntry("1"));
    }

    @Test
    void readingOrUpdatingAMissingRowNamesTheKey() {
        NoSuchElementException read = assertThrows(NoSuchElementException.class, () -> users.readEntry("99"));
        assertTrue(read.getMessage().contains("99"), read.getMessage());
        assertThrows(NoSuchElementException.class,
                () -> users.updateEntry("99", new HashMap<>(Map.of("name", "Bob"))));
        assertFalse(users.getRows().containsKey("99"));
    }

    @Test
    void deleteOnlyReportsSuccessWhenARowWasRemoved() {
        assertFalse(outputOf(() -> users.deleteEntry("99")).contains("successfully"));
        assertTrue(outputOf(() -> users.deleteEntry("1")).contains("successfully"));
        assertTrue(users.getRows().isEmpty());
    }

    @Test
    void dropOnlyReportsSuccessWhenATableWasRemoved() {
        assertFalse(outputOf(() -> database.dropTable("orders")).contains("successfully"));
        assertTrue(outputOf(() -> database.dropTable("users")).contains("successfully"));
        assertTrue(database.getTableHashMap().isEmpty());
    }

    @Test
    void lookingUpAMissingTableOrDatabaseNamesIt() {
        assertSame(users, manager.getDatabase("app").getTable("users"));
        NoSuchElementException table = assertThrows(NoSuchElementException.class, () -> database.getTable("orders"));
        assertTrue(table.getMessage().contains("orders"), table.getMessage());
        assertThrows(NoSuchElementException.class, () -> manager.getDatabase("nope"));
    }
}
