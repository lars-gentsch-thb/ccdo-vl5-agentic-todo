package de.thb.ccdo.todo.task;

import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;

/** HTML-Oberfläche (Thymeleaf, templates/tasks.html). */
@Controller
public class TaskPageController {

    private final TaskService service;

    public TaskPageController(TaskService service) {
        this.service = service;
    }

    @GetMapping("/")
    public String index(Model model) {
        model.addAttribute("tasks", service.findAll());
        model.addAttribute("taskRequest", new TaskRequest("", null));
        return "tasks";
    }

    @PostMapping("/tasks")
    public String create(@Valid @ModelAttribute("taskRequest") TaskRequest request,
                         BindingResult bindingResult, Model model) {
        if (bindingResult.hasErrors()) {
            model.addAttribute("tasks", service.findAll());
            return "tasks";
        }
        service.create(request);
        return "redirect:/";
    }

    @PostMapping("/tasks/{id}/done")
    public String markDone(@PathVariable Long id) {
        service.markDone(id);
        return "redirect:/";
    }
}
