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
    public String save(@ModelAttribute Requisition requisition,
                       @RequestParam(required = false) String itemName,
                       @RequestParam(required = false) Integer quantity,
                       @RequestParam(required = false) Double estimatedAmount,
                       @RequestParam(required = false) String description,
                       RedirectAttributes redirectAttributes) {
        if (requisition.getStatus() == null) {
            requisition.setStatus("DRAFT");
        }

        logger.info("Saving requisition: {} | params itemName={}, quantity={}, estimatedAmount={}, description={}", requisition, itemName, quantity, estimatedAmount, description);

        // Save requisition first so we have an ID for child items
        requisitionRepository.save(requisition);

        // If simple item fields are provided in the form, create a RequisitionItem and attach
        if (itemName != null && !itemName.isBlank()) {
            com.procurement.procurement.entity.procurement.RequisitionItem item = new com.procurement.procurement.entity.procurement.RequisitionItem();
            item.setItemName(itemName);
            item.setDescription(description);
            item.setQuantity(quantity == null ? 0 : quantity);
            item.setUnitPrice(estimatedAmount == null ? 0.0 : estimatedAmount);
            item.setRequisition(requisition);

            if (requisition.getItems() == null) {
                java.util.ArrayList<com.procurement.procurement.entity.procurement.RequisitionItem> list = new java.util.ArrayList<>();
                list.add(item);
                requisition.setItems(list);
            } else {
                requisition.getItems().add(item);
            }

            // Save requisition again to persist the item via cascade
            requisitionRepository.save(requisition);
        }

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