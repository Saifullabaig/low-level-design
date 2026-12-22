/**
 * Concrete Command that debits the account by the transaction amount.
 *
 * <p>{@link Account#debit(double)} rejects the withdrawal if the balance is too low.
 */
public class WithdrawalTransaction extends Transaction{

    public WithdrawalTransaction(String transactionId, Account account, double amount){
        super(transactionId, account, amount);
    }

    @Override
    public void execute(){
        account.debit(amount);
    }
}
