package bg.tues.schoolhub.controller.dto;

import java.util.Set;

public record TeacherRequest(String firstName, String lastName, Set<Integer> subjectIds) {
}
