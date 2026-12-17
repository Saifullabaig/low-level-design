/**
 * Command-pattern base class for an operation on a single {@link Account}.
 *
 * <p>Each subclass encapsulates one operation ({@link WithdrawalTransaction},
 * {@link DepositTransaction}) behind {@link #execute()}, so {@link BankingService} can run
 * any transaction uniformly and new types can be added without changing the invoker.
 */
public abstract class Transaction {
    protected final String transactionId;
    protected final Account account;
    protected final double amount;

    public Transaction(String transactionId, Account account, double amount){
        this.transactionId = transactionId;
        this.account = account;
        this.amount = amount;
    }

    /** Applies this transaction to its account. */
    public abstract void execute();
}
