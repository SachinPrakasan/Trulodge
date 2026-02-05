package demo.TruLodge_1.Owner;

import java.util.ArrayList;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import demo.TruLodge_1.User.Booking;
import demo.TruLodge_1.User.BookingRepository;

@Service
public class RoomService {
    @Autowired private RoomRepository roomRepository;
    @Autowired private RoomBlockRepository roomBlockRepository;
    @Autowired private BookingRepository  bookingRepository;

    public List<Room> findByHotelId(Long hotelId) {
        return roomRepository.findByHotelId(hotelId);
    }

    public void saveAll(List<Room> rooms) {
        roomRepository.saveAll(rooms);
    }


    // optional delete etc.
    public List<Room> findAvailableRoomsForBooking(Booking booking) {

        // 1️⃣ Get all rooms of that type in that hotel
        List<Room> rooms =
                roomRepository.findByHotelIdAndRoomType(
                        booking.getHotel().getId(),
                        booking.getRoomType()
                );

        List<Room> available = new ArrayList<>();

        for (Room room : rooms) {

            // 2️⃣ Check if room is blocked in booking date range
            List<RoomBlock> blocks =
                    roomBlockRepository.findOverlapping(
                            room.getId(),
                            booking.getCheckIn(),
                            booking.getCheckOut().minusDays(1)
                    );

            // 3️⃣ If no blocks → room is available
            if (blocks.isEmpty()) {
                available.add(room);
            }
        }

        return available;
    }


}
