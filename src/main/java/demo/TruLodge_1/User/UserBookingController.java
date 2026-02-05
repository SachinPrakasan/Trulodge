package demo.TruLodge_1.User;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import com.itextpdf.text.Document;
import com.itextpdf.text.Paragraph;
import com.itextpdf.text.pdf.PdfWriter;

import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

@Controller
@RequestMapping("/users")
public class UserBookingController {

    @Autowired
    private BookingRepository bookingRepository;

    // ================= VIEW INVOICE =================
    @GetMapping("/bookings/invoice/{id}")
    public String viewInvoice(@PathVariable Long id,
                              HttpSession session,
                              Model model) {

        User user = (User) session.getAttribute("user");
        if (user == null) {
            return "redirect:/users/login";
        }

        Booking booking = bookingRepository.findById(id).orElse(null);

        if (booking == null
                || booking.getUser() == null
                || !booking.getUser().getId().equals(user.getId())) {
            return "redirect:/users/bookings";
        }

        long nights = ChronoUnit.DAYS.between(
                booking.getCheckIn(),
                booking.getCheckOut()
        );

        model.addAttribute("booking", booking);
        model.addAttribute("nights", nights);

        return "users/invoice";
    }



    // ================= DOWNLOAD INVOICE PDF =================
    @GetMapping("/bookings/invoice/pdf/{id}")
    public void downloadInvoicePdf(@PathVariable Long id,
                                   HttpSession session,
                                   HttpServletResponse response) throws Exception {

        User user = (User) session.getAttribute("user");
        Booking booking = bookingRepository.findById(id).orElse(null);

        if (booking == null || user == null ||
            booking.getUser() == null ||
            !booking.getUser().getId().equals(user.getId())) {
            return;
        }

        response.setContentType("application/pdf");
        response.setHeader(
                "Content-Disposition",
                "attachment; filename=invoice_" + booking.getId() + ".pdf"
        );

        Document document = new Document();
        PdfWriter.getInstance(document, response.getOutputStream());
        document.open();

        document.add(new Paragraph("TruLodge - Booking Invoice\n\n"));
        document.add(new Paragraph("Booking ID: " + booking.getId()));
        document.add(new Paragraph("Hotel: " + booking.getHotel().getName()));
        document.add(new Paragraph("Room Type: " + booking.getRoomType()));
        document.add(new Paragraph("Check-in: " + booking.getCheckIn()));
        document.add(new Paragraph("Check-out: " + booking.getCheckOut()));
        document.add(new Paragraph("Guests: " + booking.getGuests()));
        document.add(new Paragraph("Total Amount: ₹" + booking.getTotalAmount()));

        document.close();
    }

    @GetMapping("/users/booking/success/{id}")
    public String bookingSuccess(
            @PathVariable Long id,
            HttpSession session,
            Model model
    ) {
        User user = (User) session.getAttribute("user");
        if (user == null) {
            return "redirect:/users/login";
        }

        Booking booking = bookingRepository.findById(id).orElse(null);

        if (booking == null || !booking.getUser().getId().equals(user.getId())) {
            return "redirect:/users/home";
        }

        model.addAttribute("booking", booking);
        return "booking_success";
    }
    @PostMapping("/bookings/cancel/{id}")
    public String cancelBooking(
            @PathVariable Long id,
            HttpSession session
    ) {
        User user = (User) session.getAttribute("user");
        if (user == null) {
            return "redirect:/users/login";
        }

        Booking booking = bookingRepository.findById(id).orElse(null);
        if (booking == null || !booking.getUser().getId().equals(user.getId()) || "CANCELLED".equals(booking.getStatus())) {
            return "redirect:/users/bookings";
        }

        booking.setStatus("CANCELLED");
        booking.setCancelledAt(LocalDate.now());

        if ("ONLINE".equals(booking.getPaymentMode())) {
            booking.setRefundRequired(true);
        }

        bookingRepository.save(booking);

        return "redirect:/users/bookings";
    }


}
