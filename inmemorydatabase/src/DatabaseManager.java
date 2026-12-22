import java.util.HashMap;
import java.util.NoSuchElementException;

/**
 * Root of the in-memory database's composition hierarchy
 * ({@code DatabaseManager -> Database -> Table -> Row}): creates, looks up and drops
 * {@link Database}s by name.
 *
 * <p>Not thread-safe: databases are stored in a plain {@link HashMap}.
 */
public class DatabaseManager {
    private HashMap<String, Database> databaseHashMap;

    /**
     * Creates a database, or returns the existing one if the name is already taken (a
     * message is printed in that case; it is not treated as an error).
     *
     * @param databaseName the database name
     * @return the new or existing database with that name
     */
    public Database createDatabase(String databaseName) {
        if (databaseHashMap.containsKey(databaseName)) {
            System.out.println("A database already exists with this name");
        } else {
            databaseHashMap.put(databaseName, new Database(databaseName));
        }
        return databaseHashMap.get(databaseName);
    }

    /**
     * Looks up a database.
     *
     * @param databaseName the database name
     * @return the database with that name
     * @throws NoSuchElementException if there is no such database
     */
    public Database getDatabase(String databaseName) {
        Database database = databaseHashMap.get(databaseName);
        if (database == null) {
            throw new NoSuchElementException("No database named " + databaseName);
        }
        return database;
    }

    /** Removes a database and everything in it. Unknown names are ignored. */
    public void deleteDatabase(String databaseName) {
        databaseHashMap.remove(databaseName);
    }

    public DatabaseManager() {
        this.databaseHashMap = new HashMap<>();
    }

    public HashMap<String, Database> getDatabaseHashMap() {
        return databaseHashMap;
    }

    public void setDatabaseHashMap(HashMap<String, Database> databaseHashMap) {
        this.databaseHashMap = databaseHashMap;
    }

}