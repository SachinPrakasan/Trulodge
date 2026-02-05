package demo.TruLodge_1.Owner;

import java.time.LocalDate;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
@Repository
public interface RoomBlockRepository extends JpaRepository<RoomBlock, Long> {

    // blocks for hotel (calendar display)
    List<RoomBlock> findByHotelId(Long hotelId);

    // blocks for a room
    List<RoomBlock> findByRoom_Id(Long roomId);

    // overlap check for a room (IMPORTANT)
    List<RoomBlock> findByRoom_IdAndFromDateLessThanEqualAndToDateGreaterThanEqual(
            Long roomId,
            LocalDate toDate,
            LocalDate fromDate
    );

    @Query("""
    		SELECT rb
    		FROM RoomBlock rb
    		WHERE rb.room.id = :roomId
    		AND rb.fromDate <= :toDate
    		AND rb.toDate >= :fromDate
    		""")
    		List<RoomBlock> findOverlapping(
    		@Param("roomId") Long roomId,
    		@Param("fromDate") LocalDate fromDate,
    		@Param("toDate") LocalDate toDate
    		);

    // user availability – count blocked rooms by type & date range
    @Query("""
    	    SELECT COUNT(DISTINCT rb.room.id)
    	    FROM RoomBlock rb
    	    WHERE rb.hotel.id = :hotelId
    	      AND rb.room.roomType = :roomType
    	      AND rb.fromDate < :checkOut
    	      AND rb.toDate > :checkIn
    	""")
    	int countBlockedRooms(
    	        @Param("hotelId") Long hotelId,
    	        @Param("roomType") String roomType,
    	        @Param("checkIn") LocalDate checkIn,
    	        @Param("checkOut") LocalDate checkOut
    	);


    // per-day blocked rooms
    @Query("""
        SELECT COUNT(rb)
        FROM RoomBlock rb
        WHERE rb.hotel.id = :hotelId
          AND rb.room.roomType = :roomType
          AND :date BETWEEN rb.fromDate AND rb.toDate
    """)
    int countBlockedRoomsForDate(
            @Param("hotelId") Long hotelId,
            @Param("roomType") String roomType,
            @Param("date") LocalDate date
    );

    @Query("""
    	    SELECT rb
    	    FROM RoomBlock rb
    	    WHERE rb.hotel.id = :hotelId
    	      AND rb.fromDate < :checkOut
    	      AND rb.toDate > :checkIn
    	""")
    	List<RoomBlock> findByHotelIdAndDateRange(
    	        @Param("hotelId") Long hotelId,
    	        @Param("checkIn") LocalDate checkIn,
    	        @Param("checkOut") LocalDate checkOut
    	);

}