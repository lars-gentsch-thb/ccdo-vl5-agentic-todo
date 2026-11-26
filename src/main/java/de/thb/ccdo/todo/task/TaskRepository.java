package de.thb.ccdo.todo.task;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TaskRepository extends JpaRepository<Task, Long> {

    /** Offene Aufgaben zuerst, innerhalb davon die ältesten oben. */
    List<Task> findAllByOrderByDoneAscCreatedAtAsc();
}
