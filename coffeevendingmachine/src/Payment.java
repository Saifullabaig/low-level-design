/**
 * The money a customer tenders for a drink. A plain immutable value; there is no payment
 * method abstraction in this module.
 */
public class Payment {
    private final double amount;

    public Payment(double amount){
        this.amount = amount;
    }
    public double getAmount(){
        return amount;
    }
}
