package bg.tues.schoolhub.controller.dto;

import java.time.DayOfWeek;
import java.time.LocalTime;

public record LessonRequest(int classId, int teacherId, int subjectId, int roomId,
                            DayOfWeek day, LocalTime start, LocalTime end) {
}
