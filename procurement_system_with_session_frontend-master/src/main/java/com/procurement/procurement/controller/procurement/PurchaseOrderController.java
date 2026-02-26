package com.procurement.procurement.controller.procurement;

import com.procurement.procurement.entity.procurement.PurchaseOrder;
import com.procurement.procurement.entity.procurement.PurchaseOrderItem;
import com.procurement.procurement.repository.procurement.PurchaseOrderRepository;
import com.procurement.procurement.repository.procurement.PurchaseOrderItemRepository;
import com.procurement.procurement.repository.vendor.VendorRepository;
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
public class PurchaseOrderController {

    private final PurchaseOrderRepository purchaseOrderRepository;
    private final PurchaseOrderItemRepository purchaseOrderItemRepository;
    private final VendorRepository vendorRepository;

    public PurchaseOrderController(PurchaseOrderRepository purchaseOrderRepository,
                                   PurchaseOrderItemRepository purchaseOrderItemRepository,
                                   VendorRepository vendorRepository) {
        this.purchaseOrderRepository = purchaseOrderRepository;
        this.purchaseOrderItemRepository = purchaseOrderItemRepository;
        this.vendorRepository = vendorRepository;
    }
    private final Logger logger = LoggerFactory.getLogger(PurchaseOrderController.class);

    // Web MVC Endpoints
    @GetMapping("/purchase-order")
    public String list(Model model) {
        List<PurchaseOrder> purchaseOrders = purchaseOrderRepository.findAll();
        model.addAttribute("purchaseOrders", purchaseOrders);
        model.addAttribute("purchaseOrderCount", purchaseOrders.size());
        return "purchase-order";
    }

    @GetMapping("/purchase-order/create")
    public String createForm(Model model) {
        model.addAttribute("purchaseOrder", new PurchaseOrder());
        model.addAttribute("vendors", vendorRepository.findAll());
        model.addAttribute("isEdit", false);
        return "purchase-order-form";
    }

    @GetMapping("/purchase-order/edit/{id}")
    public String editForm(@PathVariable Long id, Model model) {
        Optional<PurchaseOrder> po = purchaseOrderRepository.findById(id);
        if (po.isEmpty()) {
            return "redirect:/purchase-order";
        }
        model.addAttribute("purchaseOrder", po.get());
        model.addAttribute("vendors", vendorRepository.findAll());
        model.addAttribute("isEdit", true);
        return "purchase-order-form";
    }

    @PostMapping("/purchase-order/save")
    public String save(@ModelAttribute PurchaseOrder purchaseOrder, RedirectAttributes redirectAttributes) {
        if (purchaseOrder.getStatus() == null) {
            purchaseOrder.setStatus("PENDING");
        }
        
        // If vendor was bound by id (vendor.id), resolve the actual Vendor entity
        if (purchaseOrder.getVendor() != null && purchaseOrder.getVendor().getId() != null) {
            vendorRepository.findById(purchaseOrder.getVendor().getId()).ifPresent(purchaseOrder::setVendor);
        }
        
        // Set timestamps
        if (purchaseOrder.getId() == null) {
            purchaseOrder.setCreatedAt(java.time.LocalDateTime.now());
        }
        purchaseOrder.setUpdatedAt(java.time.LocalDateTime.now());
        
        logger.info("Saving PurchaseOrder: poNumber={}, vendorId={}, totalAmount={}, status={}", 
                    purchaseOrder.getPoNumber(), 
                    purchaseOrder.getVendor() != null ? purchaseOrder.getVendor().getId() : null,
                    purchaseOrder.getTotalAmount(), 
                    purchaseOrder.getStatus());
        
        purchaseOrderRepository.save(purchaseOrder);
        redirectAttributes.addFlashAttribute("message", "Purchase Order saved successfully");
        return "redirect:/purchase-order";
    }

    @GetMapping("/purchase-order/delete/{id}")
    public String delete(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        if (purchaseOrderRepository.existsById(id)) {
            purchaseOrderRepository.deleteById(id);
            redirectAttributes.addFlashAttribute("message", "Purchase Order deleted successfully");
        }
        return "redirect:/purchase-order";
    }

    // REST API Endpoints
    @PostMapping("/api/procurement/purchase-order/create")
    @ResponseBody
    public ResponseEntity<PurchaseOrder> createPurchaseOrder(@RequestBody PurchaseOrder purchaseOrder) {
        // Save purchase order first
        PurchaseOrder po = purchaseOrderRepository.save(purchaseOrder);

        // Save items if present
        if (po.getItems() != null) {
            for (PurchaseOrderItem item : po.getItems()) {
                item.setPurchaseOrder(po);
                purchaseOrderItemRepository.save(item);
            }
        }

        return ResponseEntity.ok(po);
    }

    // ===================== Get all Purchase Orders =====================
    @GetMapping("/api/procurement/purchase-order/all")
    @ResponseBody
    public ResponseEntity<List<PurchaseOrder>> getAllPurchaseOrders() {
        List<PurchaseOrder> orders = purchaseOrderRepository.findAll();
        return ResponseEntity.ok(orders);
    }

    // ===================== Get Purchase Order by ID =====================
    @GetMapping("/api/procurement/purchase-order/{id}")
    @ResponseBody
    public ResponseEntity<?> getPurchaseOrderById(@PathVariable Long id) {
        Optional<PurchaseOrder> poOpt = purchaseOrderRepository.findById(id);
        if (poOpt.isEmpty()) {
            return ResponseEntity.badRequest().body("Purchase Order not found");
        }
        return ResponseEntity.ok(poOpt.get());
    }

    // ===================== Update Purchase Order Status =====================
    @PatchMapping("/api/procurement/purchase-order/update-status/{id}")
    @ResponseBody
    public ResponseEntity<String> updateStatus(@PathVariable Long id,
                                               @RequestParam String status) {
        Optional<PurchaseOrder> poOpt = purchaseOrderRepository.findById(id);
        if (poOpt.isEmpty()) {
            return ResponseEntity.badRequest().body("Purchase Order not found");
        }

        PurchaseOrder po = poOpt.get();
        po.setStatus(status);
        purchaseOrderRepository.save(po);

        return ResponseEntity.ok("Purchase Order status updated to " + status);
    }
}
