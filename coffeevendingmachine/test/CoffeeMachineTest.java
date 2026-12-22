import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;

class CoffeeMachineTest {
    private final CoffeeMachine machine = CoffeeMachine.getInstance();
    private Coffee latte;

    /** The machine is a singleton, so refill it to 10 units of everything before each test. */
    @BeforeEach
    void refill() {
        latte = machine.selectCoffee("Latte");
        for (Ingredient ingredient : latte.getRecipe().keySet()) {
            ingredient.updateQuantity(10 - ingredient.getQuantity());
        }
    }

    private int stockOf(String name) {
        for (Ingredient ingredient : latte.getRecipe().keySet()) {
            if (ingredient.getName().equals(name)) {
                return ingredient.getQuantity();
            }
        }
        throw new AssertionError("No ingredient " + name);
    }

    @Test
    void menuLookupIgnoresCaseAndReturnsNullForUnknownDrinks() {
        assertSame(latte, machine.selectCoffee("lAtTe"));
        assertNull(machine.selectCoffee("Tea"));
    }

    @Test
    void dispensingUsesTheRecipe() {
        machine.dispenseCoffee(latte, new Payment(4.0));
        assertEquals(Map.of("Coffee", 9, "Water", 9, "Milk", 8),
                Map.of("Coffee", stockOf("Coffee"), "Water", stockOf("Water"), "Milk", stockOf("Milk")));
    }

    @Test
    void insufficientPaymentUsesNoStock() {
        machine.dispenseCoffee(latte, new Payment(3.99));
        assertEquals(10, stockOf("Milk"));
        assertEquals(10, stockOf("Coffee"));
    }

    @Test
    void runningOutOfOneIngredientLeavesTheOthersAlone() {
        for (int i = 0; i < 7; i++) {
            machine.dispenseCoffee(latte, new Payment(4.0));
        }
        // Milk for five lattes, so the last two attempts must not touch coffee or water.
        assertEquals(0, stockOf("Milk"));
        assertEquals(5, stockOf("Coffee"));
        assertEquals(5, stockOf("Water"));
    }
}
