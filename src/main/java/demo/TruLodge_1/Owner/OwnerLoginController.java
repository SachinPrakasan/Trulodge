package demo.TruLodge_1.Owner;


import java.io.IOException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import demo.TruLodge_1.User.Booking;
import demo.TruLodge_1.User.BookingRepository;
import demo.TruLodge_1.User.BookingService;
import jakarta.servlet.http.HttpSession;

@Controller
@RequestMapping("/owners")
public class OwnerLoginController {
	@GetMapping("/test-upload")
	@ResponseBody
	public String testUpload() {
	    return "UPLOAD OK";
	}

    private static final int ROOM_CALENDAR_DAYS = 20;

    @Autowired private OwnerService ownerService;
    @Autowired private HotelService hotelService;
    @Autowired private BookingService bookingService;
    @Autowired private RoomService roomService;
    @Autowired private RoomBlockService roomBlockService;
    @Autowired private HotelRepository hotelRepository;
    @Autowired private RoomRepository roomRepository;
    @Autowired private HotelPhotoRepository hotelPhotoRepository;
    @Autowired
    private HotelPhotoService hotelPhotoService;
    @Autowired private BookingRepository bookingRepository;


    // ======= AUTH =======
    @GetMapping("/login")
    public String showLoginPage() { return "owner_login"; }

    @PostMapping("/login")
    public String loginOwner(@RequestParam String email,
                             @RequestParam String password,
                             HttpSession session,
                             Model model) {
        Owner owner = ownerService.findByEmail(email);
        if (owner != null && owner.getPassword().equals(password)) {
            if (!"APPROVED".equals(owner.getStatus())) {
                model.addAttribute("error", "Your account is pending approval by Admin");
                return "owner_login";
            }
            session.setAttribute("owner", owner);
            return "redirect:/owners/home";
        }
        model.addAttribute("error", "Invalid email or password");
        return "owner_login";
    }

    @GetMapping("/logout")
    public String logoutOwner(HttpSession session) {
        session.invalidate();
        return "redirect:/owners/login";
    }

    // ======= HOME =======
    @GetMapping("/home")
    public String ownerHome(HttpSession session, Model model) {

        Owner owner = (Owner) session.getAttribute("owner");
        if (owner == null) {
            return "redirect:/owners/login";
        }

        model.addAttribute("owner", owner);

        List<Hotel> hotels = hotelService.findByOwner(owner);
        model.addAttribute("hotels", hotels);

        int totalRooms = 0, bookedRooms = 0, maintenanceRooms = 0, unavailableRooms = 0;
        for (Hotel h : hotels) {
            totalRooms += h.getNumberOfRooms();
            bookedRooms += h.getBookedRooms();
            maintenanceRooms += h.getMaintenanceRooms();
            unavailableRooms += h.getUnavailableRooms();
        }

        int vacantRooms = totalRooms - (bookedRooms + maintenanceRooms + unavailableRooms);

        model.addAttribute("totalRooms", totalRooms);
        model.addAttribute("bookedRooms", bookedRooms);
        model.addAttribute("vacantRooms", vacantRooms);
        model.addAttribute("maintenanceRooms", maintenanceRooms);
        model.addAttribute("unavailableRooms", unavailableRooms);

        // ================= NEW: BOOKING BADGE LOGIC =================
        List<Booking> bookings = bookingService.findByOwner(owner);
        int bookingCount = bookings.size();

        Boolean bookingSeen = (Boolean) session.getAttribute("bookingSeen");
        if (Boolean.TRUE.equals(bookingSeen)) {
            bookingCount = 0;
        }

        model.addAttribute("bookingCount", bookingCount);
        // ============================================================

        return "owner_home";
    }


    // ======= PROFILE =======
    @GetMapping("/hotel-profile/add")
    public String showAddHotelPage(HttpSession session) {

        Owner owner = (Owner) session.getAttribute("owner");
        if (owner == null) {
            return "redirect:/owners/login";
        }

        return "hotel_add"; // your HTML file
    }

