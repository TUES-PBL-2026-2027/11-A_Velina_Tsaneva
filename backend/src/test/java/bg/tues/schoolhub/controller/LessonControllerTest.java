package bg.tues.schoolhub.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import bg.tues.schoolhub.exception.LessonConflictException;
import bg.tues.schoolhub.exception.ResourceNotFoundException;
import bg.tues.schoolhub.model.Lesson;
import bg.tues.schoolhub.model.TimeSlot;
import bg.tues.schoolhub.service.LessonService;
import java.time.DayOfWeek;
import java.time.LocalTime;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

@WebMvcTest(LessonController.class)
class LessonControllerTest {

    private static final String LESSON_JSON = """
            {"classId": 1, "teacherId": 1, "subjectId": 1, "roomId": 1,
             "day": "MONDAY", "start": "08:00", "end": "08:40"}
            """;

    @Autowired
    private MockMvc browser;

    @MockitoBean
    private LessonService service;

    @Test
    void returnsCreatedLessonWithItsNumber() throws Exception {
        TimeSlot timeSlot = new TimeSlot(DayOfWeek.MONDAY, LocalTime.of(8, 0), LocalTime.of(8, 40));
        when(service.create(any())).thenReturn(new Lesson(5, 1, 1, 1, 1, timeSlot));

        sendLesson(LESSON_JSON)
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(5))
                .andExpect(jsonPath("$.timeSlot.day").value("MONDAY"));
    }

    @Test
    void explainsConflictToTheUser() throws Exception {
        when(service.create(any())).thenThrow(new LessonConflictException("Кабинетът вече е зает."));

        sendLesson(LESSON_JSON)
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.message").value("Кабинетът вече е зает."));
    }

    @Test
    void rejectsLessonThatEndsBeforeItStarts() throws Exception {
        sendLesson(LESSON_JSON.replace("08:40", "07:00"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void rejectsUnknownDay() throws Exception {
        sendLesson(LESSON_JSON.replace("MONDAY", "FUNDAY"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void returnsNotFoundForMissingLesson() throws Exception {
        when(service.findById(99)).thenThrow(new ResourceNotFoundException("Няма запис с номер 99."));

        browser.perform(get("/api/lessons/99"))
                .andExpect(status().isNotFound());
    }

    private ResultActions sendLesson(String json) throws Exception {
        return browser.perform(post("/api/lessons").contentType(MediaType.APPLICATION_JSON).content(json));
    }
}
