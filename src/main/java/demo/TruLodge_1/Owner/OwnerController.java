package demo.TruLodge_1.Owner;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/owners")
public class OwnerController {

    @Autowired
    private OwnerService ownerService;

    @GetMapping("/register")
    public String showRegistrationForm(Model model) {
        model.addAttribute("owner", new Owner());
        return "owner_register"; // Thymeleaf HTML page
    }

    @PostMapping("/register")
    public String registerOwner(@ModelAttribute Owner owner, Model model) {
        ownerService.registerOwner(owner);
        model.addAttribute("message", "Owner registered successfully!");
        return "owner_success"; // confirmation page
    }
}
