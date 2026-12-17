/**
 * An item for sale. Immutable; used as an {@link Inventory} key with identity
 * {@code equals}, so callers must reuse the same instance.
 */
public class Product {
    private final String name;
    private final double price;

    public Product(String name, double price){
        this.name = name;
        this.price = price;
    }

    public String getName(){
        return name;
    }

    public double getPrice(){
        return price;
    }
}
