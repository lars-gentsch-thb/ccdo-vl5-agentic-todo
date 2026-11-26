package de.thb.ccdo.todo.task;

import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Fachlogik rund um Aufgaben. Controller rufen nur diese Klasse auf, nie das Repository direkt. */
@Service
@Transactional
public class TaskService {

    private final TaskRepository repository;

    public TaskService(TaskRepository repository) {
        this.repository = repository;
    }

    @Transactional(readOnly = true)
    public List<Task> findAll() {
        return repository.findAllByOrderByDoneAscCreatedAtAsc();
    }

    @Transactional(readOnly = true)
    public Task findById(Long id) {
        return repository.findById(id).orElseThrow(() -> new TaskNotFoundException(id));
    }

    public Task create(TaskRequest request) {
        return repository.save(new Task(request.title().strip()));
    }

    public Task update(Long id, TaskRequest request) {
        Task task = findById(id);
        task.setTitle(request.title().strip());
        if (request.done() != null) {
            task.setDone(request.done());
        }
        return task;
    }

    public Task markDone(Long id) {
        Task task = findById(id);
        task.setDone(true);
        return task;
    }

    public void delete(Long id) {
        repository.delete(findById(id));
    }
}
