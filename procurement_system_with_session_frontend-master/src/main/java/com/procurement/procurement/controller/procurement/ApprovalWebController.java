package com.procurement.procurement.controller.procurement;

import com.procurement.procurement.entity.procurement.Approval;
import com.procurement.procurement.entity.procurement.PurchaseOrder;
import com.procurement.procurement.entity.procurement.Requisition;
import com.procurement.procurement.entity.user.User;
import com.procurement.procurement.repository.procurement.ApprovalRepository;
import com.procurement.procurement.repository.procurement.PurchaseOrderRepository;
import com.procurement.procurement.repository.procurement.RequisitionRepository;
import com.procurement.procurement.repository.user.UserRepository;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Controller
public class ApprovalWebController {

    private final ApprovalRepository approvalRepository;
    private final PurchaseOrderRepository purchaseOrderRepository;
    private final RequisitionRepository requisitionRepository;
    private final UserRepository userRepository;
    private final Logger logger = LoggerFactory.getLogger(ApprovalWebController.class);

    public ApprovalWebController(ApprovalRepository approvalRepository,
                                 PurchaseOrderRepository purchaseOrderRepository,
                                 RequisitionRepository requisitionRepository,
                                 UserRepository userRepository) {
        this.approvalRepository = approvalRepository;
        this.purchaseOrderRepository = purchaseOrderRepository;
        this.requisitionRepository = requisitionRepository;
        this.userRepository = userRepository;
    }

    @GetMapping("/approval")
    public String list(Model model) {
        List<Approval> approvals = approvalRepository.findAll();
        long pending = approvals.stream().filter(a -> "PENDING".equalsIgnoreCase(a.getStatus())).count();
        long requisitions = approvals.stream().filter(a -> a.getRequisition() != null).count();
        long purchaseOrders = approvals.stream().filter(a -> a.getPurchaseOrder() != null).count();

        model.addAttribute("approvals", approvals);
        model.addAttribute("pendingCount", pending);
        model.addAttribute("requisitionCount", requisitions);
        model.addAttribute("purchaseOrderCount", purchaseOrders);

        return "approval";
    }

    @GetMapping("/approval/decision/{id}")
    public String decision(@PathVariable Long id, Model model, RedirectAttributes redirectAttributes) {
        Optional<Approval> opt = approvalRepository.findById(id);
        if (opt.isEmpty()) {
            redirectAttributes.addFlashAttribute("error", "Approval not found");
            return "redirect:/approval";
        }

        Approval approval = opt.get();
        model.addAttribute("approval", approval);
        model.addAttribute("purchaseOrder", approval.getPurchaseOrder());
        model.addAttribute("requisition", approval.getRequisition());
        model.addAttribute("approver", approval.getApprover());

        return "approval-decision";
    }

    @PostMapping("/approval/save")
    public String save(@ModelAttribute Approval approval, RedirectAttributes redirectAttributes) {
        if (approval.getStatus() == null) {
            approval.setStatus("PENDING");
        }
        if ("APPROVED".equalsIgnoreCase(approval.getStatus()) || "REJECTED".equalsIgnoreCase(approval.getStatus())) {
            approval.setApprovedAt(LocalDateTime.now());
            // Update linked purchase order status if present
            if (approval.getPurchaseOrder() != null) {
                PurchaseOrder po = approval.getPurchaseOrder();
                po.setStatus(approval.getStatus());
                po.setUpdatedAt(LocalDateTime.now());
                purchaseOrderRepository.save(po);
            }
            // Update linked requisition status if present
            if (approval.getRequisition() != null) {
                Requisition req = approval.getRequisition();
                req.setStatus(approval.getStatus());
                req.setUpdatedAt(LocalDateTime.now());
                requisitionRepository.save(req);
            }
        }

        logger.info("Saving Approval: id={}, status={}, poId={}, reqId={}", 
                    approval.getId(), approval.getStatus(),
                    approval.getPurchaseOrder() != null ? approval.getPurchaseOrder().getId() : null,
                    approval.getRequisition() != null ? approval.getRequisition().getId() : null);

        approvalRepository.save(approval);
        redirectAttributes.addFlashAttribute("message", "Approval saved");
        return "redirect:/approval";
    }

