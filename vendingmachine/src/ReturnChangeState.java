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
     * Returns any excess payment, clears the selection and goes back to {@link IdleState}.
     *
     * <p>NOTE: {@code totalPayment} is only reset when there is positive change. After exact
     * payment the full amount stays in {@code totalPayment} and is counted towards the next
     * purchase.
     */
    @Override
    public void returnChange() {
        double change  = vendingMachine.getTotalPayment() - vendingMachine.getSelectedProduct().getPrice();
        if (change > 0) {
            System.out.println("Change returned: $" + change);
            vendingMachine.resetPayment();
        } else {
            System.out.println("No change to return.");
        }
        vendingMachine.resetSelectedProduct();
        vendingMachine.setState(vendingMachine.getIdleState());
    }
}
