package hotelhub.ui;

import hotelhub.command.CancelBookingCommand;
import hotelhub.command.CheckInCommand;
import hotelhub.command.CheckOutCommand;
import hotelhub.command.CommandHistory;
import hotelhub.command.CreateBookingCommand;

import hotelhub.model.booking.Booking;
import hotelhub.model.guest.Guest;
import hotelhub.model.guest.MembershipLevel;
import hotelhub.model.room.Room;
import hotelhub.model.value.*;

import hotelhub.service.BookingLifecycleService;
import hotelhub.service.BookingService;
import hotelhub.service.GuestService;
import hotelhub.service.RoomService;

import java.time.LocalDate;
import java.util.Optional;
import java.util.Set;
import java.util.Scanner;

public class ReceptionistMenu {

    private final BookingService bookingService;
    private final BookingLifecycleService lifecycleService;
    private final GuestService guestService;
    private final RoomService roomService;
    private final CommandHistory commandHistory;
    private final Scanner scanner;

    public ReceptionistMenu(
            BookingService bookingService,
            BookingLifecycleService lifecycleService,
            GuestService guestService,
            RoomService roomService,
            CommandHistory commandHistory,
            Scanner scanner) {

        this.bookingService = bookingService;
        this.lifecycleService = lifecycleService;
        this.guestService = guestService;
        this.roomService = roomService;
        this.commandHistory = commandHistory;
        this.scanner = scanner;
    }

    public void run() {

        boolean running = true;

        while (running) {

            System.out.println("\n===== RECEPTIONIST MENU =====");
            System.out.println("1. Register Guest");
            System.out.println("2. View Rooms");
            System.out.println("3. Create Booking");
            System.out.println("4. View Bookings");
            System.out.println("5. Pay for Booking");
            System.out.println("6. Check In");
            System.out.println("7. Check Out");
            System.out.println("8. Cancel Booking");
            System.out.println("9. Undo");
            System.out.println("10. Redo");
            System.out.println("0. Back");

            System.out.print("Choose an option: ");

            String choice = scanner.nextLine().trim();

            try {

                switch (choice) {

                    case "1":
                        registerGuest();
                        break;

                    case "2":
                        showRooms();
                        break;

                    case "3":
                        createBooking();
                        break;

                    case "4":
                        showBookings();
                        break;

                    case "5":
                        payForBooking();
                        break;

                    case "6":
                        checkIn();
                        break;

                    case "7":
                        checkOut();
                        break;

                    case "8":
                        cancelBooking();
                        break;

                    case "9":
                        undo();
                        break;

                    case "10":
                        redo();
                        break;

                    case "0":
                        running = false;
                        break;

                    default:
                        System.out.println("Invalid choice.");
                }

            } catch (Exception e) {

                System.out.println("Operation failed: " + e.getMessage());
            }
        }
    }

    private void registerGuest() {

        System.out.print("Guest name: ");
        String name = scanner.nextLine().trim();

        System.out.print("Guest email: ");
        Email email = Email.of(scanner.nextLine().trim());

        System.out.print("Phone number (leave empty if unavailable): ");
        String phone = scanner.nextLine().trim();

        Optional<PhoneNumber> phoneNumber =
                phone.isEmpty()
                        ? Optional.empty()
                        : Optional.of(PhoneNumber.of(phone));

        System.out.println("1. Regular");
        System.out.println("2. Gold");
        System.out.print("Membership: ");

        String membershipChoice = scanner.nextLine().trim();

        MembershipLevel membership;

        if (membershipChoice.equals("1")) {
            membership = MembershipLevel.REGULAR;
        } else if (membershipChoice.equals("2")) {
            membership = MembershipLevel.GOLD;
        } else {
            System.out.println("Invalid membership choice.");
            return;
        }

        Guest guest = guestService.register(
                name,
                email,
                phoneNumber,
                membership
        );

        System.out.println(
                "Guest registered successfully: " + guest.name()
        );
    }

    private void showRooms() {

        System.out.println("\n===== ROOMS =====");

        for (Room room : roomService.listAll()) {

            System.out.println(
                    "Room: " + room.number() +
                            " | Type: " + room.typeCode() +
                            " | Status: " + room.status() +
                            " | Price: " + room.roomCharge(1)
            );
        }
    }

    private void createBooking() {

        System.out.print("Guest email: ");
        Email email = Email.of(scanner.nextLine().trim());

        System.out.print("Room number: ");
        RoomNumber roomNumber =
                RoomNumber.of(Integer.parseInt(scanner.nextLine().trim()));

        System.out.print("Check-in date (YYYY-MM-DD): ");
        LocalDate checkIn =
                LocalDate.parse(scanner.nextLine().trim());

        System.out.print("Check-out date (YYYY-MM-DD): ");
        LocalDate checkOut =
                LocalDate.parse(scanner.nextLine().trim());

        System.out.print("Special requests: ");
        String requests = scanner.nextLine().trim();

        BookingRequest request = new BookingRequest(
                email,
                roomNumber,
                checkIn,
                checkOut,
                Set.of(),
                requests
        );

        commandHistory.execute(
                new CreateBookingCommand(
                        bookingService,
                        request
                )
        );

        System.out.println("Booking created successfully.");

        showBookings();
    }

    private void showBookings() {

        System.out.println("\n===== BOOKINGS =====");

        if (bookingService.listAll().isEmpty()) {
            System.out.println("No bookings found.");
            return;
        }

        for (Booking booking : bookingService.listAll()) {

            System.out.println(
                    "ID: " + booking.id() +
                            " | Guest: " + booking.guest().name() +
                            " | Room: " + booking.room().number() +
                            " | Check-in: " + booking.stay().checkIn() +
                            " | Check-out: " + booking.stay().checkOut() +
                            " | Status: " + booking.status() +
                            " | Total: " + booking.quotedTotal()
            );
        }
    }

    private void payForBooking() {

        BookingId id = readBookingId();

        lifecycleService.pay(id);

        System.out.println("Payment completed successfully.");
    }

    private void checkIn() {

        BookingId id = readBookingId();

        commandHistory.execute(
                new CheckInCommand(lifecycleService, id)
        );

        System.out.println("Check-in completed successfully.");
    }

    private void checkOut() {

        BookingId id = readBookingId();

        commandHistory.execute(
                new CheckOutCommand(lifecycleService, id)
        );

        System.out.println("Check-out completed successfully.");
    }

    private void cancelBooking() {

        BookingId id = readBookingId();

        commandHistory.execute(
                new CancelBookingCommand(lifecycleService, id)
        );

        System.out.println("Booking cancelled successfully.");
    }

    private void undo() {

        if (!commandHistory.canUndo()) {
            System.out.println("Nothing to undo.");
            return;
        }

        commandHistory.undo();

        System.out.println("Undo completed.");
    }

    private void redo() {

        if (!commandHistory.canRedo()) {
            System.out.println("Nothing to redo.");
            return;
        }

        commandHistory.redo();

        System.out.println("Redo completed.");
    }

    private BookingId readBookingId() {

        System.out.print("Enter booking ID: ");

        return BookingId.of(
                Integer.parseInt(scanner.nextLine().trim())
        );
    }
}