    @PostMapping("/hotel-profile/add")
    public String addHotel(@RequestParam String name,
                           @RequestParam String address,
                           @RequestParam String checkInTime,
                           @RequestParam String checkOutTime,
                           @RequestParam(required = false) String location,
                           @RequestParam(required = false) String description,
                           @RequestParam List<String> roomTypes,
                           @RequestParam List<Integer> roomCounts,
                           @RequestParam List<Double> roomPrices,
                           HttpSession session,
                           RedirectAttributes ra) {

        Owner owner = (Owner) session.getAttribute("owner");
        if (owner == null) {
			return "redirect:/owners/login";
		}

        Hotel hotel = new Hotel();
        hotel.setName(name);
        hotel.setAddress(address);
        hotel.setCheckInTime(checkInTime);
        hotel.setCheckOutTime(checkOutTime);
        hotel.setLocation(location);
        hotel.setDescription(description);
        hotel.setOwner(owner);

        int totalRooms = 0;
        for (Integer c : roomCounts) {
            totalRooms += c;
        }

        hotel.setRoomCategories(roomTypes);
        hotel.setRoomCounts(roomCounts);
        hotel.setRoomPrices(roomPrices);
        hotel.setNumberOfRooms(totalRooms);

        hotelService.saveHotel(hotel);

        ra.addFlashAttribute("success", "Hotel added successfully");
        return "redirect:/owners/home";
    }


    @GetMapping("/profile")
    public String ownerProfile(HttpSession session, Model model) {
        Owner owner = (Owner) session.getAttribute("owner");
        if (owner == null) {
			return "redirect:/owners/login";
		}
        model.addAttribute("owner", owner);
        return "owner_profile_view";
    }

    @GetMapping("/profile/edit")
    public String editOwnerProfile(HttpSession session, Model model) {
        Owner owner = (Owner) session.getAttribute("owner");
        if (owner == null) {
			return "redirect:/owners/login";
		}
        model.addAttribute("owner", owner);
        return "owner_profile_edit";
    }

 // ================= EDIT HOTEL =================
    @GetMapping("/hotel-profile/edit/{id}")
    public String editHotel(@PathVariable Long id, HttpSession session, Model model) {

        Owner owner = (Owner) session.getAttribute("owner");
        if (owner == null) {
			return "redirect:/owners/login";
		}

        Hotel hotel = hotelService.findById(id);
        if (hotel == null || !hotel.getOwner().getId().equals(owner.getId())) {
			return "redirect:/owners/home";
		}

        model.addAttribute("hotel", hotel);
        model.addAttribute("photos", hotelPhotoService.findByHotelId(id));
        return "hotel_edit";
    }

    @PostMapping("/hotel-profile/edit")

    public String updateHotel(@RequestParam Long id,
                              @RequestParam String name,
                              @RequestParam String address,
                              @RequestParam String checkInTime,
                              @RequestParam String checkOutTime,
                              @RequestParam(required = false) String location,
                              @RequestParam(required = false) String description,
                              @RequestParam(required = false) List<String> roomTypes,
                              @RequestParam(required = false) List<Integer> roomCounts,
                              @RequestParam(required = false) List<Double> roomPrices,
                              @RequestParam(required = false) MultipartFile[] photos,
                              HttpSession session,
                              RedirectAttributes ra) {

        Owner owner = (Owner) session.getAttribute("owner");
        if (owner == null) {
			return "redirect:/owners/login";
		}

        Hotel hotel = hotelService.findById(id);
        if (hotel == null || !hotel.getOwner().getId().equals(owner.getId())) {
			return "redirect:/owners/home";
		}

        hotel.setName(name);
        hotel.setAddress(address);
        hotel.setCheckInTime(checkInTime);
        hotel.setCheckOutTime(checkOutTime);
        hotel.setLocation(location);
        hotel.setDescription(description);

        // Recalculate rooms
        int total = 0;
        List<String> cats = new ArrayList<>();
        List<Integer> counts = new ArrayList<>();
        List<Double> prices = new ArrayList<>();

        if (roomTypes != null) {
            for (int i = 0; i < roomTypes.size(); i++) {
                if (roomTypes.get(i) == null || roomTypes.get(i).isBlank()) {
					continue;
				}
                int c = roomCounts.get(i);
                cats.add(roomTypes.get(i).toLowerCase());
                counts.add(c);
                prices.add(roomPrices.get(i));
                total += c;
            }
        }

        hotel.setRoomCategories(cats);
        hotel.setRoomCounts(counts);
        hotel.setRoomPrices(prices);
        hotel.setNumberOfRooms(total);

        hotelService.saveHotel(hotel);

        // Save photos safely
        if (photos != null) {
            for (MultipartFile file : photos) {
                if (file != null && !file.isEmpty()) {
                    hotelPhotoService.savePhoto(hotel, file);
                }
            }
        }

        ra.addFlashAttribute("success", "Hotel updated successfully");
        return "redirect:/owners/hotel-profile/details/" + id;
    }

