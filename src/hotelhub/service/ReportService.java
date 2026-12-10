package hotelhub.service;

import hotelhub.model.booking.Booking;
import hotelhub.model.room.Room;
import hotelhub.model.value.MonthlyReport;
import hotelhub.model.value.Money;
import hotelhub.payment.RefundRecord;
import hotelhub.repository.BookingRepository;
import hotelhub.repository.RoomRepository;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.nio.file.Path;
import java.time.Clock;
import java.time.YearMonth;
import java.util.List;
import java.util.Objects;

public class ReportService {

    private final BookingRepository bookingRepository;
    private final RoomRepository roomRepository;
    private final Clock clock;
    private final ReportWriter reportWriter;

    public ReportService(
            BookingRepository bookingRepository,
            RoomRepository roomRepository,
            Clock clock,
            ReportWriter reportWriter) {

        this.bookingRepository =
                Objects.requireNonNull(bookingRepository);

        this.roomRepository =
                Objects.requireNonNull(roomRepository);

        this.clock = Objects.requireNonNull(clock);

        this.reportWriter =
                Objects.requireNonNull(reportWriter);
    }

    public MonthlyReport monthlyReport(YearMonth month) {

        Objects.requireNonNull(month);

        List<Booking> bookings =
                bookingRepository.findAll();

        List<Room> rooms =
                roomRepository.findAll();

        // Calculate booked room nights

        long bookedRoomNights = bookings.stream()
                .filter(booking ->
                        booking.status().holdsRoom()
                                || booking.status().isRevenueBearing())
                .mapToLong(booking ->
                        booking.stay().nightsIn(month))
                .sum();

        // Calculate total room capacity

        long totalRoomNights =
                (long) rooms.size() * month.lengthOfMonth();

        // Calculate occupancy percentage

        BigDecimal occupancyRate;

        if (totalRoomNights == 0) {

            occupancyRate = BigDecimal.ZERO;

        } else {

            occupancyRate = BigDecimal.valueOf(bookedRoomNights)
                    .multiply(BigDecimal.valueOf(100))
                    .divide(
                            BigDecimal.valueOf(totalRoomNights),
                            2,
                            RoundingMode.HALF_UP
                    );
        }

        // Select bookings attributed to this month

        List<Booking> monthlyBookings = bookings.stream()
                .filter(booking ->
                        YearMonth.from(
                                booking.stay().checkIn()
                        ).equals(month))
                .toList();

        // Calculate revenue

        BigDecimal totalRevenue = monthlyBookings.stream()
                .filter(booking ->
                        booking.status().isRevenueBearing())
                .map(booking ->
                        booking.quotedTotal().amount())
                .reduce(
                        BigDecimal.ZERO,
                        BigDecimal::add
                );

        // Subtract refunds

        BigDecimal totalRefunds = monthlyBookings.stream()
                .map(booking ->
                        booking.refund()
                                .map(RefundRecord::amount)
                                .map(Money::amount)
                                .orElse(BigDecimal.ZERO))
                .reduce(
                        BigDecimal.ZERO,
                        BigDecimal::add
                );

        Money revenue = Money.of(
                totalRevenue.subtract(totalRefunds)
        ).roundedHalfUp();

        return new MonthlyReport(
                month,
                occupancyRate,
                revenue
        );
    }

    public MonthlyReport currentMonthReport() {

        return monthlyReport(
                YearMonth.now(clock)
        );
    }

    public void export(YearMonth month, Path target) {

        MonthlyReport report = monthlyReport(month);

        System.out.println(report);

        reportWriter.write(report, target);
    }
}
