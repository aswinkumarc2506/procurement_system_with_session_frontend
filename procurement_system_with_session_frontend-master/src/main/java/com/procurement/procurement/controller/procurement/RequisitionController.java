package com.procurement.procurement.controller.procurement;

import com.procurement.procurement.entity.procurement.Requisition;
import com.procurement.procurement.repository.procurement.RequisitionRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.List;
import java.util.Optional;

@Controller
public class RequisitionController {

    private final RequisitionRepository requisitionRepository;
    private final Logger logger = LoggerFactory.getLogger(RequisitionController.class);

    public RequisitionController(RequisitionRepository requisitionRepository) {
        this.requisitionRepository = requisitionRepository;
    }

    // Web MVC Endpoints
    @GetMapping("/requisition")
    public String list(Model model) {
        List<Requisition> requisitions = requisitionRepository.findAll();
        model.addAttribute("requisitions", requisitions);
        model.addAttribute("requisitionCount", requisitions.size());
        return "requisition";
    }

    @GetMapping("/requisition/create")
    public String createForm(Model model) {
        model.addAttribute("requisition", new Requisition());
        model.addAttribute("isEdit", false);
        return "requisition-form";
    }

    @GetMapping("/requisition/edit/{id}")
    public String editForm(@PathVariable Long id, Model model) {
        Optional<Requisition> req = requisitionRepository.findById(id);
        if (req.isEmpty()) {
            return "redirect:/requisition";
        }
        model.addAttribute("requisition", req.get());
        model.addAttribute("isEdit", true);
        return "requisition-form";
    }

    @PostMapping("/requisition/save")
    public String save(@ModelAttribute Requisition requisition, RedirectAttributes redirectAttributes) {
        if (requisition.getStatus() == null) {
            requisition.setStatus("DRAFT");
        }
        logger.info("Saving requisition: id={}, itemName={}, quantity={}, estimatedAmount={}, priority={}, status={}", 
                    requisition.getId(), requisition.getItemName(), requisition.getQuantity(), 
                    requisition.getEstimatedAmount(), requisition.getPriority(), requisition.getStatus());
        
        requisitionRepository.save(requisition);
        redirectAttributes.addFlashAttribute("message", "Requisition saved successfully");
        return "redirect:/requisition";
    }

    @GetMapping("/requisition/delete/{id}")
    public String delete(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        if (requisitionRepository.existsById(id)) {
            requisitionRepository.deleteById(id);
            redirectAttributes.addFlashAttribute("message", "Requisition deleted successfully");
        }
        return "redirect:/requisition";
    }

    // REST API Endpoints
    @PostMapping("/api/procurement/requisition")
    @ResponseBody
    public ResponseEntity<Requisition> createApi(@RequestBody Requisition requisition) {
        requisition.setStatus("PENDING_APPROVAL");
        return ResponseEntity.ok(requisitionRepository.save(requisition));
    }

    @GetMapping("/api/procurement/requisition")
    @ResponseBody
    public ResponseEntity<List<Requisition>> getAllApi() {
        return ResponseEntity.ok(requisitionRepository.findAll());
    }

    @PatchMapping("/api/procurement/requisition/{id}")
    @ResponseBody
    public ResponseEntity<String> updateStatusApi(@PathVariable Long id,
                                                   @RequestParam String status) {
        Optional<Requisition> reqOpt = requisitionRepository.findById(id);
        if (reqOpt.isEmpty()) {
            return ResponseEntity.badRequest().body("Requisition not found");
        }

        Requisition requisition = reqOpt.get();
        requisition.setStatus(status);
        requisitionRepository.save(requisition);

        return ResponseEntity.ok("Requisition status updated to " + status);
    }
}