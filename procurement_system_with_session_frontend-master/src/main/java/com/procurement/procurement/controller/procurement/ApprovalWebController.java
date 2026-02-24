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

@Controller
public class ApprovalWebController {

    private final ApprovalRepository approvalRepository;
    private final PurchaseOrderRepository purchaseOrderRepository;
    private final RequisitionRepository requisitionRepository;
    private final UserRepository userRepository;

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
            PurchaseOrder po = approval.getPurchaseOrder();
            if (po != null) {
                po.setStatus(approval.getStatus());
                purchaseOrderRepository.save(po);
            }
        }

        approvalRepository.save(approval);
        redirectAttributes.addFlashAttribute("message", "Approval saved");
        return "redirect:/approval";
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
