package lab2.demo.controller;

import lab2.demo.model.Task;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicLong;

@Controller
@RequestMapping("/tasks")
public class TaskController {

    private final List<Task> tasks = new ArrayList<>();
    private final AtomicLong idCounter = new AtomicLong(1);

    @GetMapping
    public String listTasks(Model model) {
        model.addAttribute("tasks", tasks);
        return "tasks/list";
    }

    @GetMapping("/add")
    public String showAddForm(Model model) {
        model.addAttribute("task", new Task());
        return "tasks/add";
    }

    @PostMapping("/add")
    public String addTask(@RequestParam String name,
                          @RequestParam String deadlineDate,
                          @RequestParam(required = false, defaultValue = "false") boolean completed) {
        Task task = new Task();
        task.setId(idCounter.getAndIncrement());
        task.setName(name);
        task.setDeadlineDate(deadlineDate);
        task.setCompleted(completed);
        tasks.add(task);
        return "redirect:/tasks";
    }

    @GetMapping("/{id}")
    public String viewTask(@PathVariable Long id, Model model) {
        Task task = tasks.stream()
                .filter(t -> t.getId().equals(id))
                .findFirst()
                .orElse(null);
        model.addAttribute("task", task);
        return "tasks/view";
    }

    @GetMapping("/{id}/edit")
    public String showEditForm(@PathVariable Long id, Model model) {
        Task task = tasks.stream()
                .filter(t -> t.getId().equals(id))
                .findFirst()
                .orElse(null);
        model.addAttribute("task", task);
        return "tasks/edit";
    }

    @PostMapping("/{id}/edit")
    public String editTask(@PathVariable Long id,
                           @RequestParam String name,
                           @RequestParam String deadlineDate,
                           @RequestParam(required = false, defaultValue = "false") boolean completed) {
        tasks.stream()
                .filter(t -> t.getId().equals(id))
                .findFirst()
                .ifPresent(existingTask -> {
                    existingTask.setName(name);
                    existingTask.setDeadlineDate(deadlineDate);
                    existingTask.setCompleted(completed);
                });
        return "redirect:/tasks/" + id;
    }

    @PostMapping("/{id}/delete")
    public String deleteTask(@PathVariable Long id) {
        tasks.removeIf(t -> t.getId().equals(id));
        return "redirect:/tasks";
    }
}