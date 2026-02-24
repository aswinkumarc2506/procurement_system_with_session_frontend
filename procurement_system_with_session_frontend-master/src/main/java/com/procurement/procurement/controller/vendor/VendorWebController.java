package com.procurement.procurement.controller.vendor;

import com.procurement.procurement.entity.vendor.Vendor;
import com.procurement.procurement.repository.vendor.VendorRepository;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;
import java.util.Optional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Controller
public class VendorWebController {

    private final VendorRepository vendorRepository;
    private final Logger logger = LoggerFactory.getLogger(VendorWebController.class);

    public VendorWebController(VendorRepository vendorRepository) {
        this.vendorRepository = vendorRepository;
    }

    @GetMapping("/vendor")
    public String list(Model model) {
        List<Vendor> vendors = vendorRepository.findAll();
        model.addAttribute("vendors", vendors);
        model.addAttribute("vendorCount", vendors.size());
        return "vendor";
    }

    @GetMapping("/vendor/create")
    public String createForm(Model model) {
        model.addAttribute("vendor", new Vendor());
        model.addAttribute("isEdit", false);
        return "vendor-form";
    }

    @GetMapping("/vendor/edit/{id}")
    public String editForm(@PathVariable Long id, Model model, RedirectAttributes redirectAttributes) {
        Optional<Vendor> v = vendorRepository.findById(id);
        if (v.isEmpty()) {
            redirectAttributes.addFlashAttribute("error", "Vendor not found");
            return "redirect:/vendor";
        }
        model.addAttribute("vendor", v.get());
        model.addAttribute("isEdit", true);
        return "vendor-form";
    }

    @PostMapping("/vendor/save")
    public String save(@ModelAttribute Vendor vendor, RedirectAttributes redirectAttributes) {
        if (vendor.getStatus() == null) vendor.setStatus("ACTIVE");
        logger.info("Saving vendor: {}", vendor);
        vendorRepository.save(vendor);
        redirectAttributes.addFlashAttribute("message", "Vendor saved successfully");
        return "redirect:/vendor";
    }

    @GetMapping("/vendor/delete/{id}")
    public String delete(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        if (vendorRepository.existsById(id)) {
            vendorRepository.deleteById(id);
            redirectAttributes.addFlashAttribute("message", "Vendor deleted successfully");
        }
        return "redirect:/vendor";
    }
}
