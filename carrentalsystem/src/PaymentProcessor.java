/**
 * Strategy interface for charging a customer.
 *
 * <p>{@link RentalSystem} depends only on this interface, so payment providers
 * ({@link CreditCardPaymentProcessor}, {@link PayPalPaymentProcessor}) can be swapped without
 * changing the reservation logic.
 */
public interface PaymentProcessor {
    /**
     * Charges {@code amount}.
     *
     * @param amount the amount to charge
     * @return {@code true} if the payment succeeded
     */
    boolean processPayment(double amount);
}
