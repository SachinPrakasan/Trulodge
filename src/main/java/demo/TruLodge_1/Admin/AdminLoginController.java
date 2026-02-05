package demo.TruLodge_1.Admin;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import demo.TruLodge_1.Owner.Owner;
import demo.TruLodge_1.User.User;
import demo.TruLodge_1.User.UserService;
import jakarta.servlet.http.HttpSession;

@Controller
@RequestMapping("/admin")
public class AdminLoginController {

    @Autowired
    private AdminService adminService;
    @Autowired
    private demo.TruLodge_1.Owner.OwnerService OwnerService;


    // Show login page
    @GetMapping("/login")
    public String showLoginPage() {
        return "admin_login";
    }

    // Handle login form submission
    @PostMapping("/login")
    public String loginAdmin(@RequestParam String email,
                             @RequestParam String password,
                             HttpSession session,
                             Model model) {

        Admin admin = adminService.findByEmail(email);

        if (admin != null && admin.getPassword().equals(password)) {
            // Store admin in session
            session.setAttribute("admin", admin);
            return "redirect:/admin/home";
        } else {
            model.addAttribute("error", "Invalid email or password");
            return "admin_login";
        }
    }

    // Admin Home Page
    @GetMapping("/home")
    public String adminHome(HttpSession session, Model model) {
        Admin admin = (Admin) session.getAttribute("admin");
        if (admin == null) {
			return "redirect:/admin/login";
		}

        model.addAttribute("admin", admin);
        return "admin_home";
    }

 // View Admin Profile
    @GetMapping("/profile")
    public String adminProfile(HttpSession session, Model model) {
        Admin admin = (Admin) session.getAttribute("admin");
        if (admin == null) {
			return "redirect:/admin/login";
		}

        model.addAttribute("admin", admin);
        return "admin_profile_view"; // view page
    }

    // Show Edit Admin Profile Form
    @GetMapping("/profile/edit")
    public String editAdminProfile(HttpSession session, Model model) {
        Admin admin = (Admin) session.getAttribute("admin");
        if (admin == null) {
			return "redirect:/admin/login";
		}

        model.addAttribute("admin", admin);
        return "admin_profile_edit"; // edit page
    }

    // Handle Edit Admin Profile Submission
    @PostMapping("/profile/edit")
    public String updateAdminProfile(@ModelAttribute("admin") Admin adminForm,
                                     HttpSession session,
                                     Model model) {

        Admin admin = (Admin) session.getAttribute("admin");
        if (admin == null) {
			return "redirect:/admin/login";
		}

        // Update fields
        admin.setName(adminForm.getName());
        admin.setEmail(adminForm.getEmail());
        admin.setPhone(adminForm.getPhone());
        admin.setAddress(adminForm.getAddress());
        admin.setPassword(adminForm.getPassword());

        // Save updated admin
        adminService.registerAdmin(admin); // reuse your existing register method
        session.setAttribute("admin", admin); // update session

        model.addAttribute("admin", admin);
        model.addAttribute("message", "Profile updated successfully!");
        return "admin_profile_view"; // redirect to view page
    }

 // Show pending owner requests
    @GetMapping("/requests")
    public String ownerRequests(HttpSession session, Model model) {
        Admin admin = (Admin) session.getAttribute("admin");
        if (admin == null) {
			return "redirect:/admin/login";
		}

        List<Owner> pendingOwners = OwnerService.getPendingOwners();
        model.addAttribute("pendingOwners", pendingOwners);
        return "admin_requests";
    }

    // Approve owner
    @PostMapping("/requests/approve/{ownerId}")
    public String approveOwner(@PathVariable Long ownerId, HttpSession session) {
        Admin admin = (Admin) session.getAttribute("admin");
        if (admin == null) {
			return "redirect:/admin/login";
		}

        OwnerService.approveOwner(ownerId);
        return "redirect:/admin/requests";
    }

