package demo.TruLodge_1.User;

import java.time.LocalDate;

import demo.TruLodge_1.Owner.Hotel;
import demo.TruLodge_1.Owner.Owner;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

@Entity
@Table(name = "bookings")
public class Booking {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /* ================= RELATIONS ================= */

    @ManyToOne
    private User user;

    @ManyToOne
    private Hotel hotel;

    @ManyToOne
    private Owner owner;

    /* ================= BOOKING STATUS ================= */

    private String status;        // CONFIRMED, PENDING_PAYMENT, CANCELLED
    private String paymentMode;   // HOTEL / ONLINE

    /* ================= GUEST DETAILS ================= */

    private String guestName;
    private String guestPhone;
    private String guestEmail;

    // 🔥 ADD THIS (NUMBER OF GUESTS)
    @Column(name = "guests")
    private int guests;

    /* ================= ROOM & DATE DETAILS ================= */

    private String roomType;      // single, double, dormitory, etc.
    private int noOfRooms;

    private LocalDate checkIn;
    private LocalDate checkOut;

    /* ================= PRICING ================= */
    @Column(nullable = false)
    private double pricePerNight;
    @Column(nullable = false)
    private double baseAmount;

    @Column(nullable = false)
    private double gstAmount;
    @Column(name = "total_amount")
    private double totalAmount;
    private String paymentId;
    @Column(name = "razorpay_payment_id")
    private String razorpayPaymentId;

    @Column(nullable = false)
    private boolean refundRequired = false;

    private LocalDate cancelledAt;

    /* ================= OPTIONAL (FUTURE USE) ================= */

    @Column(name = "room_number")
    private String roomNumber; // assigned at check-in (optional)

    /* ================= CONSTRUCTORS ================= */

    public Booking() {}

    /* ================= GETTERS & SETTERS ================= */

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public User getUser() {
        return user;
    }

    public void setUser(User user) {
        this.user = user;
    }

    public Hotel getHotel() {
        return hotel;
    }

    public void setHotel(Hotel hotel) {
        this.hotel = hotel;
    }

    public Owner getOwner() {
        return owner;
    }

    public void setOwner(Owner owner) {
        this.owner = owner;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getPaymentMode() {
        return paymentMode;
    }

    public void setPaymentMode(String paymentMode) {
        this.paymentMode = paymentMode;
    }

    public String getGuestName() {
        return guestName;
    }

    public void setGuestName(String guestName) {
        this.guestName = guestName;
    }

    public String getGuestPhone() {
        return guestPhone;
    }

    public void setGuestPhone(String guestPhone) {
        this.guestPhone = guestPhone;
    }

    public String getGuestEmail() {
        return guestEmail;
    }

    public void setGuestEmail(String guestEmail) {
        this.guestEmail = guestEmail;
    }

    // 🔥 GUEST COUNT GETTER & SETTER
    public int getGuests() {
        return guests;
    }

    public void setGuests(int guests) {
        this.guests = guests;
    }

    public String getRoomType() {
        return roomType;
    }

    public void setRoomType(String roomType) {
        this.roomType = roomType;
    }

    public int getNoOfRooms() {
        return noOfRooms;
    }

    public void setNoOfRooms(int noOfRooms) {
        this.noOfRooms = noOfRooms;
    }

    public LocalDate getCheckIn() {
        return checkIn;
    }

    public void setCheckIn(LocalDate checkIn) {
        this.checkIn = checkIn;
    }

    public LocalDate getCheckOut() {
        return checkOut;
    }

    public void setCheckOut(LocalDate checkOut) {
        this.checkOut = checkOut;
    }

    public double getTotalAmount() {
        return totalAmount;
    }

    public void setTotalAmount(double totalAmount) {
        this.totalAmount = totalAmount;
    }

    public String getRoomNumber() {
        return roomNumber;
    }

    public void setRoomNumber(String roomNumber) {
        this.roomNumber = roomNumber;
    }

	public String getPaymentId() {
		return paymentId;
	}

	public void setPaymentId(String paymentId) {
		this.paymentId = paymentId;
	}
	public String getRazorpayPaymentId() {
	    return razorpayPaymentId;
	}

	public void setRazorpayPaymentId(String razorpayPaymentId) {
	    this.razorpayPaymentId = razorpayPaymentId;
	}
	public boolean isRefundRequired() {
	    return refundRequired;
	}

	public void setRefundRequired(boolean refundRequired) {
	    this.refundRequired = refundRequired;
	}

	public LocalDate getCancelledAt() {
	    return cancelledAt;
	}

	public void setCancelledAt(LocalDate cancelledAt) {
	    this.cancelledAt = cancelledAt;
	}

	public double getPricePerNight() {
		return pricePerNight;
	}

	public void setPricePerNight(double pricePerNight) {
		this.pricePerNight = pricePerNight;
	}

	public double getBaseAmount() {
		return baseAmount;
	}

	public void setBaseAmount(double baseAmount) {
		this.baseAmount = baseAmount;
	}

	public double getGstAmount() {
		return gstAmount;
	}

	public void setGstAmount(double gstAmount) {
		this.gstAmount = gstAmount;
	}


}
