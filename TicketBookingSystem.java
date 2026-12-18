import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Multithreaded Ticket Booking System (CLI)
 *
 * - Available tickets are stored in an ArrayList.
 * - Bookings are stored in a HashMap (user -> tickets booked).
 * - Each user runs in its own thread.
 * - synchronized methods prevent double booking.
 * - Custom exceptions handle invalid requests.
 */

// ---------- Main ----------

public class TicketBookingSystem {
    public static void main(String[] args) throws InterruptedException {
        int totalTickets = 10;
        TicketCounter counter = new TicketCounter(totalTickets);

        System.out.println("Welcome to the Ticket Booking System");
        System.out.println("Total tickets available: " + totalTickets + "\n");

        List<UserThread> users = new ArrayList<>();
        users.add(new UserThread(counter, "Alice", 3));
        users.add(new UserThread(counter, "Bob", 2));
        users.add(new UserThread(counter, "Charlie", 4));
        users.add(new UserThread(counter, "Diana", 0));    // invalid: zero tickets
        users.add(new UserThread(counter, "Eve", -2));     // invalid: negative
        users.add(new UserThread(counter, "Frank", 5));    // may fail: not enough left
        users.add(new UserThread(counter, "Grace", 1));
        users.add(new UserThread(counter, "  ", 1));       // invalid: blank name

        for (UserThread t : users) {
            t.start();
        }
        for (UserThread t : users) {
            t.join(); // wait for all users to finish
        }

        counter.printSummary();
    }
}

// ---------- Custom Exceptions ----------

class InvalidBookingException extends Exception {
    public InvalidBookingException(String message) {
        super(message);
    }
}

class InsufficientTicketsException extends Exception {
    public InsufficientTicketsException(String message) {
        super(message);
    }
}

// ---------- Shared Resource ----------

class TicketCounter {
    private final List<Integer> availableTickets = new ArrayList<>();
    private final Map<String, List<Integer>> bookings = new HashMap<>();

    public TicketCounter(int totalTickets) {
        for (int i = 1; i <= totalTickets; i++) {
            availableTickets.add(i);
        }
    }

    // synchronized: only one thread can check + book at a time,
    // so the same ticket can never be given to two users.
    public synchronized List<Integer> bookTickets(String user, int count)
            throws InvalidBookingException, InsufficientTicketsException {

        if (user == null || user.trim().isEmpty()) {
            throw new InvalidBookingException("User name cannot be empty.");
        }
        if (count <= 0) {
            throw new InvalidBookingException("Number of tickets must be greater than 0 (requested: " + count + ").");
        }
        if (availableTickets.isEmpty()) {
            throw new InsufficientTicketsException("Sold out! No tickets left.");
        }
        if (count > availableTickets.size()) {
            throw new InsufficientTicketsException(
                    "Only " + availableTickets.size() + " ticket(s) left, but " + count + " requested.");
        }

        List<Integer> booked = new ArrayList<>();
        for (int i = 0; i < count; i++) {
            booked.add(availableTickets.remove(0));
        }
        bookings.computeIfAbsent(user, k -> new ArrayList<>()).addAll(booked);
        return booked;
    }

    public synchronized int getRemainingCount() {
        return availableTickets.size();
    }

    public synchronized void printSummary() {
        System.out.println("\n========== FINAL BOOKING SUMMARY ==========");
        if (bookings.isEmpty()) {
            System.out.println("No bookings were made.");
        } else {
            for (Map.Entry<String, List<Integer>> entry : bookings.entrySet()) {
                System.out.println(entry.getKey() + " -> Tickets " + entry.getValue());
            }
        }
        System.out.println("Remaining tickets : " + availableTickets.size() + " " + availableTickets);
        System.out.println("===========================================");
    }
}

// ---------- User Thread ----------

class UserThread extends Thread {
    private final TicketCounter counter;
    private final String userName;
    private final int ticketsWanted;

    public UserThread(TicketCounter counter, String userName, int ticketsWanted) {
        super(userName);
        this.counter = counter;
        this.userName = userName;
        this.ticketsWanted = ticketsWanted;
    }

    @Override
    public void run() {
        try {
            List<Integer> booked = counter.bookTickets(userName, ticketsWanted);
            System.out.println("[SUCCESS] " + userName + " booked " + ticketsWanted
                    + " ticket(s): " + booked
                    + " | Remaining: " + counter.getRemainingCount());
        } catch (InvalidBookingException e) {
            System.out.println("[INVALID] " + userName + ": " + e.getMessage());
        } catch (InsufficientTicketsException e) {
            System.out.println("[FAILED]  " + userName + ": " + e.getMessage());
        }
    }
}