 // ====================
 // Owner List
 // ====================
 @GetMapping("/owners")
 public String ownerList(HttpSession session, Model model) {
     if (session.getAttribute("admin") == null) {
         return "redirect:/admin/login";
     }

     List<Owner> owners = OwnerService.getAllOwners(); // make sure this method exists
     model.addAttribute("owners", owners);
     return "admin/admin_owner_list"; // template name
 }

//View Owner Details
@GetMapping("/owners/view/{id}")
public String viewOwner(@PathVariable("id") Long id, HttpSession session, Model model) {
  if (session.getAttribute("admin") == null) {
      return "redirect:/admin/login";
  }

  Owner owner = OwnerService.findById(id); // make sure this method exists
  model.addAttribute("owner", owner);
  return "admin/admin_owner_view"; // template for viewing
}

//Edit Owner Details - show form
@GetMapping("/owners/edit/{id}")
public String editOwner(@PathVariable("id") Long id, HttpSession session, Model model) {
  if (session.getAttribute("admin") == null) {
      return "redirect:/admin/login";
  }

  Owner owner = OwnerService.findById(id);
  model.addAttribute("owner", owner);
  return "admin/admin_owner_edit"; // template for editing
}

//Handle Edit Form Submission
@PostMapping("/owners/edit")
public String updateOwner(@ModelAttribute("owner") Owner ownerForm, HttpSession session) {
  if (session.getAttribute("admin") == null) {
      return "redirect:/admin/login";
  }

  Owner owner = OwnerService.findById(ownerForm.getId());
  owner.setName(ownerForm.getName());
  owner.setEmail(ownerForm.getEmail());
  owner.setPhone(ownerForm.getPhone());
  owner.setAddress(ownerForm.getAddress());
  owner.setPassword(ownerForm.getPassword());
  owner.setStatus(ownerForm.getStatus());

  OwnerService.registerOwner(owner); // Save updated owner
  return "redirect:/admin/owners";
}


 // ====================
 // Delete Owner
 // ====================
 @GetMapping("/owners/delete/{id}")
 public String deleteOwner(@PathVariable("id") Long id, HttpSession session) {
     if (session.getAttribute("admin") == null) {
         return "redirect:/admin/login";
     }

     OwnerService.deleteOwnerById(id); // make sure this method exists
     return "redirect:/admin/owners";
 }

 @Autowired
 private UserService userService;

 // ====================
 // User List
 // ====================
 @GetMapping("/users")
 public String userList(HttpSession session, Model model) {
     if (session.getAttribute("admin") == null) {
		return "redirect:/admin/login";
	}

     List<User> users = userService.getAllUsers();
     model.addAttribute("users", users);
     return "admin/admin_user_list";
 }

 @GetMapping("/users/view/{id}")
 public String viewUser(@PathVariable("id") Long id, HttpSession session, Model model) {
     if (session.getAttribute("admin") == null) {
		return "redirect:/admin/login";
	}

     User user = userService.findUserById(id); // optional method if needed
     model.addAttribute("user", user);
     return "admin/admin_user_view";
 }

 @GetMapping("/users/delete/{id}")
 public String deleteUser(@PathVariable("id") Long id, HttpSession session) {
     if (session.getAttribute("admin") == null) {
		return "redirect:/admin/login";
	}

     userService.deleteUserById(id);
     return "redirect:/admin/users";
 }

//Show Edit User Form
@GetMapping("/users/edit/{id}")
public String editUser(@PathVariable("id") Long id, HttpSession session, Model model) {
  if (session.getAttribute("admin") == null) {
	return "redirect:/admin/login";
}

  User user = userService.findUserById(id);
  model.addAttribute("user", user);
  return "admin/admin_user_edit";
}

//Handle Edit Form Submission
@PostMapping("/users/edit")
public String updateUser(@ModelAttribute("user") User userForm, HttpSession session) {
  if (session.getAttribute("admin") == null) {
	return "redirect:/admin/login";
}

  User user = userService.findUserById(userForm.getId());
  user.setName(userForm.getName());
  user.setEmail(userForm.getEmail());
  user.setPhone(userForm.getPhone());
  user.setPassword(userForm.getPassword());

  userService.registerUser(user);
  return "redirect:/admin/users";
}


    // Logout
    @GetMapping("/logout")
    public String logoutAdmin(HttpSession session) {
        session.invalidate();
        return "redirect:/admin/login";
    }
}
