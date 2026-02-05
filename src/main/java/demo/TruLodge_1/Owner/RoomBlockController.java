package demo.TruLodge_1.Owner;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.RestController;

import jakarta.servlet.http.HttpSession;

@RestController
@RequestMapping("/owners")
public class RoomBlockController {

    @Autowired private RoomBlockService roomBlockService;
    @Autowired private HotelService hotelService;
    @Autowired
    private RoomRepository roomRepository;


 // Block multiple dates for a room (single-day blocks; skips overlaps)
    @PostMapping("/hotel-profile/rooms/block-multiple")
    @ResponseBody
    public Map<String, Object> blockMultipleDates(
            @RequestParam Long roomId,
            @RequestParam List<String> dates,
            HttpSession session) {

        Map<String, Object> resp = new HashMap<>();

        try {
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

            for (String ds : dates) {
                LocalDate d;
                try {
                    d = LocalDate.parse(ds);
                } catch (Exception ex) {
                    continue; // skip invalid date
                }

                LocalDate from = d;
                LocalDate to = d;

                // ✅ overlap check using ROOM
                List<RoomBlock> overlaps =
                        roomBlockService.findOverlapping(room.getId(), from, to);

                if (overlaps != null && !overlaps.isEmpty()) {
                    continue;
                }

                RoomBlock b = new RoomBlock();
                b.setHotel(room.getHotel());
                b.setRoom(room);
                b.setFromDate(from);
                b.setToDate(to);

                roomBlockService.save(b);
            }

            resp.put("status", "ok");
            return resp;

        } catch (Exception ex) {
            resp.put("status", "error");
            resp.put("message", ex.getMessage());
            return resp;
        }
    }

    // Unblock multiple dates for a room (deletes any blocks containing those dates)
    @PostMapping("/hotel-profile/rooms/unblock-multiple")
    @ResponseBody
    public Map<String, Object> unblockMultipleDates(
            @RequestParam Long hotelId,
            @RequestParam Long roomId,
            @RequestParam List<String> dates,
            HttpSession session) {

        Map<String, Object> resp = new HashMap<>();

        try {
            Owner owner = (Owner) session.getAttribute("owner");
            if (owner == null) {
                resp.put("status", "error");
                resp.put("message", "Not logged in");
                return resp;
            }

            Hotel hotel = hotelService.findById(hotelId);
            if (hotel == null || !hotel.getOwner().getId().equals(owner.getId())) {
                resp.put("status", "error");
                resp.put("message", "Invalid hotel");
                return resp;
            }

            // 🔹 Load room (THIS WAS MISSING EARLIER)
            Room room = roomRepository.findById(roomId).orElse(null);
            if (room == null || !room.getHotel().getId().equals(hotelId)) {
                resp.put("status", "error");
                resp.put("message", "Invalid room");
                return resp;
            }

            // 🔹 Unblock each selected date
            for (String ds : dates) {
                LocalDate d;
                try {
                    d = LocalDate.parse(ds);
                } catch (Exception ex) {
                    continue; // skip invalid date
                }

                // find blocks that overlap this single date
                List<RoomBlock> blocks =
                        roomBlockService.findOverlapping(room.getId(), d, d);

                if (blocks != null && !blocks.isEmpty()) {
                    for (RoomBlock b : blocks) {
                        roomBlockService.delete(b);
                    }
                }
            }

            resp.put("status", "ok");
            return resp;

        } catch (Exception ex) {
            resp.put("status", "error");
            resp.put("message", ex.getMessage());
            return resp;
        }
    }
}
