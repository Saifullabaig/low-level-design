/**
 * A seat in a show's seat map, with its own {@link SeatType}, price and
 * {@link SeatStatus}.
 *
 * <p>Seats are per show: the same physical seat in two shows is two {@code Seat} objects, so
 * booking one show never affects another. Status is changed only by
 * {@link MovieTicketBookingSystem}'s {@code synchronized} methods.
 */
public class Seat {
    private final String id;
    private final int row;
    private final int column;
    private final SeatType type;
    private final double price;
    private SeatStatus status;

    public Seat(String id, int row, int column, SeatType type, double price, SeatStatus status) {
        this.id = id;
        this.row = row;
        this.column = column;
        this.type = type;
        this.price = price;
        this.status = status;
    }

    public void setStatus(SeatStatus status) {
        this.status = status;
    }

    public String getId() {
        return id;
    }

    public int getRow() {
        return row;
    }

    public int getColumn() {
        return column;
    }

    public SeatType getType() {
        return type;
    }

    public double getPrice() {
        return price;
    }

    public SeatStatus getStatus() {
        return status;
    }
}
