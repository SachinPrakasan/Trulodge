package demo.TruLodge_1.User;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Service;

import demo.TruLodge_1.Owner.Hotel;
import demo.TruLodge_1.Owner.HotelRepository;
import demo.TruLodge_1.Owner.HotelService;
import demo.TruLodge_1.Owner.Owner;
import demo.TruLodge_1.Owner.Room;
import demo.TruLodge_1.Owner.RoomBlockRepository;
import demo.TruLodge_1.Owner.RoomRepository;
import jakarta.transaction.Transactional;

@Service
public class BookingService {

    private final BookingRepository bookingRepository;
    private final RoomRepository roomRepository;
    private final RoomBlockRepository roomBlockRepository;
    private final HotelRepository hotelRepository;
    private final HotelService hotelService;
    public BookingService(
            BookingRepository bookingRepository,
            RoomRepository roomRepository,
            RoomBlockRepository roomBlockRepository,
            HotelRepository hotelRepository,
            HotelService hotelService) {

        this.bookingRepository = bookingRepository;
        this.roomRepository = roomRepository;
        this.roomBlockRepository = roomBlockRepository;
        this.hotelRepository = hotelRepository;
        this.hotelService = hotelService;
    }

    /* ================= OWNER / USER BOOKINGS ================= */

    public List<Booking> findByOwner(Owner owner) {
        return bookingRepository.findByOwner(owner);
    }

    public List<Booking> findByUser(User user) {
        return bookingRepository.findByUser(user);
    }

    public List<Booking> findByHotelId(Long hotelId) {
        return bookingRepository.findByHotelId(hotelId);
    }

    /* ================= AVAILABILITY (USED IN FINALIZE) ================= */

    public int getAvailableRooms(
            Long hotelId,
            String roomType,
            LocalDate checkIn,
            LocalDate checkOut) {

        List<Room> rooms =
                roomRepository.findByHotelIdAndRoomType(hotelId, roomType);

        int totalRooms = rooms.size();
        int minAvailable = totalRooms;

        LocalDate date = checkIn;

        while (date.isBefore(checkOut)) {

            int booked = bookingRepository
                    .countBookedRoomsForDate(hotelId, roomType, date);

            int blocked = roomBlockRepository
                    .countBlockedRoomsForDate(hotelId, roomType, date);

            int available = totalRooms - booked - blocked;
            minAvailable = Math.min(minAvailable, available);

            date = date.plusDays(1);
        }

        return Math.max(minAvailable, 0);
    }

    /* ================= USER AVAILABILITY VIEW ================= */

    public Map<String, Integer> getRoomAvailability(
            Hotel hotel,
            LocalDate checkIn,
            LocalDate checkOut) {

        Map<String, Integer> availability = new HashMap<>();

        List<String> roomTypes =
                roomRepository.findDistinctRoomTypesByHotelId(hotel.getId());

        for (String roomType : roomTypes) {

        	int totalRooms =
        		    roomRepository.countByHotelIdAndRoomType(
        		        hotel.getId(), roomType
        		    );


            int minAvailable = totalRooms;
            LocalDate date = checkIn;

            while (date.isBefore(checkOut)) {

                int booked =
                        bookingRepository.countBookedRoomsForDate(
                                hotel.getId(), roomType, date);

                // 🔥 THIS MUST BE THE METHOD USED
                int blocked =
                        roomBlockRepository.countBlockedRoomsForDate(
                                hotel.getId(), roomType, date);

                int available = totalRooms - booked - blocked;
                minAvailable = Math.min(minAvailable, available);

                date = date.plusDays(1);
            }

            availability.put(roomType, Math.max(minAvailable, 0));
        }

        return availability;
    }

//    public Booking createOnlineBooking(
//            User user,
//            Long hotelId,
//            String roomType,
//            int rooms,
//            int guests,
//            String checkIn,
//            String checkOut,
//            String guestName,
//            String guestEmail,
//            String guestPhone,
//            String paymentId
//
//
//    ) {
//        Booking booking = new Booking();
//
//        booking.setUser(user);
//        booking.setHotel(hotelRepository.findById(hotelId).orElse(null));
//        booking.setOwner(booking.getHotel().getOwner());
//
//        booking.setRoomType(roomType);
//        booking.setNoOfRooms(rooms);
//        booking.setGuests(guests);
//        booking.setCheckIn(LocalDate.parse(checkIn));
//        booking.setCheckOut(LocalDate.parse(checkOut));
//
//        booking.setGuestName(guestName);
//        booking.setGuestEmail(guestEmail);
//        booking.setGuestPhone(guestPhone);
//
//        booking.setPaymentMode("ONLINE");
//        booking.setStatus("CONFIRMED");
//        booking.setRazorpayPaymentId(paymentId);
//
//
//        bookingRepository.save(booking);
//        return booking;
//    }

    @Transactional
    public Booking createOnlineBooking(
            User user,
            Long hotelId,
            String roomType,
            int rooms,
            int guests,
            String checkIn,
            String checkOut,
            String guestName,
            String guestEmail,
            String guestPhone,
            String razorpayPaymentId) {

        Hotel hotel = hotelService.findById(hotelId);

        LocalDate in = LocalDate.parse(checkIn);
        LocalDate out = LocalDate.parse(checkOut);
        long nights = ChronoUnit.DAYS.between(in, out);

        double roomPrice = hotelService.getRoomPrice(hotelId, roomType);

        double baseAmount;
        double extraGuestCharge = 0;

        if ("dormitory".equalsIgnoreCase(roomType)) {
            baseAmount = roomPrice * guests * nights;
        } else {
            baseAmount = roomPrice * rooms * nights;
            int extraGuests = Math.max(guests - (rooms * 2), 0);
            extraGuestCharge = extraGuests * (roomPrice * 0.5) * nights;
        }

        double gst = (baseAmount + extraGuestCharge) * 0.05;
        double total = baseAmount + extraGuestCharge + gst;

        Booking booking = new Booking();
        booking.setUser(user);
        booking.setHotel(hotel);
        booking.setOwner(hotel.getOwner());

        booking.setRoomType(roomType);
        booking.setNoOfRooms(rooms);
        booking.setGuests(guests);
        booking.setCheckIn(in);
        booking.setCheckOut(out);

        booking.setGuestName(guestName);
        booking.setGuestEmail(guestEmail);
        booking.setGuestPhone(guestPhone);

        // ✅ PRICE SNAPSHOT (THIS WAS MISSING)
        booking.setPricePerNight(roomPrice);
        booking.setBaseAmount(Math.round(baseAmount + extraGuestCharge));
        booking.setGstAmount(Math.round(gst));
        booking.setTotalAmount(Math.round(total));

        booking.setPaymentMode("ONLINE");
        booking.setPaymentId(razorpayPaymentId);
        booking.setStatus("CONFIRMED");

        return bookingRepository.save(booking);
    }



}