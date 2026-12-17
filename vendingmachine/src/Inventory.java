import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Stock levels per {@link Product}, backed by a {@link ConcurrentHashMap}.
 *
 * <p>Individual reads and writes are thread-safe, but read-modify-write sequences (such as
 * the decrement in {@link DispenseState}) are not atomic.
 */
public class Inventory {
    private final Map<Product, Integer> products;

    public Inventory(){
        products = new ConcurrentHashMap<>();
    }
    public void addProduct(Product product, int quantity){
        products.put(product, quantity);
    }
    public void removeProduct(Product product){
        products.remove(product);
    }
    /**
     * Sets (not adjusts) the stock level of a product.
     *
     * @param product the product
     * @param quantity the new absolute quantity
     */
    public void updateQuantity(Product product, int quantity){
        products.put(product, quantity);
    }
    public int getQuantity(Product product){
        return products.getOrDefault(product, 0);
    }
    public boolean isAvailable(Product product){
        return products.containsKey(product) && products.get(product) > 0;
    }
}
