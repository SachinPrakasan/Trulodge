package demo.TruLodge_1.Owner;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import demo.TruLodge_1.User.User;

@Repository
public interface OwnerRepository extends JpaRepository<Owner, Long> {
    Owner findByEmail(String email);
    List<Owner> findByStatus(String status);
    User findUserByEmail(String email);
}
