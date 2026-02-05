package demo.TruLodge_1.Admin;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/admin")
public class AdminRegistrationController {

    @Autowired
    private AdminService adminService;

    // Show registration page
    @GetMapping("/register")
    public String showRegistrationPage(Model model) {
        model.addAttribute("admin", new Admin());
        return "admin_register";
    }

    // Handle registration form submission
    @PostMapping("/register")
    public String registerAdmin(@ModelAttribute Admin admin,
                                Model model) {

        // Check if email already exists
        if (adminService.findByEmail(admin.getEmail()) != null) {
            model.addAttribute("error", "Email already registered");
            return "admin_register";
        }

        // Save admin
        adminService.registerAdmin(admin);

        model.addAttribute("message", "Admin registered successfully! Please login.");
        return "redirect:/admin/login";
    }
}
