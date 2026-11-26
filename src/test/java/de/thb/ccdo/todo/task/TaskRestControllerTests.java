package de.thb.ccdo.todo.task;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.test.web.servlet.MockMvc;

/** Web-Schicht-Tests: nur der Controller wird geladen, der Service ist ein Mock. */
@WebMvcTest(TaskRestController.class)
class TaskRestControllerTests {

    @Autowired
    private MockMvc mvc;

    @MockitoBean
    private TaskService service;

    private static Task task(long id, String title) {
        Task task = new Task(title);
        ReflectionTestUtils.setField(task, "id", id);
        return task;
    }

    @Test
    void listeLiefertAlleAufgaben() throws Exception {
        when(service.findAll()).thenReturn(List.of(task(1, "A"), task(2, "B")));

        mvc.perform(get("/api/tasks"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].title").value("A"));
    }

    @Test
    void getLiefertEineAufgabe() throws Exception {
        when(service.findById(1L)).thenReturn(task(1, "A"));

        mvc.perform(get("/api/tasks/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.done").value(false));
    }

    @Test
    void getUnbekannteIdLiefert404() throws Exception {
        when(service.findById(99L)).thenThrow(new TaskNotFoundException(99L));

        mvc.perform(get("/api/tasks/99"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.detail").value("Aufgabe 99 nicht gefunden"));
    }

    @Test
    void postLegtAufgabeAn() throws Exception {
        when(service.create(any(TaskRequest.class))).thenReturn(task(7, "Neu"));

        mvc.perform(post("/api/tasks")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"title\": \"Neu\"}"))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", "/api/tasks/7"))
                .andExpect(jsonPath("$.title").value("Neu"));
    }

    @Test
    void postOhneTitelLiefert400() throws Exception {
        mvc.perform(post("/api/tasks")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"title\": \"  \"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.title").exists());

        verifyNoInteractions(service);
    }

    @Test
    void postMitZuLangemTitelLiefert400() throws Exception {
        String title = "x".repeat(Task.TITLE_MAX_LENGTH + 1);

        mvc.perform(post("/api/tasks")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"title\": \"" + title + "\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.title").exists());
    }

    @Test
    void putAendertAufgabe() throws Exception {
        Task changed = task(1, "Geändert");
        changed.setDone(true);
        when(service.update(eq(1L), any(TaskRequest.class))).thenReturn(changed);

        mvc.perform(put("/api/tasks/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"title\": \"Geändert\", \"done\": true}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.done").value(true));
    }

    @Test
    void putUnbekannteIdLiefert404() throws Exception {
        when(service.update(eq(99L), any(TaskRequest.class))).thenThrow(new TaskNotFoundException(99L));

        mvc.perform(put("/api/tasks/99")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"title\": \"X\"}"))
                .andExpect(status().isNotFound());
    }

    @Test
    void doneMarkiertAufgabeAlsErledigt() throws Exception {
        Task done = task(1, "A");
        done.setDone(true);
        when(service.markDone(1L)).thenReturn(done);

        mvc.perform(post("/api/tasks/1/done"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.done").value(true));
    }

    @Test
    void deleteLiefert204() throws Exception {
        mvc.perform(delete("/api/tasks/1"))
                .andExpect(status().isNoContent());

        verify(service).delete(1L);
    }

    @Test
    void deleteUnbekannteIdLiefert404() throws Exception {
        doThrow(new TaskNotFoundException(99L)).when(service).delete(99L);

        mvc.perform(delete("/api/tasks/99"))
                .andExpect(status().isNotFound());
    }
}
