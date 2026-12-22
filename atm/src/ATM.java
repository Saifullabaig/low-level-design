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
 * ATMs never produce the same sequence number. {@link #withdrawCash} holds the dispenser's lock
 * for the whole withdrawal, and {@link Account} synchronizes its own balance updates.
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
     * Debits {@code amount} from the account and dispenses the cash, or does neither.
     *
     * <p>The cash is checked before the debit, and both happen under the dispenser's lock, so
     * no other withdrawal can take the cash in between.
     *
     * @param accountNumber the account to debit
     * @param amount the amount to withdraw, in whole currency units
     * @throws IllegalArgumentException if the amount is not a positive whole number, the
     *         machine is short of cash or the account balance is too low
     * @throws NullPointerException if no account exists with that number
     */
    public void withdrawCash(String accountNumber, double amount){
        int cash = (int) amount;
        if(cash != amount){
            throw new IllegalArgumentException("Only whole amounts can be withdrawn.");
        }
        Account account = bankingService.getAccount(accountNumber);
        Transaction transaction = new WithdrawalTransaction(generateTransactionId(), account, amount);
        synchronized (cashDispenser){
            if(!cashDispenser.hasCash(cash)){
                throw new IllegalArgumentException("Insufficient cash available in the ATM.");
            }
            bankingService.processTransaction(transaction);
            cashDispenser.dispenseCash(cash);
        }
    }

    /**
     * Credits {@code amount} to the account by executing a {@link DepositTransaction}.
     *
     * @param accountNumber the account to credit
     * @param amount the amount deposited
     * @throws IllegalArgumentException if the amount is not positive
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
