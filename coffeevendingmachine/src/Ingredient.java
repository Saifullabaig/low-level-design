/**
 * A stocked ingredient and its remaining quantity, shared between the machine's inventory and
 * every recipe that uses it.
 *
 * <p>{@link #updateQuantity(int)} is {@code synchronized}; reads are not, but all reads and
 * writes in this design happen inside {@link CoffeeMachine}'s synchronized methods.
 */
public class Ingredient {
    private final String name;
    private int quantity;

    public Ingredient(String name, int quantity){
        this.name = name;
        this.quantity = quantity;
    }
    public String getName(){
        return name;
    }
    public int getQuantity(){
        return quantity;
    }
    /**
     * Adjusts the stock level.
     *
     * @param amount units to add; pass a negative value to consume stock
     */
    public synchronized void updateQuantity(int amount){
        quantity += amount;
    }
}
