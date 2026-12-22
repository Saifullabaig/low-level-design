/**
 * Concrete State: a product is selected and payment is being collected. Each coin or note is
 * added to the running total; once it covers the price the machine moves to
 * {@link DispenseState}. {@code returnChange} here cancels the purchase, refunds the
 * money and goes back to {@link IdleState}.
 */
public class ReadyState implements VendingMachineState{

    private final VendingMachine vendingMachine;

    public ReadyState(VendingMachine vendingMachine){
        this.vendingMachine = vendingMachine;
    }

    @Override
    public void selectProduct(Product product) {
        System.out.println("Product already selected. Please make payment.");
    }

    @Override
    public void insertCoin(Coin coin) {
        vendingMachine.addCoin(coin);
        System.out.println("Coin inserted: "+ coin);
        checkPaymentStatus();
    }

    @Override
    public void insertNote(Note note) {
        vendingMachine.addNote(note);
        System.out.println("Note inserted: " + note);
        checkPaymentStatus();
    }

    @Override
    public void dispenseProduct() {
        System.out.println("Please make payment first.");
    }

    /**
     * Cancels the purchase: refunds whatever has been inserted, clears the selection and
     * returns to {@link IdleState}.
     */
    @Override
    public void returnChange() {
        System.out.printf("Purchase cancelled. Refunded: $%.2f%n", vendingMachine.getTotalPayment());
        vendingMachine.resetPayment();
        vendingMachine.resetSelectedProduct();
        vendingMachine.setState(vendingMachine.getIdleState());
    }
    private  void checkPaymentStatus(){
        if(vendingMachine.getTotalPayment() >= vendingMachine.getSelectedProduct().getPrice()){
            vendingMachine.setState(vendingMachine.getDispenseState());
        }
    }
}
