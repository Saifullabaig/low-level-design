import java.util.Date;
import java.util.HashMap;
import java.util.NoSuchElementException;

/**
 * A named table storing {@link Row}s keyed by primary key, with insert, read, update and
 * delete operations. The third level of the
 * {@code DatabaseManager -> Database -> Table -> Row} hierarchy.
 *
 * <p>Not thread-safe: rows are stored in a plain {@link HashMap}.
 */
public class Table {
    private String tableName;
    private HashMap<String, Row> rows;
    private Date createdAt;

    public Table(String tableName){
        this.tableName = tableName;
        this.rows = new HashMap<>();
        this.createdAt = new Date();
    }

    /**
     * Inserts a new row. A duplicate primary key is reported on standard output and the
     * existing row is left untouched.
     *
     * @param rowId the primary key
     * @param columnsMap the row's column values; stored by reference, not copied
     */
    public void insertEntry(String rowId, HashMap<String, Object> columnsMap){
        if(rows.containsKey(rowId)){
            System.out.println("Duplicate primary key: Insertion Failed");
        }else{
            Row row = new Row(rowId, columnsMap, new Date(), new Date());
            rows.put(rowId, row);
            System.out.println("Successfully added a row");
        }
    }
    /**
     * Merges {@code valuesMap} into an existing row (columns not mentioned are kept) and bumps
     * its updated timestamp.
     *
     * @param rowId the primary key of the row to update
     * @param valuesMap columns to add or overwrite
     * @throws NoSuchElementException if no row has that key
     */
    public void updateEntry(String rowId, HashMap<String, Object> valuesMap){
        Row row = findRow(rowId);
        valuesMap.forEach((k,v) -> row.getColumnValueMap().put(k, v));
        System.out.println("Row successfully updated");
        row.setUpdatedAt(new Date());
    }
    /**
     * Deletes a row. A missing key is reported on standard output and changes nothing.
     *
     * @param rowId the primary key of the row to delete
     */
    public void deleteEntry(String rowId){
        if(rows.remove(rowId) != null){
            System.out.println("Row successfully deleted");
        }else{
            System.out.println("No row with primary key " + rowId + ": Deletion Failed");
        }
    }
    /**
     * Returns the live column map of a row.
     *
     * @param rowId the primary key
     * @return the row's column values (mutations affect the stored row)
     * @throws NoSuchElementException if no row has that key
     */
    public HashMap<String, Object> readEntry(String rowId){
        return findRow(rowId).getColumnValueMap();
    }
    private Row findRow(String rowId){
        Row row = rows.get(rowId);
        if(row == null){
            throw new NoSuchElementException("No row with primary key " + rowId + " in table " + tableName);
        }
        return row;
    }
    public HashMap<String, Row> getRows(){
        return rows;
    }
    public void setRows(HashMap<String, Row> rows) {
        this.rows = rows;
    }

    public String getTableName() {
        return tableName;
    }

    public void setTableName(String tableName) {
        this.tableName = tableName;
    }

    public Date getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Date createdAt) {
        this.createdAt = createdAt;
    }
}
