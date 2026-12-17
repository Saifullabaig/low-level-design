/**
 * A bank account holding a balance, mutated only through {@link #debit} and {@link #credit}.
 *
 * <p>Receiver of the {@link Transaction} commands: each concrete transaction calls exactly one
 * of these methods.
 *
 * <p>Not thread-safe: {@code balance} is a plain field and {@code +=}/{@code -=} are not
 * atomic, so concurrent transactions on the same account can lose updates.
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
    public double getBalance(){
        return balance;
    }
    /**
     * Subtracts {@code amount} from the balance.
     *
     * <p>NOTE: there is no insufficient-funds check; the balance may go negative.
     *
     * @param amount the amount to subtract
     */
    public void debit(double amount){
        balance-=amount;
    }
    public void credit(double amount){
        balance+=amount;
    }
}
