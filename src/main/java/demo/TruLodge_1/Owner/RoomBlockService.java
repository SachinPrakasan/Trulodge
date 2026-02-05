package demo.TruLodge_1.Owner;

import java.time.LocalDate;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import demo.TruLodge_1.User.Booking;

@Service
@Transactional   // 🔥 IMPORTANT: enables INSERT / DELETE / UPDATE
public class RoomBlockService {

    @Autowired
    private RoomBlockRepository blockRepository;

    /* ================= SAVE / DELETE ================= */

    public RoomBlock save(RoomBlock block) {
        return blockRepository.save(block);
    }

    public void delete(RoomBlock block) {
        blockRepository.delete(block);
    }

    /* ================= FETCH ================= */

    // All blocks for a hotel (owner calendar)
    public List<RoomBlock> findByHotelId(Long hotelId) {
        return blockRepository.findByHotelId(hotelId);
    }

    // All blocks for a specific room
    public List<RoomBlock> findByRoomId(Long roomId) {
        return blockRepository.findByRoom_Id(roomId);
    }

    /* ================= OVERLAP CHECK ================= */

    // Used while blocking rooms (critical safety logic)
    public List<RoomBlock> findOverlapping(
            Long roomId,
            LocalDate fromDate,
            LocalDate toDate) {

        return blockRepository.findOverlapping(roomId, fromDate, toDate);
    }

    /* ================= USER AVAILABILITY ================= */

    public int countBlockedRooms(
            Long hotelId,
            String roomType,
            LocalDate checkIn,
            LocalDate checkOut) {

        return blockRepository.countBlockedRooms(
                hotelId, roomType, checkIn, checkOut);
    }

    public int countBlockedRoomsForDate(
            Long hotelId,
            String roomType,
            LocalDate date) {

        return blockRepository.countBlockedRoomsForDate(
                hotelId, roomType, date);
    }

    // ✅ ONLY called from owner allocation
    public void blockForBooking(Booking booking, Room room) {

        // safety
        if (!"ALLOCATED".equals(booking.getStatus())) {
            return;
        }

        LocalDate d = booking.getCheckIn();
        while (!d.isAfter(booking.getCheckOut().minusDays(1))) {

            RoomBlock rb = new RoomBlock();
            rb.setHotel(booking.getHotel());
            rb.setRoom(room);
            rb.setFromDate(d);
            rb.setToDate(d);

            blockRepository.save(rb);
            d = d.plusDays(1);
        }
    }



    public void unblockBookingRooms(Booking booking) {
        List<RoomBlock> blocks =
        		blockRepository.findByHotelIdAndDateRange(
                booking.getHotel().getId(),
                booking.getCheckIn(),
                booking.getCheckOut());

        blockRepository.deleteAll(blocks);
    }

}
