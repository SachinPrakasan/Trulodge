package demo.TruLodge_1.User;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import demo.TruLodge_1.Owner.Hotel;
import demo.TruLodge_1.Owner.HotelPhotoRepository;
import demo.TruLodge_1.Owner.HotelService;
import demo.TruLodge_1.User.dto.BookingRequest;
import jakarta.servlet.http.HttpSession;

@Controller
@RequestMapping("/users")
public class UserHomeController {

    @Autowired
    private UserService userService;

    @Autowired
    private HotelService hotelService;

    @Autowired
    private BookingService bookingService;

    @Autowired
    private HotelPhotoRepository hotelPhotoRepository;

    @Autowired
    private BookingRepository bookingRepository;

    // ================= USER HOME =================
    @GetMapping("/home")
    public String userHome(
            @RequestParam(required = false) String propertyName,
            @RequestParam(required = false) String location,
            HttpSession session,
            Model model) {

        User user = (User) session.getAttribute("user");
        if (user == null) {
            return "redirect:/users/login";
        }

        // 🔍 SEARCH BY PROPERTY NAME
        List<Hotel> hotels =
                hotelService.searchHotels(propertyName, location);

        Map<Long, String> coverMap = new HashMap<>();
        for (Hotel hotel : hotels) {
            coverMap.put(
                    hotel.getId(),
                    hotelService.getCoverImageUrl(hotel.getId())
            );
        }

        model.addAttribute("user", user);
        model.addAttribute("hotels", hotels);
        model.addAttribute("coverMap", coverMap);
        model.addAttribute("propertyName", propertyName);
        model.addAttribute("location", location);
        return "user_home";
    }


 // ================= USER PROFILE =================
    @GetMapping("/profile")
    public String userProfile(HttpSession session, Model model) {

        User user = (User) session.getAttribute("user");
        if (user == null) {
            return "redirect:/users/login";
        }

        model.addAttribute("user", user);
        return "user_profile_view";
    }
    @GetMapping("/profile/edit")
    public String editUserProfile(HttpSession session, Model model) {

        User user = (User) session.getAttribute("user");
        if (user == null) {
            return "redirect:/users/login";
        }

        model.addAttribute("user", user);
        return "user_profile_edit";
    }

    @PostMapping("/profile/edit")
    public String updateUserProfile(
            @RequestParam String name,
            @RequestParam String phone,
            HttpSession session) {

        User user = (User) session.getAttribute("user");
        if (user == null) {
            return "redirect:/users/login";
        }

        user.setName(name);
        user.setPhone(phone);

        userService.save(user);      // ✅ persist
        session.setAttribute("user", user); // ✅ refresh session

        return "redirect:/users/profile";
    }

 //



    // ================= HOTEL DETAILS =================
    @GetMapping("/hotel/{id}")
    public String viewHotelDetails(
            @PathVariable Long id,

            @RequestParam(required = false)
            @org.springframework.format.annotation.DateTimeFormat(
                    iso = org.springframework.format.annotation.DateTimeFormat.ISO.DATE)
            LocalDate checkInDate,

            @RequestParam(required = false)
            @org.springframework.format.annotation.DateTimeFormat(
                    iso = org.springframework.format.annotation.DateTimeFormat.ISO.DATE)
            LocalDate checkOutDate,

            Model model) {

        Hotel hotel = hotelService.findById(id);
        if (hotel == null) {
            return "redirect:/users/home";
        }

        // ================= IMAGES =================
        List<String> images = List.of();
        List<String> fileNames = hotelPhotoRepository.findAllFileNames(id);
        if (fileNames != null && !fileNames.isEmpty()) {
            images = fileNames.stream()
                    .map(name -> "/uploads/hotels/" + id + "/" + name)
                    .toList();
        }

        // ================= PRICE MAP (✅ FIXED) =================
        Map<String, Integer> priceMap =
                hotelService.getRoomPriceMapFromHotel(hotel);

        // ================= MODEL =================
        model.addAttribute("hotel", hotel);
        model.addAttribute("images", images);
        model.addAttribute("priceMap", priceMap);
        model.addAttribute("today", LocalDate.now());
        model.addAttribute("maxDate", LocalDate.now().plusDays(20));

        model.addAttribute("availabilityChecked", false);
        model.addAttribute("availabilityMap", Map.of());

        // ================= AVAILABILITY =================
        if (checkInDate != null && checkOutDate != null) {

            Map<String, Integer> availabilityMap =
                    bookingService.getRoomAvailability(hotel, checkInDate, checkOutDate);

            model.addAttribute("availabilityChecked", true);
            model.addAttribute("availabilityMap", availabilityMap);
            model.addAttribute("checkInDate", checkInDate);
            model.addAttribute("checkOutDate", checkOutDate);
        }

        return "user_hotel_details";
    }





