package de.thb.ccdo.todo.task;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

/** Reine Unit-Tests: kein Spring, das Repository ist ein Mockito-Mock. */
@ExtendWith(MockitoExtension.class)
class TaskServiceTests {

    @Mock
    private TaskRepository repository;

    @InjectMocks
    private TaskService service;

    @Test
    void findAllLiefertSortierteListeDesRepositories() {
        List<Task> tasks = List.of(new Task("A"), new Task("B"));
        when(repository.findAllByOrderByDoneAscCreatedAtAsc()).thenReturn(tasks);

        assertThat(service.findAll()).isEqualTo(tasks);
    }

    @Test
    void createEntferntLeerzeichenUndSpeichert() {
        when(repository.save(any(Task.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Task task = service.create(new TaskRequest("  Milch kaufen  ", null));

        assertThat(task.getTitle()).isEqualTo("Milch kaufen");
        assertThat(task.isDone()).isFalse();
    }

    @Test
    void findByIdWirftBeiUnbekannterId() {
        when(repository.findById(42L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.findById(42L))
                .isInstanceOf(TaskNotFoundException.class)
                .hasMessageContaining("42");
    }

    @Test
    void updateAendertTitelUndOptionalDone() {
        Task task = new Task("Alt");
        when(repository.findById(1L)).thenReturn(Optional.of(task));

        service.update(1L, new TaskRequest("Neu", true));

        assertThat(task.getTitle()).isEqualTo("Neu");
        assertThat(task.isDone()).isTrue();
    }

    @Test
    void updateOhneDoneLaesstStatusUnveraendert() {
        Task task = new Task("Alt");
        task.setDone(true);
        when(repository.findById(1L)).thenReturn(Optional.of(task));

        service.update(1L, new TaskRequest("Neu", null));

        assertThat(task.isDone()).isTrue();
    }

    @Test
    void markDoneSetztErledigt() {
        Task task = new Task("Steuer");
        when(repository.findById(1L)).thenReturn(Optional.of(task));

        assertThat(service.markDone(1L).isDone()).isTrue();
    }

    @Test
    void deleteLoeschtVorhandeneAufgabe() {
        Task task = new Task("Weg damit");
        when(repository.findById(1L)).thenReturn(Optional.of(task));

        service.delete(1L);

        verify(repository).delete(task);
    }
}
