/**
 * Concrete Strategy for credit card payments. Simulated: always succeeds.
 */
public class CreditCardPaymentProcessor implements PaymentProcessor{

    @Override
    public boolean processPayment(double amount) {
        return true;
    }
}
