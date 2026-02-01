package ru.nabiev.SpringBootWebSecurity.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import ru.nabiev.SpringBootWebSecurity.entity.Part;
import ru.nabiev.SpringBootWebSecurity.service.PartService;

import java.util.List;

@Controller
public class CalcController {

    private final PartService partService;

    public CalcController(PartService partService) {
        this.partService = partService;
    }

    @GetMapping("/calc")
    public String showCalcForm(Model model) {
        model.addAttribute("parts", partService.findAll());
        return "calc";
    }

    @PostMapping("/calc")
    public String calculate(
            @RequestParam("partId") Long partId,
            @RequestParam("quantity") int quantity,
            @RequestParam("discountPercent") int discountPercent,
            Model model) {
        List<Part> parts = partService.findAll();
        model.addAttribute("parts", parts);

        Part selected = parts.stream()
                .filter(p -> p.getId() == partId)
                .findFirst()
                .orElse(null);

        if (selected == null) {
            model.addAttribute("error", "Выберите корректную запчасть.");
            return "calc";
        }
        if (quantity <= 0) {
            model.addAttribute("error", "Количество должно быть больше 0.");
            return "calc";
        }
        if (discountPercent < 0 || discountPercent > 100) {
            model.addAttribute("error", "Скидка должна быть от 0 до 100.");
            return "calc";
        }

        double total = selected.getPrice() * (double) quantity;
        double discount = total * (discountPercent / 100.0);
        double finalPrice = total - discount;

        model.addAttribute("selectedPart", selected);
        model.addAttribute("quantity", quantity);
        model.addAttribute("discountPercent", discountPercent);
        model.addAttribute("total", total);
        model.addAttribute("finalPrice", finalPrice);
        return "calc";
    }
}
