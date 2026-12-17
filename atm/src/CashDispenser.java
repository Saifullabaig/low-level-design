/**
 * Tracks the physical cash held in the ATM and dispenses it.
 *
 * <p>{@link #dispenseCash(int)} is {@code synchronized} so the check-then-subtract on
 * {@code cashAvailable} is atomic: two concurrent withdrawals cannot both pass the check and
 * overdraw the machine.
 */
public class CashDispenser {
    private int cashAvailable;

    public CashDispenser(int initialCash){
        this.cashAvailable = initialCash;
    }
    /**
     * Removes {@code amount} from the machine's cash and reports it as dispensed.
     *
     * @param amount the amount to dispense, in whole currency units
     * @throws IllegalArgumentException if the machine holds less than {@code amount}
     */
    public synchronized void dispenseCash(int amount){
        if(amount > cashAvailable){
            throw new IllegalArgumentException("Insufficient cash available int the ATM.");
        }
        cashAvailable -= amount;
        System.out.println("Cash dispensed: "+ amount);
    }
}
