package com.example.Public.Issue.Portal.controller;

import com.example.Public.Issue.Portal.dto.IssueSubmitDTO;
import com.example.Public.Issue.Portal.model.Issue;
import com.example.Public.Issue.Portal.model.User;
import com.example.Public.Issue.Portal.repository.UserRepository;
import com.example.Public.Issue.Portal.service.IssueService;
import jakarta.validation.Valid;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;
import java.util.Optional;

@Controller
@RequestMapping("/issues")
public class IssueController {

    private final IssueService issueService;
    private final UserRepository userRepository;

    public IssueController(IssueService issueService, UserRepository userRepository) {
        this.issueService = issueService;
        this.userRepository = userRepository;
    }

    // === GET /issues — User tracker ===
    @GetMapping
    public String issueTracker(@AuthenticationPrincipal UserDetails userDetails, Model model) {
        List<Issue> issues;
        if (userDetails != null) {
            User user = userRepository.findByEmail(userDetails.getUsername()).orElse(null);
            issues = (user != null) ? issueService.getIssuesByUser(user) : List.of();
            model.addAttribute("currentUser", user);
        } else {
            issues = List.of();
        }
        model.addAttribute("issues", issues);
        return "issues/tracker";
    }

    // === GET /issues/submit — Submission form ===
    @GetMapping("/submit")
    public String showSubmitForm(Model model) {
        model.addAttribute("issueForm", new IssueSubmitDTO());
        return "issues/submit";
    }

    // === POST /issues/submit — Process submission ===
    @PostMapping("/submit")
    public String submitIssue(@Valid @ModelAttribute("issueForm") IssueSubmitDTO dto,
                              BindingResult result,
                              @AuthenticationPrincipal UserDetails userDetails,
                              RedirectAttributes redirectAttrs) {
        if (result.hasErrors()) {
            return "issues/submit";
        }

        User submittedBy = null;
        if (userDetails != null) {
            submittedBy = userRepository.findByEmail(userDetails.getUsername()).orElse(null);
        }

        Issue saved = issueService.submitIssue(dto, submittedBy);
        redirectAttrs.addFlashAttribute("issueId", saved.getId());
        redirectAttrs.addFlashAttribute("issueTitle", saved.getTitle());
        return "redirect:/issues/confirmation";
    }

    // === GET /issues/confirmation — Success screen ===
    @GetMapping("/confirmation")
    public String confirmation() {
        return "issues/confirmation";
    }

    // === GET /issues/{id} — Issue detail ===
    @GetMapping("/{id}")
    public String issueDetail(@PathVariable Long id,
                              @AuthenticationPrincipal UserDetails userDetails,
                              Model model) {
        Optional<Issue> issueOpt = issueService.getIssueById(id);
        if (issueOpt.isEmpty()) {
            return "redirect:/issues";
        }
        Issue issue = issueOpt.get();

        // Owners or admins can view
        if (userDetails != null) {
            boolean isAdmin = userDetails.getAuthorities().stream()
                    .anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN"));
            boolean isOwner = issue.getSubmittedBy() != null &&
                    issue.getSubmittedBy().getEmail().equals(userDetails.getUsername());
            if (!isAdmin && !isOwner) {
                return "redirect:/issues";
            }
        }

        model.addAttribute("issue", issue);
        return "issues/detail";
    }
}
