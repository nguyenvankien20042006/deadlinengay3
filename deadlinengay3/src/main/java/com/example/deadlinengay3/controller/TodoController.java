package com.example.deadlinengay3.controller;

import com.example.deadlinengay3.entity.Todo;
import com.example.deadlinengay3.entity.TodoPriority;
import com.example.deadlinengay3.entity.TodoStatus;
import com.example.deadlinengay3.repository.TodoRepository;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class TodoController {

    private final TodoRepository todoRepository;

    public TodoController(TodoRepository todoRepository) {
        this.todoRepository = todoRepository;
    }

    @ModelAttribute("statuses")
    public TodoStatus[] statuses() {
        return TodoStatus.values();
    }

    @ModelAttribute("priorities")
    public TodoPriority[] priorities() {
        return TodoPriority.values();
    }

    @GetMapping("/todos")
    public String listTodos(Model model, HttpSession session) {
        if (session.getAttribute("ownerName") == null) {
            return "redirect:/welcome";
        }
        model.addAttribute("ownerName", session.getAttribute("ownerName"));
        model.addAttribute("todos", todoRepository.findAll());
        if (!model.containsAttribute("todo")) {
            model.addAttribute("todo", new Todo());
        }
        model.addAttribute("isEdit", false);
        return "todos";
    }

    @PostMapping("/todos")
    public String saveTodo(@Valid @ModelAttribute("todo") Todo todo,
                           BindingResult bindingResult,
                           Model model,
                           HttpSession session,
                           RedirectAttributes redirectAttributes) {
        if (session.getAttribute("ownerName") == null) {
            return "redirect:/welcome";
        }
        if (bindingResult.hasErrors()) {
            model.addAttribute("ownerName", session.getAttribute("ownerName"));
            model.addAttribute("todos", todoRepository.findAll());
            model.addAttribute("isEdit", todo.getId() != null);
            return "todos";
        }
        boolean isUpdate = todo.getId() != null;
        todoRepository.save(todo);
        redirectAttributes.addFlashAttribute("message",
                isUpdate ? "todo.message.updated" : "todo.message.created");
        return "redirect:/todos";
    }

    @GetMapping("/todos/edit/{id}")
    public String editTodo(@PathVariable Long id,
                           Model model,
                           HttpSession session,
                           RedirectAttributes redirectAttributes) {
        if (session.getAttribute("ownerName") == null) {
            return "redirect:/welcome";
        }
        Todo todo = todoRepository.findById(id).orElse(null);
        if (todo == null) {
            redirectAttributes.addFlashAttribute("message", "todo.message.notFound");
            return "redirect:/todos";
        }
        model.addAttribute("ownerName", session.getAttribute("ownerName"));
        model.addAttribute("todos", todoRepository.findAll());
        model.addAttribute("todo", todo);
        model.addAttribute("isEdit", true);
        return "todos";
    }

    @PostMapping("/todos/delete/{id}")
    public String deleteTodo(@PathVariable Long id,
                             RedirectAttributes redirectAttributes,
                             HttpSession session) {
        if (session.getAttribute("ownerName") == null) {
            return "redirect:/welcome";
        }
        if (todoRepository.existsById(id)) {
            todoRepository.deleteById(id);
            redirectAttributes.addFlashAttribute("message", "todo.message.deleted");
        } else {
            redirectAttributes.addFlashAttribute("message", "todo.message.notFound");
        }
        return "redirect:/todos";
    }
}
