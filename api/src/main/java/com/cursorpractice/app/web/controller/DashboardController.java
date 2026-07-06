package com.cursorpractice.app.web.controller;

import com.cursorpractice.app.service.dashboard.DashboardService;
import com.cursorpractice.app.web.dto.DashboardDto;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class DashboardController {

    private final DashboardService dashboardService;

    public DashboardController(DashboardService dashboardService) {
        this.dashboardService = dashboardService;
    }

    @GetMapping("/")
    public String index(Model model) {
        DashboardDto dashboard = dashboardService.getDashboard();
        model.addAttribute("dashboard", dashboard);
        return "dashboard/index";
    }
}
