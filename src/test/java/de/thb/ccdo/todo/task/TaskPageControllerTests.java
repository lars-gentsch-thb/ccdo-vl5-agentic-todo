package de.thb.ccdo.todo.task;

import static org.hamcrest.Matchers.containsString;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.test.web.servlet.MockMvc;

/** Tests der HTML-Oberfläche (Thymeleaf wird mitgeladen). */
@WebMvcTest(TaskPageController.class)
class TaskPageControllerTests {

    @Autowired
    private MockMvc mvc;

    @MockitoBean
    private TaskService service;

    @Test
    void startseiteListetAufgaben() throws Exception {
        Task task = new Task("Steuererklärung");
        ReflectionTestUtils.setField(task, "id", 1L);
        when(service.findAll()).thenReturn(List.of(task));

        mvc.perform(get("/"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Steuererklärung")))
                .andExpect(content().string(containsString("/tasks/1/done")));
    }

    @Test
    void formularLegtAufgabeAnUndLeitetUm() throws Exception {
        mvc.perform(post("/tasks").param("title", "Neu"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/"));

        verify(service).create(any(TaskRequest.class));
    }

    @Test
    void formularOhneTitelZeigtFehler() throws Exception {
        mvc.perform(post("/tasks").param("title", ""))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Titel darf nicht leer sein")));

        verify(service, never()).create(any(TaskRequest.class));
    }

    @Test
    void erledigtButtonMarkiertAufgabe() throws Exception {
        mvc.perform(post("/tasks/1/done"))
                .andExpect(redirectedUrl("/"));

        verify(service).markDone(1L);
    }
}
