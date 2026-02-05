package demo.TruLodge_1.Owner;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
@Repository
public interface RoomRepository extends JpaRepository<Room, Long> {

    List<Room> findByHotelId(Long hotelId);

    List<Room> findByHotelIdAndRoomType(Long hotelId, String roomType);

    int countByHotelAndRoomType(Hotel hotel, String roomType);

    @Query("""
        SELECT COUNT(r)
        FROM Room r
        WHERE r.hotel.id = :hotelId
    """)
    int getTotalRoomsByHotel(@Param("hotelId") Long hotelId);

    // 🔥 ADD THIS
    @Query("""
        SELECT DISTINCT r.roomType
        FROM Room r
        WHERE r.hotel.id = :hotelId
    """)
    List<String> findDistinctRoomTypesByHotelId(
            @Param("hotelId") Long hotelId
    );

    @Query("""
    	    SELECT COUNT(r)
    	    FROM Room r
    	    WHERE r.hotel.id = :hotelId
    	      AND r.roomType = :roomType
    	""")
    	int countByHotelIdAndRoomType(
    	    @Param("hotelId") Long hotelId,
    	    @Param("roomType") String roomType
    	);

}

