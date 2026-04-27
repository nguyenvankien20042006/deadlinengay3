package com.example.deadlinengay3.controller;

import jakarta.servlet.http.HttpSession;
import jakarta.validation.constraints.NotBlank;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;

@Controller
public class OwnerController {

    @GetMapping({"/", "/welcome"})
    public String showWelcome(Model model) {
        if (!model.containsAttribute("ownerForm")) {
            model.addAttribute("ownerForm", new OwnerForm());
        }
        return "welcome";
    }

    @PostMapping("/owner")
    public String saveOwner(@ModelAttribute("ownerForm") OwnerForm ownerForm,
                            BindingResult bindingResult,
                            HttpSession session) {
        ownerForm.setOwnerName(ownerForm.getOwnerName() == null ? null : ownerForm.getOwnerName().trim());
        if (ownerForm.getOwnerName() == null || ownerForm.getOwnerName().isBlank()) {
            bindingResult.rejectValue("ownerName", "owner.name.notBlank", "Owner name is required");
        }
        if (bindingResult.hasErrors()) {
            return "welcome";
        }
        session.setAttribute("ownerName", ownerForm.getOwnerName());
        return "redirect:/todos";
    }

    public static class OwnerForm {

        @NotBlank(message = "{owner.name.notBlank}")
        private String ownerName;

        public String getOwnerName() {
            return ownerName;
        }

        public void setOwnerName(String ownerName) {
            this.ownerName = ownerName;
        }
    }
}
