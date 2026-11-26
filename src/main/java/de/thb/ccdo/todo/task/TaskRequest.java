package de.thb.ccdo.todo.task;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * Eingabe für POST und PUT (JSON) sowie für das HTML-Formular.
 *
 * @param title Pflichtfeld, höchstens 200 Zeichen
 * @param done  optional; nur bei PUT ausgewertet (null = unverändert)
 */
public record TaskRequest(
        @NotBlank(message = "Titel darf nicht leer sein")
        @Size(max = Task.TITLE_MAX_LENGTH, message = "Titel darf höchstens 200 Zeichen lang sein")
        String title,
        Boolean done) {
}
