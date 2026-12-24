package bg.tues.schoolhub.model;

import java.util.Set;

public class Teacher extends Person {

    private final Set<Integer> subjectIds;

    public Teacher(Integer id, String firstName, String lastName, Set<Integer> subjectIds) {
        super(id, firstName, lastName);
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
