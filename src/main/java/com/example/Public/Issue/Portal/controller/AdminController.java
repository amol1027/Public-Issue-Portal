package com.example.Public.Issue.Portal.controller;

import com.example.Public.Issue.Portal.dto.IssueUpdateDTO;
import com.example.Public.Issue.Portal.model.Issue;
import com.example.Public.Issue.Portal.model.IssuePriority;
import com.example.Public.Issue.Portal.model.IssueStatus;
import com.example.Public.Issue.Portal.service.IssueService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;
import java.util.Optional;

@Controller
@RequestMapping("/admin")
public class AdminController {

    private final IssueService issueService;

    public AdminController(IssueService issueService) {
        this.issueService = issueService;
    }

    // === GET /admin/dashboard ===
    @GetMapping("/dashboard")
    public String adminDashboard(Model model) {
        model.addAttribute("totalIssues", issueService.countAll());
        model.addAttribute("openIssues", issueService.countOpen());
        model.addAttribute("inProgressIssues", issueService.countInProgress());
        model.addAttribute("resolvedIssues", issueService.countResolved());
        List<Issue> recentIssues = issueService.getAllIssues();
        model.addAttribute("recentIssues",
                recentIssues.subList(0, Math.min(recentIssues.size(), 10)));
        return "admin/dashboard";
    }

    // === GET /admin/issues — All issues list with optional status filter ===
    @GetMapping("/issues")
    public String allIssues(@RequestParam(required = false) String status,
                            Model model) {
        List<Issue> issues;
        if (status != null && !status.isBlank()) {
            try {
                IssueStatus filterStatus = IssueStatus.valueOf(status.toUpperCase());
                issues = issueService.getAllIssues().stream()
                        .filter(i -> i.getStatus() == filterStatus)
                        .toList();
                model.addAttribute("selectedStatus", status.toUpperCase());
            } catch (IllegalArgumentException e) {
                issues = issueService.getAllIssues();
            }
        } else {
            issues = issueService.getAllIssues();
        }
        model.addAttribute("issues", issues);
        model.addAttribute("statuses", IssueStatus.values());
        return "admin/issues";
    }

    // === GET /admin/issues/{id} — Issue detail + triage form ===
    @GetMapping("/issues/{id}")
    public String issueDetail(@PathVariable Long id, Model model) {
        Optional<Issue> issueOpt = issueService.getIssueById(id);
        if (issueOpt.isEmpty()) return "redirect:/admin/issues";
        model.addAttribute("issue", issueOpt.get());
        model.addAttribute("updateDto", new IssueUpdateDTO());
        model.addAttribute("statuses", IssueStatus.values());
        model.addAttribute("priorities", IssuePriority.values());
        return "admin/issue-detail";
    }

    // === POST /admin/issues/{id}/update — Triage & assign ===
    @PostMapping("/issues/{id}/update")
    public String updateIssue(@PathVariable Long id,
                              @ModelAttribute IssueUpdateDTO dto,
                              RedirectAttributes redirectAttrs) {
        issueService.updateIssue(id, dto);
        redirectAttrs.addFlashAttribute("successMsg", "Issue updated successfully.");
        return "redirect:/admin/issues/" + id;
    }

    // === POST /admin/issues/{id}/resolve — Resolve & notify ===
    @PostMapping("/issues/{id}/resolve")
    public String resolveIssue(@PathVariable Long id,
                               @RequestParam(required = false) String resolutionNote,
                               RedirectAttributes redirectAttrs) {
        issueService.resolveAndNotify(id, resolutionNote != null ? resolutionNote : "Issue resolved.");
        redirectAttrs.addFlashAttribute("successMsg", "Issue resolved and notification sent.");
        return "redirect:/admin/issues/" + id;
    }
}
