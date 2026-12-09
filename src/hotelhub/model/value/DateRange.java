package hotelhub.model.value;

import hotelhub.exception.InvalidDateRangeException;

import java.time.LocalDate;
import java.time.YearMonth;
import java.time.temporal.ChronoUnit;
import java.util.Objects;

public final class DateRange {

    private final LocalDate checkIn;
    private final LocalDate checkOut;

    private DateRange(LocalDate checkIn, LocalDate checkOut) {
        this.checkIn = checkIn;
        this.checkOut = checkOut;
    }

    public static DateRange of(LocalDate checkIn, LocalDate checkOut) {

        if (checkIn == null || checkOut == null || !checkOut.isAfter(checkIn)) {

            throw new InvalidDateRangeException("Check-out must be after check-in");
        }

        return new DateRange(checkIn, checkOut);
    }

    public LocalDate checkIn() {
        return checkIn;
    }

    public LocalDate checkOut() {
        return checkOut;
    }

    public int nights() {
        return Math.toIntExact(ChronoUnit.DAYS.between(checkIn, checkOut));
    }

    public boolean overlaps(DateRange other) {

        return checkIn.isBefore(other.checkOut) && checkOut.isAfter(other.checkIn);
    }

    public boolean startsOn(LocalDate date) {
        return checkIn.equals(date);
    }

    public int nightsIn(YearMonth month) {

        LocalDate start = month.atDay(1);

        LocalDate end = month.plusMonths(1).atDay(1);

        LocalDate from = checkIn.isAfter(start) ? checkIn : start;

        LocalDate to = checkOut.isBefore(end) ? checkOut : end;

        if (!to.isAfter(from)) {
            return 0;
        }

        return Math.toIntExact(
                ChronoUnit.DAYS.between(from, to));
    }

    @Override
    public boolean equals(Object obj) {

        if (this == obj) {
            return true;
        }

        if (obj == null || getClass() != obj.getClass()) {
            return false;
        }

        DateRange other = (DateRange) obj;

        return checkIn.equals(other.checkIn)
                && checkOut.equals(other.checkOut);
    }

    @Override
    public int hashCode() {
        return Objects.hash(checkIn, checkOut);
    }
}