    // ================= HOTEL DETAILS =================
    @GetMapping("/hotel-profile/details/{id}")
    public String hotelDetails(@PathVariable Long id,
                               HttpSession session,
                               Model model) {

        Owner owner = (Owner) session.getAttribute("owner");
        if (owner == null) {
			return "redirect:/owners/login";
		}

        Hotel hotel = hotelService.findById(id);
        if (hotel == null || !hotel.getOwner().getId().equals(owner.getId())) {
            return "redirect:/owners/home";
        }

        model.addAttribute("hotel", hotel);
        model.addAttribute("photos", hotelPhotoService.findByHotelId(id));

        return "owners/hotel_details"; // ✅ FIXED
    }

    @PostMapping("/hotel-profile/details/{id}/upload")
    public String uploadHotelPhoto(@PathVariable Long id,
                                   @RequestParam("photo") MultipartFile photo,
                                   HttpSession session) throws IOException {

        Owner owner = (Owner) session.getAttribute("owner");
        if (owner == null) {
			return "redirect:/owners/login";
		}

        Hotel hotel = hotelService.findById(id);
        if (hotel == null || !hotel.getOwner().getId().equals(owner.getId())) {
            return "redirect:/owners/home";
        }

        if (!photo.isEmpty()) {
            hotelPhotoService.savePhoto(hotel, photo);
        }

        return "redirect:/owners/hotel-profile/details/" + id;
    }



    // ================= PHOTO ACTIONS =================
    @PostMapping("/hotel-photo/delete/{photoId}")
    public String deletePhoto(@PathVariable Long photoId,
                              @RequestParam Long hotelId) {
        hotelPhotoService.deletePhoto(photoId);
        return "redirect:/owners/hotel-profile/details/" + hotelId;
    }

    @PostMapping("/hotel-photo/cover/{photoId}")
    public String setCover(@PathVariable Long photoId,
                           @RequestParam Long hotelId) {
        hotelPhotoService.setCoverPhoto(hotelId, photoId);
        return "redirect:/owners/hotel-profile/details/" + hotelId;
    }





    // ======= ROOM GENERATION (idempotent) =======
    // Only add missing room numbers; does not create duplicates. Normalizes stored roomType.
    @PostMapping("/hotel-profile/rooms/generate/{hotelId}")
    public String generateRooms(@PathVariable Long hotelId) {

        Hotel hotel = hotelRepository.findById(hotelId).orElse(null);
        if (hotel == null) {
			return "redirect:/owners/home";
		}

        // DELETE old rooms
        List<Room> oldRooms = roomRepository.findByHotelId(hotelId);
        roomRepository.deleteAll(oldRooms);

        // GENERATE rooms
        for (int i = 0; i < hotel.getRoomCategories().size(); i++) {

            String type = hotel.getRoomCategories().get(i).toLowerCase(); // FIXED

            int count = hotel.getRoomCounts().get(i);
            int floor = i + 1;

            for (int j = 1; j <= count; j++) {
                Room r = new Room();
                r.setHotel(hotel);
                r.setRoomType(type);
                r.setRoomNumber(String.valueOf(floor * 100 + j));
                roomRepository.save(r);
            }
        }

        return "redirect:/owners/hotel-profile/" + hotelId + "/rooms";
    }


    // ======= VIEW ROOMS (build roomIdMap for clickable buttons) =======
    @GetMapping("/hotel-profile/{hotelId}/rooms")
    public String showRoomsForHotel(@PathVariable Long hotelId,
                                    HttpSession session,
                                    Model model) {

        Owner owner = (Owner) session.getAttribute("owner");
        if (owner == null) {
			return "redirect:/owners/login";
		}

        Hotel hotel = hotelRepository.findById(hotelId).orElse(null);
        if ((hotel == null) || !hotel.getOwner().getId().equals(owner.getId())) {
			return "redirect:/owners/home";
		}

        List<Room> rooms = roomRepository.findByHotelId(hotelId);

        // ✅ Group by roomType
        Map<String, List<Room>> roomsByType = new LinkedHashMap<>();

        for (Room r : rooms) {
            String type = r.getRoomType() == null ? "Unspecified" : r.getRoomType();
            roomsByType.computeIfAbsent(type, k -> new ArrayList<>()).add(r);
        }

        model.addAttribute("hotel", hotel);
        model.addAttribute("roomsByType", roomsByType);

        return "owners/room-list";
    }



