/**
 * Concrete Command that debits the account by the transaction amount.
 *
 * <p>NOTE: no balance check is made here or in {@link Account#debit(double)}, so the
 * account can be overdrawn.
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
