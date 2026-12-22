import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;

class VendingMachineTest {
    private final VendingMachine machine = VendingMachine.getInstance();
    private Product water;

    /** The machine is a singleton, so put it back to an idle, empty state first. */
    @BeforeEach
    void reset() {
        machine.resetPayment();
        machine.resetSelectedProduct();
        machine.setState(machine.getIdleState());
        water = new Product("Water", 1.0);
        machine.inventory.addProduct(water, 2);
    }

    private void assertIdleAndEmpty() {
        assertSame(machine.getIdleState(), machine.getCurrentState());
        assertEquals(0.0, machine.getTotalPayment());
        assertNull(machine.getSelectedProduct());
    }

    @Test
    void purchaseWithChangeReturnsToIdle() {
        machine.selectProduct(water);
        machine.insertNote(Note.FIVE);
        machine.dispenseProduct();
        assertEquals(1, machine.inventory.getQuantity(water));
        machine.returnChange();
        assertIdleAndEmpty();
    }

    @Test
    void exactPaymentDoesNotCarryOver() {
        machine.selectProduct(water);
        machine.insertNote(Note.ONE);
        machine.dispenseProduct();
        machine.returnChange();
        assertIdleAndEmpty();

        // A quarter must not be enough for the next bottle.
        machine.selectProduct(water);
        machine.insertCoin(Coin.QUARTER);
        machine.dispenseProduct();
        assertEquals(1, machine.inventory.getQuantity(water));
    }

    @Test
    void cancellingRefundsTheMoneyAndClearsTheSelection() {
        machine.selectProduct(water);
        machine.insertCoin(Coin.QUARTER);
        machine.returnChange();
        assertIdleAndEmpty();
        assertEquals(2, machine.inventory.getQuantity(water));
    }

    @Test
    void tenDimesMakeADollar() {
        machine.selectProduct(water);
        for (int i = 0; i < 10; i++) {
            machine.insertCoin(Coin.DIME);
        }
        assertSame(machine.getDispenseState(), machine.getCurrentState());
    }

    @Test
    void nothingIsDispensedBeforeFullPayment() {
        machine.dispenseProduct();
        machine.selectProduct(water);
        machine.insertCoin(Coin.QUARTER);
        machine.dispenseProduct();
        assertEquals(2, machine.inventory.getQuantity(water));
        assertSame(machine.getReadyState(), machine.getCurrentState());
    }

    @Test
    void soldOutProductCannotBeSelected() {
        machine.inventory.updateQuantity(water, 0);
        machine.selectProduct(water);
        assertIdleAndEmpty();
    }

    @Test
    void moneyIsRefusedWithoutASelection() {
        machine.insertNote(Note.FIVE);
        assertIdleAndEmpty();
    }
}
