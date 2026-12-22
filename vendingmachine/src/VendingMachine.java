/**
 * The vending machine context in the State pattern: holds the inventory, the selected
 * product, the running payment total and the current {@link VendingMachineState}, and
 * delegates every public action to that state.
 *
 * <p>Patterns: State (one pre-built instance of each state, swapped via the package-private
 * {@link #setState}) and lazily initialised Singleton ({@code synchronized}
 * {@link #getInstance()}). The package-private accessors exist for the state classes only.
 *
 * <p>Thread-safety: none beyond the singleton accessor. The current state, selection and
 * payment total are unsynchronized, so the machine must be driven from one thread at a time.
 */
public class VendingMachine {
    private static VendingMachine instance;
    /** Package-private so the demo and states can stock and decrement it directly. */
    Inventory inventory;
    private final VendingMachineState idleState;
    private final VendingMachineState readyState;
    private final VendingMachineState dispenseState;
    private final VendingMachineState returnChangeState;
    private VendingMachineState currentState;
    private Product selectedProduct;
    private double totalPayment;

    private VendingMachine(){
        inventory = new Inventory();
        idleState =  new IdleState(this);
        readyState = new ReadyState(this);
        dispenseState = new DispenseState(this);
        returnChangeState = new ReturnChangeState(this);
        currentState = idleState;
        selectedProduct = null;
        totalPayment = 0.0;
    }
    public static synchronized VendingMachine getInstance(){
        if(instance == null){
            instance = new VendingMachine();
        }
        return instance;
    }
    public void selectProduct(Product product){
        currentState.selectProduct(product);
    }
    public void insertCoin(Coin coin){
        currentState.insertCoin(coin);
    }
    public void insertNote(Note note){
        currentState.insertNote(note);
    }
    public void dispenseProduct(){
        currentState.dispenseProduct();
    }
    public void returnChange(){
        currentState.returnChange();
    }

    void setState(VendingMachineState state){
        currentState = state;
    }
    VendingMachineState getCurrentState(){
        return currentState;
    }
    VendingMachineState getIdleState(){
        return idleState;
    }
    VendingMachineState getReadyState(){
        return readyState;
    }
    VendingMachineState getDispenseState(){
        return dispenseState;
    }
    VendingMachineState getReturnChangeState(){
        return returnChangeState;
    }
    Product getSelectedProduct(){
        return selectedProduct;
    }
    void setSelectedProduct(Product product){
        selectedProduct = product;
    }
    void resetSelectedProduct(){
        selectedProduct = null;
    }
    double getTotalPayment(){
        return totalPayment;
    }
    void addCoin(Coin coin){
        addPayment(coin.getValue());
    }
    void addNote(Note note){
        addPayment(note.getValue());
    }
    /** Rounds to whole cents, so that ten dimes add up to exactly one dollar. */
    private void addPayment(double amount){
        totalPayment = Math.round((totalPayment + amount) * 100) / 100.0;
    }
    void resetPayment(){
        totalPayment = 0.0;
    }
}
