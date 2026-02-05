package demo.TruLodge_1.common;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class WelcomeController {

    @GetMapping("/users")
    public String usersWelcome() {
        return "user-welcome";
    }

    @GetMapping("/owners")
    public String ownersWelcome() {
        return "owner-welcome";
    }

    @GetMapping("/admin")
    public String adminWelcome() {
        return "admin-welcome";
    }
}