    // ================= CHECK AVAILABILITY =================
    @PostMapping("/hotel/{id}/check-availability")
    public String checkAvailability(
            @PathVariable Long id,

            @RequestParam
            @org.springframework.format.annotation.DateTimeFormat(
                    iso = org.springframework.format.annotation.DateTimeFormat.ISO.DATE)
            LocalDate checkInDate,

            @RequestParam
            @org.springframework.format.annotation.DateTimeFormat(
                    iso = org.springframework.format.annotation.DateTimeFormat.ISO.DATE)
            LocalDate checkOutDate) {

        LocalDate today = LocalDate.now();
        LocalDate maxDate = today.plusDays(20);

        if (checkInDate == null || checkOutDate == null
                || checkInDate.isBefore(today)
                || checkOutDate.isAfter(maxDate)
                || !checkOutDate.isAfter(checkInDate)) {

            return "redirect:/users/hotel/" + id;
        }

        // ✅ redirect WITH params
        return "redirect:/users/hotel/" + id
                + "?checkInDate=" + checkInDate
                + "&checkOutDate=" + checkOutDate;
    }



    // ================= BOOKING FORM =================
    @GetMapping("/book-form/{id}")
    public String showBookingForm(
            @PathVariable Long id,
            @RequestParam String roomType,
            @RequestParam LocalDate checkInDate,
            @RequestParam LocalDate checkOutDate,
            HttpSession session,
            Model model) {

        User user = (User) session.getAttribute("user");
        if (user == null) {
            return "redirect:/users/login";
        }

        Hotel hotel = hotelService.findById(id);
        if (hotel == null) {
            return "redirect:/users/home";
        }

        model.addAttribute("hotel", hotel);
        model.addAttribute("roomType", roomType);
        model.addAttribute("checkInDate", checkInDate);
        model.addAttribute("checkOutDate", checkOutDate);

        return "user_booking_form";
    }


