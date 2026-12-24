package bg.tues.schoolhub.model;

import bg.tues.schoolhub.exception.InvalidDataException;

public class Lesson implements Identifiable {

    private final Integer id;
    private final int classId;
    private final int teacherId;
    private final int subjectId;
    private final int roomId;
    private final TimeSlot timeSlot;

    public Lesson(Integer id, int classId, int teacherId, int subjectId, int roomId, TimeSlot timeSlot) {
        if (timeSlot == null) {
            throw new InvalidDataException("Времето на часа е задължително.");
        }
        this.id = id;
        this.classId = classId;
        this.teacherId = teacherId;
        this.subjectId = subjectId;
        this.roomId = roomId;
        this.timeSlot = timeSlot;
    }

    @Override
    public Integer getId() {
        return id;
    }

    public int getClassId() {
        return classId;
    }

    public int getTeacherId() {
        return teacherId;
    }

    public int getSubjectId() {
        return subjectId;
    }

    public int getRoomId() {
        return roomId;
    }

    public TimeSlot getTimeSlot() {
        return timeSlot;
    }
}
