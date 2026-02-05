package demo.TruLodge_1.Owner;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;

import demo.TruLodge_1.User.Booking;
import demo.TruLodge_1.User.BookingRepository;
import jakarta.transaction.Transactional;

@Service
public class HotelService {

    @Autowired
    private HotelRepository hotelRepository;

    @Autowired
    private RoomRepository roomRepository;

    @Autowired
    private RoomBlockRepository roomBlockRepository;

    @Autowired
    private BookingRepository bookingRepository;

    @Autowired
    private HotelPhotoRepository hotelPhotoRepository;

    // ✅ NEW (does NOT break anything)
    @Autowired
    private JdbcTemplate jdbcTemplate;

    // ================= SAVE / FIND =================

    public void saveHotel(Hotel hotel) {
        hotelRepository.save(hotel);
    }

    public Hotel findById(Long id) {
        return hotelRepository.findById(id).orElse(null);
    }

    public List<Hotel> findByOwner(Owner owner) {
        return hotelRepository.findByOwner(owner);
    }

    public List<Hotel> findAll() {
        return hotelRepository.findAll();
    }

    // ================= DELETE =================

    public void deleteHotelById(Long id) {
        hotelRepository.deleteById(id);
    }

    @Transactional
    public void deleteHotelFully(Long hotelId) {

        // 1️⃣ Delete hotel photos
        hotelPhotoRepository.deleteByHotelId(hotelId);

        // 2️⃣ Delete bookings
        List<Booking> bookings = bookingRepository.findByHotelId(hotelId);
        bookingRepository.deleteAll(bookings);

        // 3️⃣ Delete room blocks
        List<RoomBlock> blocks = roomBlockRepository.findByHotelId(hotelId);
        roomBlockRepository.deleteAll(blocks);

        // 4️⃣ Delete rooms
        List<Room> rooms = roomRepository.findByHotelId(hotelId);
        roomRepository.deleteAll(rooms);

        // 5️⃣ Delete hotel
        hotelRepository.deleteById(hotelId);
    }

    // ================= COVER IMAGE =================

    public String getCoverImageUrl(Long hotelId) {

        String fileName = hotelPhotoRepository.findCoverFileName(hotelId);

        if (fileName == null || fileName.isBlank()) {
            return "/images/no-hotel.jpg";
        }

        return "/uploads/hotels/" + hotelId + "/" + fileName;
    }

    // ================= ROOM PRICE (NO ENTITY, NO REPO) =================

    /**
     * Reads room prices directly from DB.
     * Table: hotel_room_prices
     */
    public Map<String, Integer> getRoomPriceMap(Long hotelId) {

        String sql = """
            SELECT c.category, p.price_value
            FROM hotel_room_categories c
            JOIN hotel_room_prices p
                ON c.hotel_id = p.hotel_id
            WHERE c.hotel_id = ?
        """;

        Map<String, Integer> priceMap = new HashMap<>();

        jdbcTemplate.query(sql, rs -> {
            priceMap.put(
                    rs.getString("category"),
                    rs.getInt("price_value")
            );
        }, hotelId);

        return priceMap;
    }


    public Map<String, Integer> getRoomPriceMapFromHotel(Hotel hotel) {

        Map<String, Integer> priceMap = new HashMap<>();

        List<String> categories = hotel.getRoomCategories();
        List<Double> prices = hotel.getRoomPrices();

        for (int i = 0; i < categories.size(); i++) {
            priceMap.put(categories.get(i), prices.get(i).intValue());
        }

        return priceMap;
    }

    public double getRoomPrice(Long hotelId, String roomType) {

        Hotel hotel = hotelRepository.findById(hotelId).orElse(null);
        if (hotel == null) {
			return 0;
		}

        System.out.println("---- PRICE DEBUG ----");
        System.out.println("Hotel ID  = " + hotelId);
        System.out.println("Room Type Requested = " + roomType);
        System.out.println("Categories = " + hotel.getRoomCategories());
        System.out.println("Prices     = " + hotel.getRoomPrices());
        System.out.println("---------------------");

        List<String> categories = hotel.getRoomCategories();
        List<Double> prices = hotel.getRoomPrices();

        for (int i = 0; i < categories.size(); i++) {
            if (categories.get(i).equalsIgnoreCase(roomType)) {
                return prices.get(i);
            }
        }
        return 0;
    }


 // ADD THIS METHOD
    public List<Hotel> searchHotels(String propertyName, String location) {

        boolean hasName = propertyName != null && !propertyName.trim().isEmpty();
        boolean hasLocation = location != null && !location.trim().isEmpty();

        if (hasName && hasLocation) {
            return hotelRepository
                    .findByNameContainingIgnoreCaseAndLocationContainingIgnoreCase(
                            propertyName.trim(),
                            location.trim()
                    );
        }

        if (hasName) {
            return hotelRepository
                    .findByNameContainingIgnoreCase(propertyName.trim());
        }

        if (hasLocation) {
            return hotelRepository
                    .findByLocationContainingIgnoreCase(location.trim());
        }

        return hotelRepository.findAll();
    }


}