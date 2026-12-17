import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.concurrent.atomic.AtomicLong;

/**
 * Facade for the ATM: the single entry point a customer interacts with.
 *
 * <p>The ATM does not touch balances itself. It builds a {@link Transaction} command
 * ({@link WithdrawalTransaction} or {@link DepositTransaction}), hands it to the
 * {@link BankingService} for execution, and drives the {@link CashDispenser} for the
 * physical side of a withdrawal.
 *
 * <p>Thread-safety: transaction IDs come from a shared {@link AtomicLong}, so concurrent
 * ATMs never produce the same sequence number. Account updates themselves are not
 * synchronized (see {@link Account}).
 */
public class ATM {
    private final BankingService bankingService;
    private final CashDispenser cashDispenser;
    /** Shared across all ATM instances so transaction IDs stay unique process-wide. */
    private static final AtomicLong transactionCounter  = new AtomicLong(0);

    public ATM(BankingService bankingService, CashDispenser cashDispenser){
        this.bankingService = bankingService;
        this.cashDispenser = cashDispenser;
    }

    /**
     * Authenticates the holder of {@code card}.
     *
     * <p>NOTE: this is a stub. No PIN check is performed and every card is accepted, so the
     * other operations do not depend on a prior successful authentication.
     *
     * @param card the inserted card carrying the card number and PIN
     */
    public void authenticateUser(Card card){
        // Authenticate user using card and PIN
        // ...
    }
    /**
     * Returns the current balance of an account.
     *
     * @param accountNumber the account to query
     * @return the account balance
     * @throws NullPointerException if no account exists with that number
     */
    public double checkBalance(String accountNumber){
        Account account = bankingService.getAccount(accountNumber);
        return account.getBalance();
    }
    /**
     * Debits {@code amount} from the account and then dispenses the cash.
     *
     * <p>NOTE: known limitations of this design:
     * <ul>
     *   <li>The account balance is never checked, so a withdrawal can drive it negative.</li>
     *   <li>The debit happens before dispensing. If the dispenser is short of cash it throws
     *       after the account has already been debited, and nothing rolls the debit back.</li>
     *   <li>{@code amount} is truncated to whole currency units when dispensing.</li>
     * </ul>
     *
     * @param accountNumber the account to debit
     * @param amount the amount to withdraw
     * @throws IllegalArgumentException if the dispenser holds less cash than requested
     * @throws NullPointerException if no account exists with that number
     */
    public void withdrawCash(String accountNumber, double amount){
        Account account = bankingService.getAccount(accountNumber);
        Transaction transaction = new WithdrawalTransaction(generateTransactionId(), account, amount);
        bankingService.processTransaction(transaction);
        cashDispenser.dispenseCash((int) amount);
    }

    /**
     * Credits {@code amount} to the account by executing a {@link DepositTransaction}.
     *
     * @param accountNumber the account to credit
     * @param amount the amount deposited
     * @throws NullPointerException if no account exists with that number
     */
    public void depositCash(String accountNumber, double amount){
        Account account = bankingService.getAccount(accountNumber);
        Transaction transaction = new DepositTransaction(generateTransactionId(), account, amount);
        bankingService.processTransaction(transaction);
    }

    /** Builds an ID of the form {@code TXN<yyyyMMddHHmmss><10-digit sequence>}. */
    private String generateTransactionId(){
        long transactionNumber = transactionCounter.incrementAndGet();
        String timestmap = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss"));
        return "TXN" + timestmap + String.format("%010d", transactionNumber);
    }
}
