package com.zorvyn.assignment.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import java.util.Map;

import com.zorvyn.assignment.entity.User;
import com.zorvyn.assignment.service.DashboardService;

@RestController
@RequestMapping("/dashboard")
public class DashboardController {

    @Autowired
    private DashboardService dashboardService;

    // The summary endpoint provides an overview of the user's financial data, including total income, total expenses, and net balance.
    @GetMapping("/summary")
    public Map<String, Object> getSummary() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        User authenticatedUser = (User) auth.getPrincipal();
        return dashboardService.summary(authenticatedUser);
    }

    // The analytics endpoint offers insights into the user's financial records, such as categorization of expenses, trends over time, and distribution of income vs. expenses.
    @GetMapping("/analytics")
    public Map<String, Object> getAnalytics() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        User authenticatedUser = (User) auth.getPrincipal();
        return dashboardService.analytics(authenticatedUser);
    }

    @GetMapping("/trends")
    public Map<String, Double> getTrends() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        User authenticatedUser = (User) auth.getPrincipal();
        return dashboardService.trends(authenticatedUser);
    }

    @GetMapping("/category-wise")
    public Map<String, Double> getCategoryWise() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        User authenticatedUser = (User) auth.getPrincipal();
        return dashboardService.categoryWise(authenticatedUser);
    }
}
