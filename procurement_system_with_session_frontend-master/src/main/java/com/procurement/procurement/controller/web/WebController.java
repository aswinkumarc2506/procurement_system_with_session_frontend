package com.procurement.procurement.controller.web;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class WebController {

    @GetMapping("/login")
    public String login() {
        return "login";
    }

    @GetMapping("/dashboard")
    public String dashboard() {
        return "dashboard";
    }

    // The detailed pages (vendor, requisition, purchase-order, approval)
    // are served by their dedicated controllers (e.g. VendorController,
    // RequisitionController, PurchaseOrderController, ApprovalController).
    // Keep only high-level routes here (login/dashboard) to avoid
    // ambiguous mappings when both this controller and module controllers
    // expose the same paths.
}