    // Create approval from PO
    @PostMapping("/approval/create-for-po/{poId}")
    public String createForPO(@PathVariable Long poId, 
                              @RequestParam(required = false) Long approverId,
                              RedirectAttributes redirectAttributes) {
        Optional<PurchaseOrder> poOpt = purchaseOrderRepository.findById(poId);
        if (poOpt.isEmpty()) {
            redirectAttributes.addFlashAttribute("error", "Purchase Order not found");
            return "redirect:/approval";
        }

        Approval approval = new Approval();
        approval.setPurchaseOrder(poOpt.get());
        approval.setStatus("PENDING");
        
        if (approverId != null) {
            Optional<User> approverOpt = userRepository.findById(approverId);
            approverOpt.ifPresent(approval::setApprover);
        }

        approvalRepository.save(approval);
        redirectAttributes.addFlashAttribute("message", "Approval created for Purchase Order");
        return "redirect:/approval";
    }

    // Approve PO directly
    @PostMapping("/approval/approve-po/{poId}")
    public String approvePO(@PathVariable Long poId,
                            @RequestParam(required = false) Long approverId,
                            @RequestParam(required = false) String comments,
                            RedirectAttributes redirectAttributes) {
        Optional<PurchaseOrder> poOpt = purchaseOrderRepository.findById(poId);
        if (poOpt.isEmpty()) {
            redirectAttributes.addFlashAttribute("error", "Purchase Order not found");
            return "redirect:/purchase-order";
        }

        Approval approval = new Approval();
        approval.setPurchaseOrder(poOpt.get());
        approval.setStatus("APPROVED");
        approval.setComments(comments);
        approval.setApprovedAt(LocalDateTime.now());

        if (approverId != null) {
            Optional<User> approverOpt = userRepository.findById(approverId);
            approverOpt.ifPresent(approval::setApprover);
        }

        // Update PO status
        PurchaseOrder po = poOpt.get();
        po.setStatus("APPROVED");
        po.setUpdatedAt(LocalDateTime.now());
        purchaseOrderRepository.save(po);

        approvalRepository.save(approval);
        redirectAttributes.addFlashAttribute("message", "Purchase Order approved");
        return "redirect:/purchase-order";
    }

    // Reject PO directly
    @PostMapping("/approval/reject-po/{poId}")
    public String rejectPO(@PathVariable Long poId,
                           @RequestParam(required = false) Long approverId,
                           @RequestParam(required = false) String comments,
                           RedirectAttributes redirectAttributes) {
        Optional<PurchaseOrder> poOpt = purchaseOrderRepository.findById(poId);
        if (poOpt.isEmpty()) {
            redirectAttributes.addFlashAttribute("error", "Purchase Order not found");
            return "redirect:/purchase-order";
        }

        Approval approval = new Approval();
        approval.setPurchaseOrder(poOpt.get());
        approval.setStatus("REJECTED");
        approval.setComments(comments);
        approval.setApprovedAt(LocalDateTime.now());

        if (approverId != null) {
            Optional<User> approverOpt = userRepository.findById(approverId);
            approverOpt.ifPresent(approval::setApprover);
        }

        // Update PO status
        PurchaseOrder po = poOpt.get();
        po.setStatus("REJECTED");
        po.setUpdatedAt(LocalDateTime.now());
        purchaseOrderRepository.save(po);

        approvalRepository.save(approval);
        redirectAttributes.addFlashAttribute("message", "Purchase Order rejected");
        return "redirect:/purchase-order";
    }

    @GetMapping("/approval/delete/{id}")
    public String delete(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        if (approvalRepository.existsById(id)) {
            approvalRepository.deleteById(id);
            redirectAttributes.addFlashAttribute("message", "Approval deleted");
        }
        return "redirect:/approval";
    }
}
