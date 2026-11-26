package de.thb.ccdo.todo.task;

public class TaskNotFoundException extends RuntimeException {

    public TaskNotFoundException(Long id) {
        super("Aufgabe " + id + " nicht gefunden");
    }
}