    // ======= ROOM CALENDAR =======
    @GetMapping("/hotel-profile/room/{roomId}/calendar")
    public String showRoomCalendar(@PathVariable Long roomId, HttpSession session, Model model) {
        Owner owner = (Owner) session.getAttribute("owner");
        if (owner == null) {
			return "redirect:/owners/login";
		}

        Room room = roomRepository.findById(roomId).orElse(null);
        if (room == null) {
			return "redirect:/owners/home";
		}

        Hotel hotel = room.getHotel();
        if (!hotel.getOwner().getId().equals(owner.getId())) {
			return "redirect:/owners/home";
		}

        LocalDate today = LocalDate.now();
        List<String> dateList = new ArrayList<>();
        List<String> dateLabelList = new ArrayList<>();
        DateTimeFormatter labelFmt = DateTimeFormatter.ofPattern("dd-MMM");
        for (int i = 0; i < ROOM_CALENDAR_DAYS; i++) {
            LocalDate d = today.plusDays(i);
            dateList.add(d.toString());
            dateLabelList.add(d.format(labelFmt));
        }

        Map<String, String> dateStatus = new LinkedHashMap<>();
        for (String d : dateList) {
			dateStatus.put(d, "vacant");
		}

        List<RoomBlock> blocks =
                roomBlockService.findByRoomId(room.getId());

        for (RoomBlock b : blocks) {
            LocalDate s = b.getFromDate();
            LocalDate e = b.getToDate();
            LocalDate d = s;

            while (!d.isAfter(e)) {
                if (dateStatus.containsKey(d.toString())) {
                    dateStatus.put(d.toString(), "blocked");
                }
                d = d.plusDays(1);
            }
        }

        model.addAttribute("hotel", hotel);
        model.addAttribute("room", room);
        model.addAttribute("dateList", dateList);
        model.addAttribute("dateLabelList", dateLabelList);
        model.addAttribute("dateStatus", dateStatus);
        return "owners/room-calendar";
    }

    // Block a room (AJAX)
 // Block a room (AJAX)
    @PostMapping("/hotel-profile/rooms/block")
    @ResponseBody
    public Map<String, Object> blockRoom(
            @RequestParam Long roomId,
            @RequestParam String fromDate,
            @RequestParam String toDate,
            HttpSession session) {

        Map<String, Object> resp = new HashMap<>();

        Owner owner = (Owner) session.getAttribute("owner");
        if (owner == null) {
            resp.put("status", "error");
            resp.put("message", "Not logged in");
            return resp;
        }

        Room room = roomRepository.findById(roomId).orElse(null);
        if (room == null ||
            !room.getHotel().getOwner().getId().equals(owner.getId())) {
            resp.put("status", "error");
            resp.put("message", "Invalid room");
            return resp;
        }

        LocalDate from;
        LocalDate to;
        try {
            from = LocalDate.parse(fromDate);
            to = LocalDate.parse(toDate);
        } catch (Exception e) {
            resp.put("status", "error");
            resp.put("message", "Invalid date format");
            return resp;
        }

        if (from.isAfter(to)) {
            resp.put("status", "error");
            resp.put("message", "From date cannot be after To date");
            return resp;
        }

        // ✅ CHECK OVERLAP (IMPORTANT)
        List<RoomBlock> overlaps =
                roomBlockService.findOverlapping(roomId, from, to);

        // Adjust range to skip already blocked dates
        LocalDate cursor = from;

        while (!cursor.isAfter(to)) {

            boolean alreadyBlocked = false;

            for (RoomBlock b : overlaps) {
                if (!cursor.isBefore(b.getFromDate()) &&
                    !cursor.isAfter(b.getToDate())) {
                    alreadyBlocked = true;
                    break;
                }
            }

            if (!alreadyBlocked) {
                RoomBlock block = new RoomBlock();
                block.setHotel(room.getHotel());
                block.setRoom(room);
                block.setFromDate(cursor);
                block.setToDate(cursor);
                roomBlockService.save(block);
            }

            cursor = cursor.plusDays(1);
        }

        resp.put("status", "ok");
        return resp;
    }

