/**
 * Concrete State: product dispensed, change outstanding. {@code returnChange} pays out any
 * excess, clears the selection and returns the machine to {@link IdleState}.
 */
public class ReturnChangeState implements VendingMachineState{
    private final VendingMachine vendingMachine;

    public ReturnChangeState(VendingMachine vendingMachine){
        this.vendingMachine = vendingMachine;
    }
    @Override
    public void selectProduct(Product product) {
        System.out.println("Please collect the change first.");
    }

    @Override
    public void insertCoin(Coin coin) {
        System.out.println("Please collect the change first.");
    }

    @Override
    public void insertNote(Note note) {
        System.out.println("Please collect the change first.");
    }

    @Override
    public void dispenseProduct() {
        System.out.println("Product already dispensed. Please collect the change.");
    }

    /**
     * Returns any excess payment, clears the payment and the selection and goes back to
     * {@link IdleState}.
     */
    @Override
    public void returnChange() {
        double change  = vendingMachine.getTotalPayment() - vendingMachine.getSelectedProduct().getPrice();
        if (change > 0) {
            System.out.printf("Change returned: $%.2f%n", change);
        } else {
            System.out.println("No change to return.");
        }
        vendingMachine.resetPayment();
        vendingMachine.resetSelectedProduct();
        vendingMachine.setState(vendingMachine.getIdleState());
    }
}
