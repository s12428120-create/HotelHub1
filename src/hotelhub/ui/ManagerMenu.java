package hotelhub.ui;

import hotelhub.infrastructure.SettableClock;
import hotelhub.payment.ProviderId;
import hotelhub.pricing.StandardPricingPolicy;
import hotelhub.pricing.RamadanOfferPolicy;
import hotelhub.service.PaymentService;
import hotelhub.service.PricingService;
import hotelhub.service.ReportService;

import java.time.LocalDate;
import java.time.YearMonth;
import java.nio.file.Path;
import java.util.Scanner;

public class ManagerMenu {

    private final PricingService pricingService;
    private final PaymentService paymentService;
    private final ReportService reportService;
    private final SettableClock clock;
    private final Scanner scanner;

    public ManagerMenu(PricingService pricingService,
                       PaymentService paymentService,
                       ReportService reportService,
                       SettableClock clock,
                       Scanner scanner) {

        this.pricingService = pricingService;
        this.paymentService = paymentService;
        this.reportService = reportService;
        this.clock = clock;
        this.scanner = scanner;
    }

    public void run() {

        while (true) {

            System.out.println("\n--- Manager Menu ---");

            System.out.println("1. View active pricing policy");
            System.out.println("2. Switch to Standard Pricing");
            System.out.println("3. Switch to Ramadan Offer");
            System.out.println("4. Switch payment provider");
            System.out.println("5. View monthly report");
            System.out.println("6. Export monthly report");
            System.out.println("7. Set system date");
            System.out.println("0. Back");

            System.out.print("Enter your choice: ");

            String choice = scanner.nextLine();

            try {

                switch (choice) {

                    case "1":
                        System.out.println(
                                pricingService.activePolicyName());
                        break;

                    case "2":
                        pricingService.switchPolicy(
                                new StandardPricingPolicy());

                        System.out.println("Standard Pricing activated");
                        break;

                    case "3":
                        pricingService.switchPolicy(
                                new RamadanOfferPolicy());

                        System.out.println("Ramadan Offer activated");
                        break;

                    case "4":
                        switchPaymentProvider();
                        break;

                    case "5":
                        viewMonthlyReport();
                        break;

                    case "6":
                        exportMonthlyReport();
                        break;

                    case "7":
                        changeDate();
                        break;

                    case "0":
                        return;

                    default:
                        System.out.println("Invalid choice");
                }

            } catch (Exception e) {
                System.out.println("Error: " + e.getMessage());
            }
        }
    }

    private void switchPaymentProvider() {

        System.out.println("Current provider: "
                + paymentService.selectedProvider());

        ProviderId[] providers = ProviderId.values();

        for (int i = 0; i < providers.length; i++) {
            System.out.println((i + 1) + ". " + providers[i]);
        }

        System.out.print("Choose provider: ");

        int choice = Integer.parseInt(scanner.nextLine());

        if (choice < 1 || choice > providers.length) {
            System.out.println("Invalid provider");
            return;
        }

        paymentService.switchProvider(providers[choice - 1]);

        System.out.println("Payment provider changed");
    }

    private void viewMonthlyReport() {

        System.out.print("Enter month (YYYY-MM): ");

        YearMonth month = YearMonth.parse(scanner.nextLine());

        var report = reportService.monthlyReport(month);

        System.out.println("Month: " + month);
        System.out.println("Occupancy rate: " + report.occupancyRate());
        System.out.println("Revenue: " + report.revenue());
    }

    private void exportMonthlyReport() {

        System.out.print("Enter month (YYYY-MM): ");

        YearMonth month = YearMonth.parse(scanner.nextLine());

        System.out.print("Enter file path: ");

        Path path = Path.of(scanner.nextLine());

        reportService.export(month, path);

        System.out.println("Report exported successfully");
    }

    private void changeDate() {

        System.out.print("Enter date (YYYY-MM-DD): ");

        LocalDate date = LocalDate.parse(scanner.nextLine());

        clock.setDate(date);

        System.out.println("System date changed to: " + date);
    }
}