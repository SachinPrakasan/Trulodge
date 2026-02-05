package demo.TruLodge_1.User;

import java.time.LocalDate;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
@Repository
public interface BookingRepository extends JpaRepository<Booking, Long> {

    List<Booking> findByUser(User user);

    List<Booking> findByOwner(demo.TruLodge_1.Owner.Owner owner);

    List<Booking> findByHotelId(Long hotelId);

    // ================= USER AVAILABILITY =================
    @Query("""
    	    SELECT COALESCE(SUM(b.noOfRooms), 0)
    	    FROM Booking b
    	    WHERE b.hotel.id = :hotelId
    	      AND b.roomType = :roomType
    	      AND b.status = 'CONFIRMED'
    	      AND b.checkIn < :checkOut
    	      AND b.checkOut > :checkIn
    	""")
    	int countBookedRooms(
    	        @Param("hotelId") Long hotelId,
    	        @Param("roomType") String roomType,
    	        @Param("checkIn") LocalDate checkIn,
    	        @Param("checkOut") LocalDate checkOut
    	);

    // ================= DATE-LEVEL AVAILABILITY =================
    @Query("""
    	    SELECT COALESCE(SUM(b.noOfRooms), 0)
    	    FROM Booking b
    	    WHERE b.hotel.id = :hotelId
    	      AND b.roomType = :roomType
    	      AND b.status = 'CONFIRMED'
    	      AND :date BETWEEN b.checkIn AND b.checkOut
    	""")
    	int countBookedRoomsForDate(
    	        @Param("hotelId") Long hotelId,
    	        @Param("roomType") String roomType,
    	        @Param("date") LocalDate date
    	);
    @Query("""
    	    SELECT COUNT(b) > 0
    	    FROM Booking b
    	    WHERE b.roomNumber = :roomId
    	      AND b.checkIn < :checkOut
    	      AND b.checkOut > :checkIn
    	""")
    	boolean existsBookingForRoomAndDateRange(
    	        @Param("roomId") Long roomId,
    	        @Param("checkIn") LocalDate checkIn,
    	        @Param("checkOut") LocalDate checkOut
    	);

}