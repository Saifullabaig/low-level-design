/**
 * Concrete Strategy for PayPal payments. Simulated: always succeeds.
 */
public class PayPalPaymentProcessor implements PaymentProcessor{
    @Override
    public boolean processPayment(double amount) {
        return true;
    }
}
