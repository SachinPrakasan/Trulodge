package demo.TruLodge_1.Owner;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import jakarta.transaction.Transactional;
@Repository
public interface HotelPhotoRepository extends JpaRepository<HotelPhoto, Long> {

    // ================= BASIC =================

    List<HotelPhoto> findByHotelId(Long hotelId);

    void deleteByHotelId(Long hotelId);

    // ================= COVER =================

    @Modifying
    @Transactional
    @Query("update HotelPhoto p set p.cover = false where p.hotel.id = :hotelId")
    void clearCover(@Param("hotelId") Long hotelId);

    @Modifying
    @Transactional
    @Query("update HotelPhoto p set p.cover = true where p.id = :photoId")
    void setCover(@Param("photoId") Long photoId);

    @Query("""
        select p.fileName
        from HotelPhoto p
        where p.hotel.id = :hotelId and p.cover = true
    """)
    String findCoverFileName(@Param("hotelId") Long hotelId);

    // ================= 🔥 REQUIRED FOR GALLERY =================

    @Query("""
        select p.fileName
        from HotelPhoto p
        where p.hotel.id = :hotelId
        order by p.cover desc, p.id asc
    """)
    List<String> findAllFileNames(@Param("hotelId") Long hotelId);
}