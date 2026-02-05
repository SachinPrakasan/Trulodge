package demo.TruLodge_1.Owner;

import java.util.ArrayList;
import java.util.List;

import jakarta.persistence.CollectionTable;
import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.Transient;

@Entity
@Table(name = "hotels")
public class Hotel {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String name;
    private String address;
    private String location;

    private String checkInTime;
    private String checkOutTime;

    private int numberOfRooms;

    // stats
    private int bookedRooms = 0;
    private int vacantRooms = 0;
    private int maintenanceRooms = 0;
    private int unavailableRooms = 0;

    @ElementCollection
    @CollectionTable(
        name = "hotel_room_categories",
        joinColumns = @JoinColumn(name = "hotel_id")
    )
    @Column(name = "category")
    private List<String> roomCategories = new ArrayList<>();

    @ElementCollection
    @CollectionTable(
        name = "hotel_room_counts",
        joinColumns = @JoinColumn(name = "hotel_id")
    )
    @Column(name = "count_value")
    private List<Integer> roomCounts = new ArrayList<>();

    @ElementCollection
    @CollectionTable(
        name = "hotel_room_prices",
        joinColumns = @JoinColumn(name = "hotel_id")
    )
    @Column(name = "price_value")
    private List<Double> roomPrices = new ArrayList<>();

    @ManyToOne
    private Owner owner;

    @Column(columnDefinition = "TEXT")
    private String description;

    // ================= TRANSIENT HELPERS =================

    @Transient
    public Double getMinPrice() {
        if (roomPrices == null || roomPrices.isEmpty()) {
            return null;
        }
        return roomPrices.stream()
                .filter(p -> p != null)
                .min(Double::compareTo)
                .orElse(null);
    }

    // ================= GETTERS / SETTERS =================

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getAddress() { return address; }
    public void setAddress(String address) { this.address = address; }

    public String getLocation() { return location; }
    public void setLocation(String location) { this.location = location; }

    public String getCheckInTime() { return checkInTime; }
    public void setCheckInTime(String checkInTime) { this.checkInTime = checkInTime; }

    public String getCheckOutTime() { return checkOutTime; }
    public void setCheckOutTime(String checkOutTime) { this.checkOutTime = checkOutTime; }

    public int getNumberOfRooms() { return numberOfRooms; }
    public void setNumberOfRooms(int numberOfRooms) { this.numberOfRooms = numberOfRooms; }

    public int getBookedRooms() { return bookedRooms; }
    public void setBookedRooms(int bookedRooms) { this.bookedRooms = bookedRooms; }

    public int getVacantRooms() { return vacantRooms; }
    public void setVacantRooms(int vacantRooms) { this.vacantRooms = vacantRooms; }

    public int getMaintenanceRooms() { return maintenanceRooms; }
    public void setMaintenanceRooms(int maintenanceRooms) { this.maintenanceRooms = maintenanceRooms; }

    public int getUnavailableRooms() { return unavailableRooms; }
    public void setUnavailableRooms(int unavailableRooms) { this.unavailableRooms = unavailableRooms; }

    public List<String> getRoomCategories() { return roomCategories; }
    public void setRoomCategories(List<String> roomCategories) { this.roomCategories = roomCategories; }

    public List<Integer> getRoomCounts() { return roomCounts; }
    public void setRoomCounts(List<Integer> roomCounts) { this.roomCounts = roomCounts; }

    public List<Double> getRoomPrices() { return roomPrices; }
    public void setRoomPrices(List<Double> roomPrices) { this.roomPrices = roomPrices; }

    public Owner getOwner() { return owner; }
    public void setOwner(Owner owner) { this.owner = owner; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
}