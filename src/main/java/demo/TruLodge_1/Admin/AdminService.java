package demo.TruLodge_1.Admin;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class AdminService {

    @Autowired
    private AdminRepository adminRepository;

    // Save or update admin
    public Admin registerAdmin(Admin admin) {
        return adminRepository.save(admin);
    }

    // Find admin by email safely
    public Admin findByEmail(String email) {
        List<Admin> admins = adminRepository.findByEmail(email);
        if (admins.isEmpty()) {
            return null;
        } else {
            // return first matching admin
            return admins.get(0);
        }
    }
}
