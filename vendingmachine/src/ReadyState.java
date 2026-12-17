/**
 * Concrete State: a product is selected and payment is being collected. Each coin or note is
 * added to the running total; once it covers the price the machine moves to
 * {@link DispenseState}. {@code returnChange} here acts as a cancel and goes back to
 * {@link IdleState}.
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
     * Cancels the purchase and returns to {@link IdleState}.
     *
     * <p>NOTE: in this state the total is always below the price, so the "change" is negative
     * and nothing is refunded: the inserted money stays in {@code totalPayment} and is
     * credited to the next purchase. The selected product is also not cleared.
     */
    @Override
    public void returnChange() {
        double change = vendingMachine.getTotalPayment() - vendingMachine.getSelectedProduct().getPrice();
        if(change > 0){
            System.out.println("Change returned: $"+change );
            vendingMachine.resetPayment();
        }else{
            System.out.println("No change to return.");
        }
        vendingMachine.setState(vendingMachine.getIdleState());
    }
    private  void checkPaymentStatus(){
        if(vendingMachine.getTotalPayment() >= vendingMachine.getSelectedProduct().getPrice()){
            vendingMachine.setState(vendingMachine.getDispenseState());
        }
    }
}
