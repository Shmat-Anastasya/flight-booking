package booking.model;

public class Booking {
    private final int id;
    private final Flight flight;
    private final Passenger passenger;
    private final String seat;
    private final int holdMinutes;
    private final int passengerCount;

    public Booking(int id, Flight flight, Passenger passenger, String seat) {
        this(id, flight, passenger, seat, 0, 1);
    }

    public Booking(int id, Flight flight, Passenger passenger, String seat, int holdMinutes) {
        this(id, flight, passenger, seat, holdMinutes, 1);
    }

    public Booking(
            int id,
            Flight flight,
            Passenger passenger,
            String seat,
            int holdMinutes,
            int passengerCount) {
        this.id = id;
        this.flight = flight;
        this.passenger = passenger;
        this.seat = seat;
        this.holdMinutes = holdMinutes;
        this.passengerCount = passengerCount;
    }

    public int getHoldMinutes() {
        return holdMinutes;
    }

    public int getPassengerCount() {
        return passengerCount;
    }

    public int getId() {
        return id;
    }

    public Flight getFlight() {
        return flight;
    }

    public Passenger getPassenger() {
        return passenger;
    }

    public String getSeat() {
        return seat;
    }

    @Override
    public String toString() {
        return "Бронь №" + id
                + ": рейс " + flight.getNumber()
                + " (" + flight.getRoute() + ")"
                + ", место " + seat
                + ", пассажир " + passenger.getName()
                + ", пассажиров " + passengerCount
                + ", удержание " + holdMinutes + " мин";
    }
}