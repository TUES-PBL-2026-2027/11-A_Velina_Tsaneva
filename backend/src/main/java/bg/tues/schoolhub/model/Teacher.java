package bg.tues.schoolhub.model;

import bg.tues.schoolhub.exception.InvalidDataException;
import java.util.Objects;
import java.util.Set;

public class Teacher extends Person {

    private final Set<Integer> subjectIds;

    public Teacher(Integer id, String firstName, String lastName, Set<Integer> subjectIds) {
        super(id, firstName, lastName);
        if (subjectIds == null || subjectIds.stream().anyMatch(Objects::isNull)) {
            throw new InvalidDataException("Списъкът с предмети е задължителен.");
        }
        // Копие, за да не може някой да промени предметите отвън.
        this.subjectIds = Set.copyOf(subjectIds);
    }

    public Set<Integer> getSubjectIds() {
        return subjectIds;
    }

    public boolean teaches(int subjectId) {
        return subjectIds.contains(subjectId);
    }
}
