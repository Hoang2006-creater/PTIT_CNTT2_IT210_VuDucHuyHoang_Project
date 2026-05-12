package com.re.project_java_web.controller.admin;

import com.re.project_java_web.model.entity.Medicine;
import com.re.project_java_web.service.Admin.MedicineService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/admin/medicines")
public class AdminMedicineController {

    @Autowired
    private MedicineService medicineService;

    @GetMapping
    public String listMedicines(Model model) {
        model.addAttribute("medicines", medicineService.getAllMedicines());
        return "admin/medicine-list";
    }

    @GetMapping("/create")
    public String showCreateForm(Model model) {
        model.addAttribute("medicine", new Medicine());
        return "admin/medicine-form";
    }

    @GetMapping("/edit/{id}")
    public String showEditForm(@PathVariable Integer id, Model model) {
        model.addAttribute("medicine", medicineService.getMedicineById(id));
        return "admin/medicine-form";
    }

    @PostMapping("/save")
    public String saveMedicine(@Valid @ModelAttribute("medicine") Medicine medicine, BindingResult bindingResult, Model model) {
        if (bindingResult.hasErrors()) {
            return "admin/medicine-form";
        }

        medicineService.saveMedicine(medicine);
        return "redirect:/admin/medicines";
    }

    @GetMapping("/delete/{id}")
    public String deleteMedicine(@PathVariable Integer id) {
        medicineService.deleteMedicine(id);
        return "redirect:/admin/medicines";
    }
}