    // ================= CONFIRM BOOKING =================
    @PostMapping("/book-confirm/{hotelId}")
    public String confirmBooking(@PathVariable Long hotelId,
                                 @ModelAttribute Booking booking,
                                 HttpSession session,
                                 Model model) {

        User user = (User) session.getAttribute("user");
        if (user == null) {
            return "redirect:/users/login";
        }

        Hotel hotel = hotelService.findById(hotelId);
        if (hotel == null) {
            return "redirect:/users/home";
        }

        model.addAttribute("hotel", hotel);
        model.addAttribute("booking", booking);

        // ✅ FIXED
        return "redirect:/users/booking/review";
    }


//    @PostMapping("/booking/review")
//    public String reviewBooking(
//            @ModelAttribute BookingRequest request,
//            Model model) {
//
//        // 1️⃣ Fetch hotel (never trust client blindly)
//        Hotel hotel = hotelService.findById(request.getHotelId());
//        if (hotel == null) {
//            return "redirect:/users/home";
//        }
//
//        // 2️⃣ Calculate number of nights
//        long nights = ChronoUnit.DAYS.between(
//                request.getCheckIn(), request.getCheckOut());
//
//        if (nights <= 0) {
//            model.addAttribute("error", "Invalid date selection.");
//            return "redirect:/users/hotel/" + hotel.getId();
//        }
//
//        // 3️⃣ Get room price per night
//        double roomPrice = hotelService.getRoomPrice(
//                hotel.getId(), request.getRoomType());
//
//        // 4️⃣ Base room amount
//        double baseAmount;
//        System.out.println("ROOM PRICE = " + roomPrice);
//        System.out.println("ROOM TYPE = " + request.getRoomType());
//        System.out.println("HOTEL ID  = " + hotel.getId());
//        // -------------------------------
//        // 🛏️ DORMITORY LOGIC
//        // -------------------------------
//        if (request.getRoomType().equalsIgnoreCase("dormitory")) {
//
//            // price is per bed (per guest)
//            baseAmount = roomPrice
//                    * request.getGuests()
//                    * nights;
//
//            model.addAttribute("extraGuestCharge", 0.0);
//
//        }
//        // -------------------------------
//        // 🏨 NORMAL ROOM LOGIC
//        // -------------------------------
//        else {
//
//            int rooms = request.getRooms();
//            int guests = request.getGuests();
//
//            // Max 3 guests per room
//            if (guests > rooms * 3) {
//                model.addAttribute("error",
//                        "Maximum 3 guests allowed per room.");
//                return "redirect:/users/hotel/" + hotel.getId();
//            }
//
//            // Base room charge (2 guests per room included)
//            baseAmount = roomPrice * rooms * nights;
//
//            // Extra guests calculation
//            int includedGuests = rooms * 2;
//            int extraGuests = Math.max(guests - includedGuests, 0);
//
//            double extraGuestCharge =
//                    extraGuests * (roomPrice * 0.5) * nights;
//
//            model.addAttribute("extraGuestCharge", extraGuestCharge);
//        }
//
//        // 5️⃣ GST (5%)
//        double gstAmount = baseAmount * 0.05;
//
//        // 6️⃣ Final total
//        double totalAmount = baseAmount + gstAmount;
//
//        // 7️⃣ Send everything to review page
//        model.addAttribute("hotel", hotel);
//        model.addAttribute("request", request);
//        model.addAttribute("nights", nights);
//        model.addAttribute("baseAmount", Math.round(baseAmount));
//        model.addAttribute("gstAmount", Math.round(gstAmount));
//        model.addAttribute("totalAmount", Math.round(totalAmount));
//
//        return "booking_review";
//    }
    
    @PostMapping("/booking/review")
    public String reviewBooking(
            @ModelAttribute BookingRequest request,
            HttpSession session,
            Model model) {

        User user = (User) session.getAttribute("user");
        if (user == null) {
            return "redirect:/users/login";
        }

        Hotel hotel = hotelService.findById(request.getHotelId());
        if (hotel == null) {
            return "redirect:/users/home";
        }

        long nights = ChronoUnit.DAYS.between(
                request.getCheckIn(), request.getCheckOut());

        double roomPrice = hotelService.getRoomPrice(
                hotel.getId(), request.getRoomType());

        double baseAmount;
        double extraGuestCharge = 0;

        if ("dormitory".equalsIgnoreCase(request.getRoomType())) {
            baseAmount = roomPrice * request.getGuests() * nights;
        } else {
            baseAmount = roomPrice * request.getRooms() * nights;

            int includedGuests = request.getRooms() * 2;
            int extraGuests = Math.max(request.getGuests() - includedGuests, 0);
            extraGuestCharge = extraGuests * (roomPrice * 0.5) * nights;
        }

        double gst = (baseAmount + extraGuestCharge) * 0.05;
        double total = baseAmount + extraGuestCharge + gst;

        // ✅ SEND THESE TO HTML
        model.addAttribute("hotel", hotel);
        model.addAttribute("request", request);
        model.addAttribute("nights", nights);
        model.addAttribute("baseAmount", Math.round(baseAmount + extraGuestCharge));
        model.addAttribute("gstAmount", Math.round(gst));
        model.addAttribute("totalAmount", Math.round(total));
        model.addAttribute("extraGuestCharge", Math.round(extraGuestCharge));


        return "booking_review";
    }



