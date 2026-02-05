package demo.TruLodge_1.User;

import java.time.LocalDate;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import demo.TruLodge_1.Owner.Hotel;
import demo.TruLodge_1.Owner.HotelService;
import jakarta.servlet.http.HttpSession;

@Controller
public class UserPaymentController {

    @Autowired
    private BookingRepository bookingRepository;

    @Autowired
    private HotelService hotelService;
    @Autowired
    private BookingService bookingService;

    @PostMapping("/users/payment/razorpay/success")
    public String razorpaySuccess(
            @RequestParam String razorpayPaymentId,
            @RequestParam Long hotelId,
            @RequestParam String roomType,
            @RequestParam int rooms,
            @RequestParam int guests,
            @RequestParam String checkIn,
            @RequestParam String checkOut,
            @RequestParam String guestName,
            @RequestParam String guestEmail,
            @RequestParam String guestPhone,
            @RequestParam double baseAmount,
            @RequestParam double extraGuestCharge,
            @RequestParam double gstAmount,
            @RequestParam double totalAmount,
            HttpSession session
    ) {

        User user = (User) session.getAttribute("user");
        if (user == null) {
            return "redirect:/users/login";
        }

        Hotel hotel = hotelService.findById(hotelId);
        if (hotel == null) {
            return "redirect:/users/home";
        }

        // ✅ CREATE booking AFTER payment success
        Booking booking = new Booking();
        booking.setUser(user);
        booking.setHotel(hotel);
        booking.setOwner(hotel.getOwner());

        booking.setRoomType(roomType);
        booking.setNoOfRooms(rooms);
        booking.setGuests(guests);
        booking.setCheckIn(LocalDate.parse(checkIn));
        booking.setCheckOut(LocalDate.parse(checkOut));

        booking.setGuestName(guestName);
        booking.setGuestEmail(guestEmail);
        booking.setGuestPhone(guestPhone);

        // ✅ PRICE SNAPSHOT (already calculated on review page)
        booking.setBaseAmount(baseAmount + extraGuestCharge);
        booking.setGstAmount(gstAmount);
        booking.setTotalAmount(totalAmount);

        booking.setPaymentMode("ONLINE");
        booking.setRazorpayPaymentId(razorpayPaymentId);
        booking.setStatus("CONFIRMED");

        bookingRepository.save(booking);

        return "redirect:/users/booking/success/" + booking.getId();
    }


}

