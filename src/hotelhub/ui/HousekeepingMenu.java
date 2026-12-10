package hotelhub.ui;

import hotelhub.exception.EntityNotFoundException;
import hotelhub.exception.InvalidRoomDataException;
import hotelhub.model.housekeeping.HousekeepingTask;
import hotelhub.model.value.RoomNumber;
import hotelhub.service.HousekeepingService;

import java.util.List;
import java.util.Objects;
import java.util.Scanner;

public class HousekeepingMenu {

    private final HousekeepingService housekeepingService;

    public HousekeepingMenu(HousekeepingService housekeepingService) {
        this.housekeepingService =
                Objects.requireNonNull(housekeepingService);
    }

    public void run() {

        Scanner scanner = new Scanner(System.in);

        boolean running = true;

        while (running) {

            System.out.println("\n===== HOUSEKEEPING MENU =====");
            System.out.println("1. View Open Tasks");
            System.out.println("2. Mark Room as Cleaned");
            System.out.println("3. Exit");
            System.out.print("Choose an option: ");

            if (!scanner.hasNextLine()) {
                break;
            }

            String choice = scanner.nextLine().trim();

            switch (choice) {

                case "1":
                    showOpenTasks();
                    break;

                case "2":
                    markRoomCleaned(scanner);
                    break;

                case "3":
                    System.out.println("Exiting Housekeeping Menu.");
                    running = false;
                    break;

                default:
                    System.out.println("Invalid choice. Try again.");
            }
        }
    }

    private void showOpenTasks() {

        List<HousekeepingTask> tasks =
                housekeepingService.listOpenTasks();

        if (tasks.isEmpty()) {
            System.out.println("No open housekeeping tasks.");
            return;
        }

        System.out.println("\n===== OPEN HOUSEKEEPING TASKS =====");

        for (HousekeepingTask task : tasks) {

            System.out.println(
                    "Booking ID: " + task.bookingId() +
                            " | Room: " + task.roomNumber() +
                            " | Created: " + task.createdAt()
            );
        }
    }

    private void markRoomCleaned(Scanner scanner) {

        System.out.print("Enter room number: ");

        if (!scanner.hasNextLine()) {
            return;
        }

        String input = scanner.nextLine().trim();

        try {

            int number = Integer.parseInt(input);

            RoomNumber roomNumber = RoomNumber.of(number);

            housekeepingService.completeTask(roomNumber);

            System.out.println(
                    "Room " + roomNumber +
                            " marked as cleaned successfully."
            );

        } catch (NumberFormatException e) {

            System.out.println("Please enter a valid number.");

        } catch (InvalidRoomDataException e) {

            System.out.println("Invalid room number: " + e.getMessage());

        } catch (EntityNotFoundException e) {

            System.out.println(e.getMessage());
        }
    }
}
