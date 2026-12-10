
package hotelhub.ui;

import hotelhub.command.*;
import hotelhub.exception.HotelHubException;
import hotelhub.model.booking.Booking;
import hotelhub.model.guest.Guest;
import hotelhub.model.guest.MembershipLevel;
import hotelhub.model.room.Room;
import hotelhub.model.value.*;
import hotelhub.pricing.ExtraService;
import hotelhub.service.*;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.EnumSet;
import java.util.Optional;
import java.util.Scanner;
import java.util.Set;
import java.util.NoSuchElementException;
import java.util.Locale;

public class ReceptionistMenu {

    private final BookingService bookingService;
    private final BookingLifecycleService lifecycle;
    private final GuestService guestService;
    private final RoomService roomService;
    private final CommandHistory commands;
    private final Scanner scanner;

    public ReceptionistMenu(
            BookingService bookingService,
            BookingLifecycleService lifecycle,
            GuestService guestService,
            RoomService roomService,
            CommandHistory commands,
            Scanner scanner) {

        this.bookingService = bookingService;
        this.lifecycle = lifecycle;
        this.guestService = guestService;
        this.roomService = roomService;
        this.commands = commands;
        this.scanner = scanner;
    }

    public void run() {

        while (true) {

            printMenu();

            if (!scanner.hasNextLine()) {
                return;
            }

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
                        listBookings();
                        break;

                    case "5":
                        payBooking();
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
                        markNoShow();
                        break;

                    case "10":
                        findBooking();
                        break;

                    case "11":
                        undo();
                        break;

                    case "12":
                        redo();
                        break;

                    case "0":
                        return;

                    default:
                        System.out.println("Invalid choice.");
                }

            } catch (NoSuchElementException e) {

                System.out.println("Input ended. Returning to menu.");
                return;

            } catch (HotelHubException |
                     IllegalArgumentException |
                     DateTimeParseException e) {

                System.out.println("Error: " + e.getMessage());
            }
        }
    }

    private void printMenu() {

        System.out.println("\n===== RECEPTIONIST MENU =====");
        System.out.println("1. Register Guest");
        System.out.println("2. View Rooms");
        System.out.println("3. Create Booking");
        System.out.println("4. List Bookings");
        System.out.println("5. Pay Booking");
        System.out.println("6. Check In");
        System.out.println("7. Check Out");
        System.out.println("8. Cancel Booking");
        System.out.println("9. Mark No Show");
        System.out.println("10. Find Booking");
        System.out.println("11. Undo");
        System.out.println("12. Redo");
        System.out.println("0. Back");
        System.out.print("Choose an option: ");
        System.out.flush();
    }

    private void registerGuest() {

        String name = read("Guest name: ");

        Email email = Email.of(read("Guest email: "));

        String phoneInput = read(
                "Phone number (optional): ");

        Optional<PhoneNumber> phone =
                phoneInput.isBlank()
                        ? Optional.empty()
                        : Optional.of(PhoneNumber.of(phoneInput));

        MembershipLevel membership =
                MembershipLevel.valueOf(
                        read("Membership (REGULAR/SILVER/GOLD): ")
                                .toUpperCase(Locale.ROOT));

        Guest guest = guestService.register(
                name,
                email,
                phone,
                membership
        );

        System.out.println(
                "Guest registered successfully: " + guest.name());
    }

    private void showRooms() {

        System.out.println("\n===== ROOMS =====");

        for (Room room : roomService.listAll()) {

            System.out.println(
                    "Room: " + room.number()
                            + " | Type: " + room.typeCode()
                            + " | Status: " + room.status()
                            + " | Price: " + room.roomCharge(1)
            );
        }
    }

    private void createBooking() {

        Email email = Email.of(read("Guest email: "));

        RoomNumber room = RoomNumber.of(
                Integer.parseInt(read("Room number: "))
        );

        LocalDate checkIn = LocalDate.parse(
                read("Check-in (YYYY-MM-DD): "));

        LocalDate checkOut = LocalDate.parse(
                read("Check-out (YYYY-MM-DD): "));

        Set<ExtraService> extras =
                EnumSet.noneOf(ExtraService.class);

        if (yes("Add extra bed? (y/n): ")) {
            extras.add(ExtraService.EXTRA_BED);
        }

        if (yes("Add airport pickup? (y/n): ")) {
            extras.add(ExtraService.AIRPORT_PICKUP);
        }

        if (yes("Add late checkout? (y/n): ")) {
            extras.add(ExtraService.LATE_CHECKOUT);
        }

        String requests = read("Special requests: ");

        BookingRequest request = new BookingRequest(
                email,
                room,
                checkIn,
                checkOut,
                extras,
                requests
        );

        commands.execute(
                new CreateBookingCommand(
                        bookingService,
                        request
                )
        );

        System.out.println("Booking created successfully.");

        listBookings();
    }

    private void listBookings() {

        System.out.println("\n===== BOOKINGS =====");

        if (bookingService.listAll().isEmpty()) {
            System.out.println("No bookings found.");
            return;
        }

        for (Booking booking : bookingService.listAll()) {
            printBooking(booking);
        }
    }

    private void findBooking() {

        Booking booking = bookingService.find(
                readBookingId());

        printBooking(booking);
    }

    private void printBooking(Booking booking) {

        System.out.println("----------------------");

        System.out.println("ID: " + booking.id());
        System.out.println("Guest: " + booking.guest().name());
        System.out.println("Room: " + booking.room().number());
        System.out.println("Check-in: " + booking.stay().checkIn());
        System.out.println("Check-out: " + booking.stay().checkOut());
        System.out.println("Total: " + booking.quotedTotal());
        System.out.println("Paid: " + booking.paidAmount());
        System.out.println("Status: " + booking.status());
    }

    private void payBooking() {

        lifecycle.pay(readBookingId());

        System.out.println("Payment successful.");
    }

    private void checkIn() {

        commands.execute(
                new CheckInCommand(
                        lifecycle,
                        readBookingId()
                )
        );

        System.out.println("Check-in successful.");
    }

    private void checkOut() {

        commands.execute(
                new CheckOutCommand(
                        lifecycle,
                        readBookingId()
                )
        );

        System.out.println("Check-out successful.");
    }

    private void cancelBooking() {

        commands.execute(
                new CancelBookingCommand(
                        lifecycle,
                        readBookingId()
                )
        );

        System.out.println("Booking cancelled.");
    }

    private void markNoShow() {

        lifecycle.markNoShow(readBookingId());

        System.out.println("Booking marked as no-show.");
    }

    private void undo() {

        if (!commands.canUndo()) {
            System.out.println("Nothing to undo.");
            return;
        }

        commands.undo();

        System.out.println("Undo successful.");
    }

    private void redo() {

        if (!commands.canRedo()) {
            System.out.println("Nothing to redo.");
            return;
        }

        commands.redo();

        System.out.println("Redo successful.");
    }

    private BookingId readBookingId() {

        return BookingId.of(
                Long.parseLong(read("Booking ID: "))
        );
    }

    private String read(String message) {

        System.out.print(message);
        System.out.flush();

        if (!scanner.hasNextLine()) {
            throw new NoSuchElementException(
                    "Input ended before completing the operation");
        }

        return scanner.nextLine().trim();
    }

    private boolean yes(String message) {

        while (true) {

            String answer = read(message);

            if (answer.equalsIgnoreCase("y")) {
                return true;
            }

            if (answer.equalsIgnoreCase("n")) {
                return false;
            }

            System.out.println(
                    "Invalid input. Please enter y or n.");
        }
    }
}
