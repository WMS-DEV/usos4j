package pl.wmsdev.usos4j.api.calendar;

import pl.wmsdev.usos4j.model.calendar.UsosCalendarEvent;
import java.time.LocalDateTime;
import java.util.List;

public interface UsosCalendarServerAPI {

    UsosCalendarEvent calendarEvent(String eventId);

    List<UsosCalendarEvent> search(String facultyId, LocalDateTime startDate, LocalDateTime endDate);
}
