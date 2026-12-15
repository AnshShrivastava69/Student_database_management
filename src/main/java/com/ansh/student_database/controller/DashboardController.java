package com.ansh.student_database.controller;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.authority.AuthorityUtils;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import java.util.Set;

@Controller
public class DashboardController {

    @GetMapping("/dashboard")
    public String defaultAfterLogin(Authentication authentication) {
        if (authentication == null) {
            return "redirect:/login";
        }
        
        Set<String> roles = AuthorityUtils.authorityListToSet(authentication.getAuthorities());

        if (roles.contains("ROLE_ADMIN")) {
            return "redirect:/admin/dashboard";
        } else if (roles.contains("ROLE_FACULTY")) {
            return "redirect:/faculty/dashboard";
        } else if (roles.contains("ROLE_STUDENT")) {
            return "redirect:/student/dashboard";
        }

        return "redirect:/login?error=true";
    }
}

