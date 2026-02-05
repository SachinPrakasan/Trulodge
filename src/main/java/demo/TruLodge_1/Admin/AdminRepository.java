package demo.TruLodge_1.Admin;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

public interface AdminRepository extends JpaRepository<Admin, Long> {
    List<Admin> findByEmail(String email);
}
