package demo.TruLodge_1.User;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import jakarta.servlet.http.HttpSession;

@Controller
@RequestMapping("/users")
public class UserLoginController {

    @Autowired
    private UserService userService;

    // Show login form
    @GetMapping("/login")
    public String showLoginForm() {
        return "user_login";
    }

    // Handle login
    @PostMapping("/login")
    public String loginUser(@RequestParam String email,
                            @RequestParam String password,
                            HttpSession session,
                            Model model) {

        User user = userService.findUserByEmail(email);

        if (user != null && user.getPassword().equals(password)) {
            session.setAttribute("user", user);
            return "redirect:/users/home";
        } else {
            model.addAttribute("error", "Invalid email or password!");
            return "user_login";
        }
    }

//    // User home page
//    @GetMapping("/home")
//    public String userHome(HttpSession session, Model model) {
//        User user = (User) session.getAttribute("user");
//        if (user == null) return "redirect:/users/login";
//        model.addAttribute("user", user);
//        return "user_home";
//    }

    // Logout
    @GetMapping("/logout")
    public String logoutUser(HttpSession session) {
        session.invalidate();
        return "redirect:/users/login";
    }
}
