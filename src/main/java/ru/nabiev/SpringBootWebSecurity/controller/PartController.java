package ru.nabiev.SpringBootWebSecurity.controller;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.ModelAndView;
import ru.nabiev.SpringBootWebSecurity.entity.Part;
import ru.nabiev.SpringBootWebSecurity.service.PartService;
import jakarta.validation.Valid;
import org.springframework.validation.BindingResult;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import ru.nabiev.SpringBootWebSecurity.entity.User;
import ru.nabiev.SpringBootWebSecurity.service.UserService;
import java.util.Optional;

@Slf4j
@Controller
public class PartController {

    private final PartService partService;
    private final UserService userService;

    public PartController(PartService partService, UserService userService) {
        this.partService = partService;
        this.userService = userService;
    }

    @GetMapping("/parts/list")
    public ModelAndView getAllParts() {
        log.info("/list -> connection");
        ModelAndView mav = new ModelAndView("list-parts");
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (isAdmin(auth)) {
            mav.addObject("parts", partService.findAll());
        } else {
            mav.addObject("parts", partService.findAllByOwnerEmail(auth.getName()));
        }
        return mav;
    }

    @GetMapping("/parts/add")
    public ModelAndView addPartForm() {
        ModelAndView mav = new ModelAndView("add-part-form");
        Part part = new Part();
        mav.addObject("part", part);
        return mav;
    }

    @PostMapping("/parts/save")
    public String savePart(@Valid @ModelAttribute Part part, BindingResult result) {
        if (result.hasErrors()) {
            return "add-part-form";
        }
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        boolean isAdmin = isAdmin(auth);
        if (part.getId() != 0) {
            Part existing = partService.findById(part.getId()).orElse(null);
            if (existing == null) {
                return "redirect:/parts/list";
            }
            if (!isAdmin && (existing.getOwner() == null
                    || !existing.getOwner().getEmail().equals(auth.getName()))) {
                return "redirect:/access-denied";
            }
            part.setOwner(existing.getOwner());
        } else {
            User owner = userService.findUserByEmail(auth.getName());
            part.setOwner(owner);
        }
        partService.save(part);
        return "redirect:/parts/list";
    }

    @GetMapping("/parts/edit")
    public ModelAndView showUpdateForm(@RequestParam Long partId) {
        ModelAndView mav = new ModelAndView("add-part-form");
        Optional<Part> optionalPart = partService.findById(partId);
        Part part = new Part();
        if (optionalPart.isPresent()) {
            Authentication auth = SecurityContextHolder.getContext().getAuthentication();
            Part existing = optionalPart.get();
            if (!isAdmin(auth) && (existing.getOwner() == null
                    || !existing.getOwner().getEmail().equals(auth.getName()))) {
                return new ModelAndView("redirect:/access-denied");
            }
            part = existing;
        }
        mav.addObject("part", part);
        return mav;
    }

    @GetMapping("/parts/delete")
    public String deletePart(@RequestParam Long partId) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        Part existing = partService.findById(partId).orElse(null);
        if (existing == null) {
            return "redirect:/parts/list";
        }
        if (!isAdmin(auth) && (existing.getOwner() == null
                || !existing.getOwner().getEmail().equals(auth.getName()))) {
            return "redirect:/access-denied";
        }
        partService.deleteById(partId);
        return "redirect:/parts/list";
    }

    private boolean isAdmin(Authentication auth) {
        return auth != null && auth.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN"));
    }
}