    @PostMapping("/booking/finalize")
    public String finalizeBooking(
            @ModelAttribute BookingRequest request,
            @RequestParam String paymentMode,
            HttpSession session,
            Model model) {

        // 1️⃣ User validation
        User user = (User) session.getAttribute("user");
        if (user == null) {
            return "redirect:/users/login";
        }

        // 2️⃣ Fetch hotel
        Hotel hotel = hotelService.findById(request.getHotelId());
        if (hotel == null) {
            model.addAttribute("error", "Invalid hotel selected.");
            return "redirect:/users/home";
        }

        // 3️⃣ Re-check availability
        int availableRooms = bookingService.getAvailableRooms(
                hotel.getId(),
                request.getRoomType(),
                request.getCheckIn(),
                request.getCheckOut()
        );

        if (availableRooms < request.getRooms()) {
            model.addAttribute("error",
                    "Selected rooms are no longer available. Please try again.");
            return "redirect:/users/hotel/" + hotel.getId();
        }

        // 4️⃣ Calculate nights
        long nights = ChronoUnit.DAYS.between(
                request.getCheckIn(),
                request.getCheckOut()
        );

        if (nights <= 0) {
            model.addAttribute("error", "Invalid date selection.");
            return "redirect:/users/hotel/" + hotel.getId();
        }

        // 5️⃣ Get room price
        double roomPrice = hotelService.getRoomPrice(
                hotel.getId(), request.getRoomType());

        double baseAmount;
        double extraGuestCharge = 0.0;

        // -------------------------------
        // 🛏️ DORMITORY LOGIC (price per guest)
        // -------------------------------
        if ("dormitory".equalsIgnoreCase(request.getRoomType())) {

            baseAmount = roomPrice
                    * request.getGuests()
                    * nights;

        }
        // -------------------------------
        // 🏨 NORMAL ROOM LOGIC
        // -------------------------------
        else {

            int rooms = request.getRooms();
            int guests = request.getGuests();

            // Max 3 guests per room
            if (guests > rooms * 3) {
                model.addAttribute("error",
                        "Maximum 3 guests allowed per room.");
                return "redirect:/users/hotel/" + hotel.getId();
            }

            // Base price (2 guests included)
            baseAmount = roomPrice * rooms * nights;

            int includedGuests = rooms * 2;
            int extraGuests = Math.max(guests - includedGuests, 0);

            extraGuestCharge =
                    extraGuests * (roomPrice * 0.5) * nights;
        }

        // 6️⃣ GST (5%)
        double gst = (baseAmount + extraGuestCharge) * 0.05;
        double totalAmount = baseAmount + extraGuestCharge + gst;

        // 7️⃣ Create Booking entity (NO ROOM ALLOCATION HERE)
        Booking booking = new Booking();
        booking.setUser(user);
        booking.setHotel(hotel);
        booking.setOwner(hotel.getOwner());

        booking.setRoomType(request.getRoomType());
        booking.setNoOfRooms(request.getRooms());
        booking.setCheckIn(request.getCheckIn());
        booking.setCheckOut(request.getCheckOut());

        booking.setGuestName(request.getGuestName());
        booking.setGuestEmail(request.getGuestEmail());
        booking.setGuestPhone(request.getGuestPhone());
        booking.setGuests(request.getGuests());

        // ===============================
        // ✅ CRITICAL FIX (PRICE SNAPSHOT)
        // ===============================
        booking.setPricePerNight(roomPrice);
        booking.setBaseAmount(Math.round(baseAmount + extraGuestCharge));
        booking.setGstAmount(Math.round(gst));
        booking.setTotalAmount(Math.round(totalAmount));
        booking.setPaymentMode(paymentMode);

        // 8️⃣ Booking status
        booking.setStatus(
                "HOTEL".equalsIgnoreCase(paymentMode)
                        ? "CONFIRMED"
                        : "PENDING_PAYMENT"
        );

        bookingRepository.save(booking);

        if ("ONLINE".equalsIgnoreCase(paymentMode)) {
            return "redirect:/users/payment/" + booking.getId();
        }

        // 9️⃣ Redirect to success page
        return "redirect:/users/booking/success/" + booking.getId();
    }






    @GetMapping("/booking/success/{id}")
    public String bookingSuccess(@PathVariable Long id, Model model) {

        Booking booking = bookingRepository.findById(id).orElse(null);

        if (booking == null) {
            return "redirect:/users/home";
        }

        model.addAttribute("booking", booking);
        return "booking_success";
    }


    	    @GetMapping("/bookings")
    	    public String userBookings(HttpSession session, Model model) {

    	        User user = (User) session.getAttribute("user");
    	        if (user == null) {
    	            return "redirect:/users/login";
    	        }

    	        List<Booking> bookings = bookingService.findByUser(user);
    	        model.addAttribute("bookings", bookings);

    	        return "users/user_bookings";

    	    }

}