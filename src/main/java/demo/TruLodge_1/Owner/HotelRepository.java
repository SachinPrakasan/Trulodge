package demo.TruLodge_1.Owner;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
@Repository
public interface HotelRepository extends JpaRepository<Hotel, Long> {
    List<Hotel> findByOwner(Owner owner);

    List<Hotel> findByNameContainingIgnoreCase(String name);
    List<Hotel> findByLocationContainingIgnoreCase(String location);

    List<Hotel> findByNameContainingIgnoreCaseAndLocationContainingIgnoreCase(
            String name,
            String location);
}
