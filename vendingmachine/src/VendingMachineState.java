/**
 * State-pattern interface: every user action on the {@link VendingMachine}, which delegates
 * each call to its current state.
 *
 * <p>Each implementation ({@link IdleState}, {@link ReadyState}, {@link DispenseState},
 * {@link ReturnChangeState}) decides whether the action is valid in that state, performs it,
 * and moves the machine to the next state. Invalid actions print guidance instead of
 * throwing.
 */
public interface VendingMachineState {
    void selectProduct(Product product);
    void insertCoin(Coin coin);
    void insertNote(Note note);
    void dispenseProduct();
    void returnChange();
}
