import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Back-end bank: stores accounts and executes transactions against them.
 *
 * <p>In Command-pattern terms this is the invoker: it receives a {@link Transaction} and calls
 * {@link Transaction#execute()} without knowing which concrete operation it is.
 *
 * <p>Accounts are kept in a {@link ConcurrentHashMap}, so account lookup and creation are safe
 * to call concurrently. Balance updates are synchronized by {@link Account}.
 */
public class BankingService {
    private final Map<String, Account> accounts = new ConcurrentHashMap<>();

    public void createAccount(String accountNumber, double initialBalance){
        accounts.put(accountNumber, new Account(accountNumber, initialBalance));
    }
    /**
     * Looks up an account.
     *
     * @param accountNumber the account number
     * @return the account, or {@code null} if none exists
     */
    public Account getAccount(String accountNumber){
        return accounts.get(accountNumber);
    }
    /**
     * Executes a transaction command against its account.
     *
     * @param transaction the command to run
     */
    public void processTransaction(Transaction transaction){
        transaction.execute();
    }
}
