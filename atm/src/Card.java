/**
 * An ATM card: the card number and PIN presented to {@link ATM#authenticateUser(Card)}.
 * Immutable value object.
 */
public class Card {
    private final String cardNumber;
    private final String pin;

    public Card(String cardNumber, String pin){
        this.cardNumber = cardNumber;
        this.pin = pin;
    }
    public String getCardNumber(){
        return cardNumber;
    }
    public String getPin(){
        return pin;
    }
}
