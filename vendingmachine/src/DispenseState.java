/**
 * Concrete State: payment covers the price. {@code dispenseProduct} decrements stock and
 * moves to {@link ReturnChangeState}; all other actions are rejected.
 */
public class DispenseState implements VendingMachineState{
    private final VendingMachine vendingMachine;

    public  DispenseState(VendingMachine vendingMachine){
        this.vendingMachine = vendingMachine;
    }

    @Override
    public void selectProduct(Product product) {
        System.out.println("Product already selected. Please collect the dispensed product.");
    }

    @Override
    public void insertCoin(Coin coin) {
        System.out.println("Payment already made. Please collect the dispensed product.");
    }

    @Override
    public void insertNote(Note note) {
        System.out.println("Payment already made. Please collect the dispensed product.");
    }

    @Override
    public void dispenseProduct() {
        // Transient ReadyState is immediately replaced below; the net transition is
        // Dispense -> ReturnChange.
        vendingMachine.setState(vendingMachine.getReadyState());
        Product product  = vendingMachine.getSelectedProduct();
        vendingMachine.inventory.updateQuantity(product, vendingMachine.inventory.getQuantity(product)-1);
        System.out.println("Product dispensed: "+ product.getName());
        vendingMachine.setState(vendingMachine.getReturnChangeState());
    }

    @Override
    public void returnChange() {
        System.out.println("Please collect the dispensed product first.");
    }
}
