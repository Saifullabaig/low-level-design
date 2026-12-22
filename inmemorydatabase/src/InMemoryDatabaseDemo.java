import java.util.HashMap;
import java.util.Map;
import java.util.NoSuchElementException;

/**
 * Demo scenario for the in-memory database: creates a database and a table, then inserts,
 * reads, updates and deletes rows, including a duplicate key and a missing row.
 */
public class InMemoryDatabaseDemo {
    public static void run() {
        DatabaseManager databaseManager = new DatabaseManager();
        Database shop = databaseManager.createDatabase("shop");
        Table customers = shop.createTable("customers");

        // Insert rows; the second "C1" is rejected
        customers.insertEntry("C1", new HashMap<>(Map.of("name", "John Doe", "city", "Pune")));
        customers.insertEntry("C2", new HashMap<>(Map.of("name", "Jane Smith", "city", "Delhi")));
        customers.insertEntry("C1", new HashMap<>(Map.of("name", "Someone Else")));
        System.out.println("C1 name: " + customers.readEntry("C1").get("name"));

        // Update one column; the others are kept
        customers.updateEntry("C1", new HashMap<>(Map.of("city", "Mumbai")));
        System.out.println("C1 after update: " + customers.readEntry("C1").get("name")
                + ", " + customers.readEntry("C1").get("city"));

        // Delete a row, then try to delete and read it again
        customers.deleteEntry("C2");
        customers.deleteEntry("C2");
        try {
            customers.readEntry("C2");
        } catch (NoSuchElementException e) {
            System.out.println("Read failed: " + e.getMessage());
        }

        shop.dropTable("customers");
        System.out.println("Tables left: " + shop.getTableHashMap().size());
    }
}
