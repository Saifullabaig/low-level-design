/**
 * A bank account holding a balance, mutated only through {@link #debit} and {@link #credit}.
 *
 * <p>Receiver of the {@link Transaction} commands: each concrete transaction calls exactly one
 * of these methods.
 *
 * <p>Thread-safe: every access to {@code balance} is {@code synchronized}, so the balance check
 * and the subtraction in {@link #debit} are atomic.
 */
public class Account {
    private final String accountNumber;
    private double balance;

    public Account(String accountNumber, double balance){
        this.accountNumber = accountNumber;
        this.balance = balance;
    }
    public String getAccountNumber(){
        return accountNumber;
    }
    public synchronized double getBalance(){
        return balance;
    }
    /**
     * Subtracts {@code amount} from the balance.
     *
     * @param amount the amount to subtract
     * @throws IllegalArgumentException if {@code amount} is not positive or exceeds the balance
     */
    public synchronized void debit(double amount){
        requirePositive(amount);
        if(amount > balance){
            throw new IllegalArgumentException("Insufficient funds in the account.");
        }
        balance-=amount;
    }
    /**
     * Adds {@code amount} to the balance.
     *
     * @param amount the amount to add
     * @throws IllegalArgumentException if {@code amount} is not positive
     */
    public synchronized void credit(double amount){
        requirePositive(amount);
        balance+=amount;
    }
    private static void requirePositive(double amount){
        if(!(amount > 0)){
            throw new IllegalArgumentException("Amount must be positive.");
        }
    }
}
