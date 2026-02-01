package ru.nabiev.SpringBootWebSecurity.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import ru.nabiev.SpringBootWebSecurity.service.UserService;

import java.util.List;

@Controller
public class AdminController {

    private final UserService userService;

    public AdminController(UserService userService) {
        this.userService = userService;
    }

    @PostMapping("/admin/users/{id}/roles")
    public String updateUserRoles(@PathVariable("id") Long userId,
                                  @RequestParam("roles") List<String> roles,
                                  RedirectAttributes redirectAttributes) {
        userService.updateUserRoles(userId, roles);
        redirectAttributes.addFlashAttribute("roleUpdateSuccess", true);
        return "redirect:/users";
    }
}
