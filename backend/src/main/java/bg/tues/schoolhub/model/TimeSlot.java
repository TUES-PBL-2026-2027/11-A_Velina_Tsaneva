package bg.tues.schoolhub.model;

import bg.tues.schoolhub.exception.InvalidDataException;
import java.time.DayOfWeek;
import java.time.LocalTime;

public record TimeSlot(DayOfWeek day, LocalTime start, LocalTime end) {

    public TimeSlot {
        if (day == null || start == null || end == null) {
            throw new InvalidDataException("Денят, началото и краят на часа са задължителни.");
        }
        if (day == DayOfWeek.SATURDAY || day == DayOfWeek.SUNDAY) {
            throw new InvalidDataException("Часовете са само от понеделник до петък.");
        }
        if (!start.isBefore(end)) {
            throw new InvalidDataException("Началото на часа трябва да е преди края.");
        }
    }

    /** Два поредни часа не се застъпват, дори единият да започва точно когато другият свършва. */
    public boolean overlaps(TimeSlot other) {
        return day == other.day
                && start.isBefore(other.end)
                && other.start.isBefore(end);
    }
}
