import java.util.Date;
import java.util.HashMap;
import java.util.NoSuchElementException;

/**
 * A named database: the second level of the {@code DatabaseManager -> Database -> Table -> Row}
 * hierarchy, owning a set of {@link Table}s keyed by name.
 *
 * <p>Not thread-safe: tables are stored in a plain {@link HashMap}.
 */
public class Database {
    private String name;
    private HashMap<String, Table> tablesMap;
    private Date createdAt;

    public Database(String name){
        this.name = name;
        this.tablesMap = new HashMap<>();
        this.createdAt = new Date();
    }
    /**
     * Creates a table, or returns the existing one if the name is already taken (a message is
     * printed in that case; it is not treated as an error).
     *
     * @param tableName the table name
     * @return the new or existing table with that name
     */
    public Table createTable(String tableName){
        if(tablesMap.containsKey(tableName)){
            System.out.println("A table already exists with the given name");
        }else{
            Table table = new Table(tableName);
            tablesMap.put(tableName, table);
            System.out.println("Table successfully created");
        }
        return tablesMap.get(tableName);
    }
    /**
     * Looks up a table.
     *
     * @param tableName the table name
     * @return the table with that name
     * @throws NoSuchElementException if there is no such table
     */
    public Table getTable(String tableName){
        Table table = tablesMap.get(tableName);
        if(table == null){
            throw new NoSuchElementException("No table named " + tableName + " in database " + name);
        }
        return table;
    }
    /**
     * Removes a table and all its rows. A missing table is reported on standard output.
     *
     * @param tableName the table to drop
     */
    public void dropTable(String tableName) {
        if (tablesMap.remove(tableName) != null) {
            System.out.println("Table successfully dropped");
        } else {
            System.out.println("No table named " + tableName + ": Drop Failed");
        }
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public HashMap<String, Table> getTableHashMap() {
        return tablesMap;
    }

    public void setTableHashMap(HashMap<String, Table> tableHashMap) {
        this.tablesMap = tableHashMap;
    }

    public Date getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Date createdAt) {
        this.createdAt = createdAt;
    }
}
