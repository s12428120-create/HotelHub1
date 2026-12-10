package hotelhub.model.value;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.YearMonth;
import java.util.Objects;

public final class MonthlyReport {

    private final YearMonth month;
    private final BigDecimal occupancyRate;
    private final Money revenue;

    public MonthlyReport(
            YearMonth month,
            BigDecimal occupancyRate,
            Money revenue) {

        this.month = Objects.requireNonNull(month);
        this.occupancyRate = Objects.requireNonNull(occupancyRate)
                .setScale(2, RoundingMode.HALF_UP);
        this.revenue = Objects.requireNonNull(revenue)
                .roundedHalfUp();
    }

    public YearMonth month() {
        return month;
    }

    public BigDecimal occupancyRate() {
        return occupancyRate;
    }

    public Money revenue() {
        return revenue;
    }

    @Override
    public String toString() {

        return "========== MONTHLY REPORT ==========\n" +
                "Month: " + month + "\n" +
                "Occupancy Rate: " + occupancyRate + "%\n" +
                "Revenue: " + revenue + "\n" +
                "====================================";
    }
}
