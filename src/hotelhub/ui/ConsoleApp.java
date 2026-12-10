package hotelhub.ui;

import hotelhub.app.ApplicationContext;
import hotelhub.model.value.ScenarioResult;

import java.util.List;
import java.util.Scanner;

public class ConsoleApp {

    private final ReceptionistMenu receptionist;
    private final HousekeepingMenu housekeeping;
    private final ManagerMenu manager;
    private final AcceptanceScenarioRunner scenarios;
    private final Scanner scanner;

    public ConsoleApp(
            ApplicationContext context,
            AcceptanceScenarioRunner scenarios,
            Scanner scanner) {

        this.scanner = scanner;
        this.scenarios = scenarios;

        receptionist = new ReceptionistMenu(
                context.bookingService(),
                context.lifecycleService(),
                context.guestService(),
                context.roomService(),
                context.commandHistory(),
                scanner
        );

        housekeeping = new HousekeepingMenu(
                context.housekeepingService()
        );

        manager = new ManagerMenu(
                context.pricingService(),
                context.paymentService(),
                context.reportService(),
                context.clock(),
                scanner
        );
    }

    public void run() {

        boolean running = true;

        while (running) {

            System.out.println("\n========== HOTEL HUB ==========");
            System.out.println("1. Receptionist");
            System.out.println("2. Housekeeping");
            System.out.println("3. Manager");
            System.out.println("4. Run Acceptance Scenarios");
            System.out.println("0. Exit");

            System.out.print("Choose role: ");

            String choice = scanner.nextLine().trim();

            try {

                switch (choice) {

                    case "1":
                        receptionist.run();
                        break;

                    case "2":
                        housekeeping.run();
                        break;

                    case "3":
                        manager.run();
                        break;

                    case "4":
                        runScenarios();
                        break;

                    case "0":
                        running = false;
                        System.out.println("Goodbye!");
                        break;

                    default:
                        System.out.println("Invalid choice.");
                }

            } catch (Exception e) {

                System.out.println("Error: " + e.getMessage());
            }
        }
    }

    private void runScenarios() {

        List<ScenarioResult> results =
                scenarios.runAll();

        int passed = 0;

        System.out.println("\n===== ACCEPTANCE RESULTS =====");

        for (ScenarioResult result : results) {

            System.out.println(
                    result.id() +
                            " | Expected: " + result.expected() +
                            " | Actual: " + result.actual() +
                            " | " + (result.passed() ? "PASS" : "FAIL")
            );

            if (result.passed()) {
                passed++;
            }
        }

        System.out.println("\nPassed: " + passed);
        System.out.println("Failed: " + (results.size() - passed));
        System.out.println("Total: " + results.size());
    }
}
