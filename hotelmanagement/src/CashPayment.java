/** Concrete Strategy for cash payments. Simulated: always succeeds. */
public class CashPayment implements Payment{
    @Override
    public boolean processPayment(double amount) {
        return true;
    }
}
