import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * The coffee vending machine: owns the menu and the ingredient stock, validates payment and
 * dispenses drinks.
 *
 * <p>Pattern: eagerly initialised Singleton. The instance is created during class loading,
 * which the JVM guarantees is thread-safe, so {@link #getInstance()} needs no locking.
 *
 * <p>Collaborators: {@link Coffee} (menu items and recipes), {@link Ingredient} (stock),
 * {@link Payment} (amount tendered).
 *
 * <p>Thread-safety: {@link #selectCoffee} and {@link #dispenseCoffee} are
 * {@code synchronized}, so the check-stock-then-deduct sequence in a dispense is atomic and
 * two customers cannot both consume the last units of an ingredient.
 */
public class CoffeeMachine {
    private static final CoffeeMachine instance = new CoffeeMachine();
    private final List<Coffee> coffeeMenu;
    private final Map<String, Ingredient> ingredients;

    private CoffeeMachine(){
        coffeeMenu = new ArrayList<>();
        ingredients = new HashMap<>();

        initializeIngredients();
        initializeCoffeeMenu();
    }
    public static CoffeeMachine getInstance(){
        return instance;
    }
    /** Builds the fixed menu. Must run after {@link #initializeIngredients()}. */
    private void initializeCoffeeMenu(){
        Map<Ingredient, Integer> espressoRecipe = new HashMap<>();
        espressoRecipe.put(ingredients.get("Coffee"), 1);
        espressoRecipe.put(ingredients.get("Water"), 1);
        coffeeMenu.add(new Coffee("Espresso", 2.5, espressoRecipe));

        Map<Ingredient, Integer> cappuccinoRecipe = new HashMap<>();
        cappuccinoRecipe.put(ingredients.get("Coffee"), 1);
        cappuccinoRecipe.put(ingredients.get("Water"), 1);
        cappuccinoRecipe.put(ingredients.get("Milk"), 1);
        coffeeMenu.add(new Coffee("Cappuccino", 3.5, cappuccinoRecipe));

        Map<Ingredient, Integer> latteRecipe = new HashMap<>();
        latteRecipe.put(ingredients.get("Coffee"), 1);
        latteRecipe.put(ingredients.get("Water"), 1);
        latteRecipe.put(ingredients.get("Milk"), 2);
        coffeeMenu.add(new Coffee("Latte", 4.0, latteRecipe));
    }

    private void initializeIngredients(){
        ingredients.put("Coffee", new Ingredient("Coffee", 10));
        ingredients.put("Water", new Ingredient("Water", 10));
        ingredients.put("Milk", new Ingredient("Milk", 10));
    }
    public void displayMenu(){
        System.out.println("Coffee Menu:");
        for(Coffee coffee: coffeeMenu){
            System.out.println(coffee.getName() + " - $" + coffee.getPrice());
        }
    }
    /**
     * Looks up a drink on the menu by name (case-insensitive).
     *
     * @param coffeeName the drink name
     * @return the matching menu item, or {@code null} if it is not on the menu
     */
    public synchronized Coffee selectCoffee(String coffeeName){
        for(Coffee coffee: coffeeMenu){
            if(coffee.getName().equalsIgnoreCase(coffeeName)){
                return coffee;
            }
        }
        return null;
    }
    /**
     * Makes {@code coffee} if the payment covers its price and every ingredient is in stock,
     * deducting the recipe from inventory and reporting any change due.
     *
     * <p>Failures (insufficient payment or ingredients) are reported on standard output
     * rather than thrown; no stock is consumed in that case.
     *
     * <p>NOTE: passing {@code null} (for example the result of {@link #selectCoffee} for an
     * unknown drink) throws {@link NullPointerException}.
     *
     * @param coffee the drink to make
     * @param payment the amount tendered
     */
    public synchronized void dispenseCoffee(Coffee coffee, Payment payment){
        if(payment.getAmount() >= coffee.getPrice()){
            if(hasEnoughIngredients(coffee)){
                updateIngredients(coffee);
                System.out.println("Dispensing "+ coffee.getName() + "...");
                double change = payment.getAmount() - coffee.getPrice();
                if(change > 0){
                    System.out.println("Please collect your change: $"+change);
                }
            }else{
                    System.out.println("Insufficient ingredients to make "+coffee.getName());
                }
        } else{
            System.out.println("Insufficient payment for "+coffee.getName());
        }
    }

    private boolean hasEnoughIngredients(Coffee coffee){
        for(Map.Entry<Ingredient, Integer> entry: coffee.getRecipe().entrySet()){
            Ingredient ingredient = entry.getKey();
            int requiredQuantity = entry.getValue();
            if(ingredient.getQuantity() < requiredQuantity){
                return false;
            }
        }
        return true;
    }

    /**
     * Deducts the recipe from stock and prints a low-inventory alert for any ingredient that
     * drops below 3 units.
     */
    private void updateIngredients(Coffee coffee){
        for(Map.Entry<Ingredient, Integer> entry: coffee.getRecipe().entrySet()){
            Ingredient ingredient = entry.getKey();
            int requiredQuantity = entry.getValue();
            ingredient.updateQuantity(-requiredQuantity);
            if(ingredient.getQuantity()<3){
                System.out.println("Low inventory alert: "+ingredient.getName());
            }
        }
    }
}
