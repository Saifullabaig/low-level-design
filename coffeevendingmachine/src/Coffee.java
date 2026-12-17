import java.util.Map;

/**
 * A menu item: a drink name, its price and its recipe.
 *
 * <p>The recipe maps each {@link Ingredient} to the units consumed per cup. The map holds the
 * machine's shared {@code Ingredient} instances, so dispensing a coffee decrements the
 * machine's stock directly.
 */
public class Coffee {
    private final String name;
    private final double price;
    private final Map<Ingredient, Integer> recipe;

    public Coffee(String name, double price, Map<Ingredient, Integer> recipe){
        this.name = name;
        this.price = price;
        this.recipe = recipe;
    }

    public String getName(){
        return name;
    }
    public double getPrice(){
        return price;
    }
    public Map<Ingredient, Integer> getRecipe(){
        return recipe;
    }
}