    @PostMapping("/hotel-profile/rooms/unblock")
    @ResponseBody
    public Map<String, Object> unblockRoom(
            @RequestParam Long roomId,
            @RequestParam String fromDate,
            @RequestParam String toDate,
            HttpSession session) {

        Map<String, Object> resp = new HashMap<>();

        Owner owner = (Owner) session.getAttribute("owner");
        if (owner == null) {
            resp.put("status", "error");
            resp.put("message", "Not logged in");
            return resp;
        }

        Room room = roomRepository.findById(roomId).orElse(null);
        if (room == null ||
            !room.getHotel().getOwner().getId().equals(owner.getId())) {
            resp.put("status", "error");
            resp.put("message", "Invalid room");
            return resp;
        }

        LocalDate from = LocalDate.parse(fromDate);
        LocalDate to = LocalDate.parse(toDate);

        List<RoomBlock> blocks =
                roomBlockService.findOverlapping(roomId, from, to);

        for (RoomBlock b : blocks) {
            roomBlockService.delete(b);
        }

        resp.put("status", "ok");
        return resp;
    }



    // ======= BOOKINGS =======
    @GetMapping("/bookings")
    public String bookings(HttpSession session, Model model) {

        Owner owner = (Owner) session.getAttribute("owner");
        if (owner == null) {
            return "redirect:/owners/login";
        }

        List<Booking> bookings = bookingService.findByOwner(owner);
        model.addAttribute("bookings", bookings);

        // ✅ Mark bookings as seen
        session.setAttribute("bookingSeen", true);

        return "owners/owner_bookings";
    }

    @GetMapping("/bookings/allocate/{id}")
    public String showAllocatePage(
            @PathVariable Long id,
            HttpSession session,
            Model model) {

        Owner owner = (Owner) session.getAttribute("owner");
        if (owner == null) {
            return "redirect:/owners/login";
        }

        Booking booking = bookingRepository.findById(id).orElse(null);
        if (booking == null ||
            !booking.getHotel().getOwner().getId().equals(owner.getId())) {
            return "redirect:/owners/bookings";
        }

        // 🔥 IMPORTANT: dormitory INCLUDED
        List<Room> availableRooms =
                roomService.findAvailableRoomsForBooking(booking);

        model.addAttribute("booking", booking);
        model.addAttribute("rooms", availableRooms);

        return "owners/booking_allocate";
    }

    @PostMapping("/bookings/allocate")
    public String allocateBooking(
            @RequestParam Long bookingId,
            @RequestParam List<Long> roomIds,
            HttpSession session) {

        Owner owner = (Owner) session.getAttribute("owner");
        if (owner == null) {
            return "redirect:/owners/login";
        }

        Booking booking = bookingRepository.findById(bookingId).orElse(null);
        if (booking == null ||
            !booking.getHotel().getOwner().getId().equals(owner.getId())) {
            return "redirect:/owners/bookings";
        }

        List<Room> rooms = roomRepository.findAllById(roomIds);

        // Save allocated room / bed numbers
        String roomNumbers = rooms.stream()
                .map(Room::getRoomNumber)
                .reduce((a, b) -> a + "," + b)
                .orElse("");

        booking.setRoomNumber(roomNumbers);
        booking.setStatus("ALLOCATED");
        bookingRepository.save(booking);

        // 🔥 BLOCK IN CALENDAR (this is what you want)
        for (Room r : rooms) {
            roomBlockService.blockForBooking(booking, r);
        }

        return "redirect:/owners/bookings";
    }


    @PostMapping("/bookings/cancel/{id}")
    public String cancelBooking(
            @PathVariable Long id,
            HttpSession session) {

        Owner owner = (Owner) session.getAttribute("owner");
        if (owner == null) {
			return "redirect:/owners/login";
		}

        Booking booking = bookingRepository.findById(id).orElse(null);
        if (booking == null ||
            !booking.getHotel().getOwner().getId().equals(owner.getId())) {
            return "redirect:/owners/bookings";
        }

        // Unblock rooms ONLY if allocated
        if ("ALLOCATED".equals(booking.getStatus())) {
            roomBlockService.unblockBookingRooms(booking);
        }

        booking.setStatus("CANCELLED");
        bookingRepository.save(booking);

        return "redirect:/owners/bookings";
    }




    @PostMapping("/hotel-profile/delete/{id}")
    public String deleteHotel(@PathVariable Long id,
                              HttpSession session,
                              RedirectAttributes ra) {

        Owner owner = (Owner) session.getAttribute("owner");
        if (owner == null) {
			return "redirect:/owners/login";
		}

        Hotel hotel = hotelService.findById(id);
        if (hotel == null || !hotel.getOwner().getId().equals(owner.getId())) {
            return "redirect:/owners/home";
        }

        hotelService.deleteHotelFully(id);

        ra.addFlashAttribute("success", "Hotel deleted successfully");
        return "redirect:/owners/home";
    }




    }




