package ru.nabiev.SpringBootWebSecurity.controller;

import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.ModelAndView;
import ru.nabiev.SpringBootWebSecurity.entity.Part;
import ru.nabiev.SpringBootWebSecurity.entity.PartDetail;
import ru.nabiev.SpringBootWebSecurity.service.PartDetailService;
import ru.nabiev.SpringBootWebSecurity.service.PartService;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import ru.nabiev.SpringBootWebSecurity.entity.User;
import ru.nabiev.SpringBootWebSecurity.service.UserService;

import java.util.Optional;

@Slf4j
@Controller
public class PartDetailController {

    private final PartDetailService partDetailService;
    private final PartService partService;
    private final UserService userService;

    public PartDetailController(PartDetailService partDetailService,
                                PartService partService,
                                UserService userService) {
        this.partDetailService = partDetailService;
        this.partService = partService;
        this.userService = userService;
    }

    @GetMapping("/details/list")
    public ModelAndView getAllDetails() {
        log.info("/details/list -> connection");
        ModelAndView mav = new ModelAndView("list-part-details");
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (isAdmin(auth)) {
            mav.addObject("details", partDetailService.findAll());
        } else {
            mav.addObject("details", partDetailService.findAllByOwnerEmail(auth.getName()));
        }
        return mav;
    }

    @GetMapping("/details/add")
    public String addDetailForm(Model model) {
        model.addAttribute("detail", new PartDetail());
        model.addAttribute("parts", getAvailableParts());
        return "add-part-detail-form";
    }

    @PostMapping("/details/save")
    public String saveDetail(@Valid @ModelAttribute("detail") PartDetail detail,
                             BindingResult result,
                             @RequestParam("partId") Long partId,
                             Model model) {
        if (result.hasErrors()) {
            model.addAttribute("parts", getAvailableParts());
            return "add-part-detail-form";
        }
        Optional<Part> part = partService.findById(partId);
        if (part.isEmpty()) {
            result.reject("part", "Выберите корректную деталь.");
            model.addAttribute("parts", getAvailableParts());
            return "add-part-detail-form";
        }
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        boolean isAdmin = isAdmin(auth);
        if (!isAdmin) {
            Part selected = part.get();
            if (selected.getOwner() == null || !selected.getOwner().getEmail().equals(auth.getName())) {
                return "redirect:/access-denied";
            }
        }
        if (detail.getId() != null) {
            PartDetail existing = partDetailService.findById(detail.getId()).orElse(null);
            if (existing == null) {
                return "redirect:/details/list";
            }
            if (!isAdmin && (existing.getOwner() == null
                    || !existing.getOwner().getEmail().equals(auth.getName()))) {
                return "redirect:/access-denied";
            }
            detail.setOwner(existing.getOwner());
        } else {
            User owner = userService.findUserByEmail(auth.getName());
            detail.setOwner(owner);
        }
        detail.setPart(part.get());
        partDetailService.save(detail);
        return "redirect:/details/list";
    }

    @GetMapping("/details/edit")
    public String showUpdateForm(@RequestParam Long detailId, Model model) {
        Optional<PartDetail> optionalDetail = partDetailService.findById(detailId);
        if (optionalDetail.isPresent()) {
            Authentication auth = SecurityContextHolder.getContext().getAuthentication();
            PartDetail existing = optionalDetail.get();
            if (!isAdmin(auth) && (existing.getOwner() == null
                    || !existing.getOwner().getEmail().equals(auth.getName()))) {
                return "redirect:/access-denied";
            }
            model.addAttribute("detail", existing);
        } else {
            model.addAttribute("detail", new PartDetail());
        }
        model.addAttribute("parts", getAvailableParts());
        return "add-part-detail-form";
    }

    @GetMapping("/details/delete")
    public String deleteDetail(@RequestParam Long detailId) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        PartDetail existing = partDetailService.findById(detailId).orElse(null);
        if (existing == null) {
            return "redirect:/details/list";
        }
        if (!isAdmin(auth) && (existing.getOwner() == null
                || !existing.getOwner().getEmail().equals(auth.getName()))) {
            return "redirect:/access-denied";
        }
        partDetailService.deleteById(detailId);
        return "redirect:/details/list";
    }

    private boolean isAdmin(Authentication auth) {
        return auth != null && auth.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN"));
    }

    private java.util.List<Part> getAvailableParts() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (isAdmin(auth)) {
            return partService.findAll();
        }
        return partService.findAllByOwnerEmail(auth.getName());
    }
}
