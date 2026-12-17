package edu.sdust.srb.model;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

/** JavaBean for a study room. */
public class Room implements Serializable {
    private static final long serialVersionUID = 1L;

    private String id;            // e.g. A102
    private String name;          // e.g. Group Room A102
    private String type;          // booth | group | seminar
    private String building;      // Library, Teaching Building B ...
    private int floor;
    private int capacity;
    private int area;             // m²
    private int price;            // yuan per hour
    private ArrayList<String> facilities = new ArrayList<>();   // ArrayList is Serializable
    private String description;
    private String image;         // file name in /images
    private boolean active = true;

    public Room() { }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getType() { return type; }
    public void setType(String type) { this.type = type; }

    public String getBuilding() { return building; }
    public void setBuilding(String building) { this.building = building; }

    public int getFloor() { return floor; }
    public void setFloor(int floor) { this.floor = floor; }

    public int getCapacity() { return capacity; }
    public void setCapacity(int capacity) { this.capacity = capacity; }

    public int getArea() { return area; }
    public void setArea(int area) { this.area = area; }

    public int getPrice() { return price; }
    public void setPrice(int price) { this.price = price; }

    public List<String> getFacilities() { return facilities; }
    public void setFacilities(List<String> facilities) { this.facilities = new ArrayList<>(facilities); }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public String getImage() { return image; }
    public void setImage(String image) { this.image = image; }

    public boolean isActive() { return active; }
    public void setActive(boolean active) { this.active = active; }

    /* ---- derived, read-only properties used by the JSPs ---- */

    public String getTypeLabel() {
        if ("booth".equals(type)) return "Booth";
        if ("group".equals(type)) return "Group";
        if ("seminar".equals(type)) return "Seminar";
        return type;
    }

    public String getLocation() { return building + ", " + floor + "F"; }

    /** Facilities as "a; b; c" for the admin edit form. */
    public String getFacilitiesText() { return String.join("; ", facilities); }

    public boolean hasFacility(String f) {
        for (String x : facilities) {
            if (x.equalsIgnoreCase(f)) return true;
        }
        return false;
    }
}
