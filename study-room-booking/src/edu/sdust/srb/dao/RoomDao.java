package edu.sdust.srb.dao;

import edu.sdust.srb.model.Room;
import edu.sdust.srb.util.CsvUtil;

import java.io.File;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeSet;

/**
 * Data access for rooms.csv:
 * id,name,type,building,floor,capacity,area,price,facilities,description,image,active
 * (facilities are separated by ";").
 */
public class RoomDao {
    private final CsvFile csv;
    private final Map<String, Room> rooms = new LinkedHashMap<>();

    public RoomDao(File dataDir) {
        csv = new CsvFile(new File(dataDir, "rooms.csv"),
                "id,name,type,building,floor,capacity,area,price,facilities,description,image,active");
        for (List<String> f : csv.readAll()) {
            Room r = new Room();
            r.setId(f.get(0));
            r.setName(f.get(1));
            r.setType(f.get(2));
            r.setBuilding(f.get(3));
            r.setFloor(Integer.parseInt(f.get(4)));
            r.setCapacity(Integer.parseInt(f.get(5)));
            r.setArea(Integer.parseInt(f.get(6)));
            r.setPrice(Integer.parseInt(f.get(7)));
            r.setFacilities(splitFacilities(f.get(8)));
            r.setDescription(f.get(9));
            r.setImage(f.get(10));
            r.setActive(Boolean.parseBoolean(f.get(11)));
            rooms.put(r.getId(), r);
        }
    }

    public static List<String> splitFacilities(String text) {
        List<String> out = new ArrayList<>();
        if (text == null) return out;
        for (String s : text.split(";")) {
            if (!s.isBlank()) out.add(s.trim());
        }
        return out;
    }

    public synchronized List<Room> findAll() { return new ArrayList<>(rooms.values()); }

    public synchronized Room findById(String id) { return id == null ? null : rooms.get(id.trim().toUpperCase()); }

    public synchronized List<String> buildings() {
        TreeSet<String> set = new TreeSet<>();
        for (Room r : rooms.values()) set.add(r.getBuilding());
        return new ArrayList<>(set);
    }

    /**
     * Filters the active rooms. Every argument is optional (null or empty = no filter).
     * @param types      booth / group / seminar
     * @param facilities every facility listed must be present
     * @param sort       price | capacity | name
     */
    public synchronized List<Room> search(String q, String building, String[] types, String[] facilities,
                                          int maxPrice, int people, String sort) {
        List<Room> out = new ArrayList<>();
        for (Room r : rooms.values()) {
            if (!r.isActive()) continue;
            if (q != null && !q.isBlank()) {
                String needle = q.trim().toLowerCase();
                if (!(r.getId().toLowerCase().contains(needle) || r.getName().toLowerCase().contains(needle)
                        || r.getBuilding().toLowerCase().contains(needle))) continue;
            }
            if (building != null && !building.isBlank() && !r.getBuilding().equals(building)) continue;
            if (types != null && types.length > 0 && !Arrays.asList(types).contains(r.getType())) continue;
            if (facilities != null) {
                boolean all = true;
                for (String f : facilities) all &= r.hasFacility(f);
                if (!all) continue;
            }
            if (maxPrice > 0 && r.getPrice() > maxPrice) continue;
            if (people > 0 && r.getCapacity() < people) continue;
            out.add(r);
        }
        if ("price".equals(sort)) out.sort(Comparator.comparingInt(Room::getPrice));
        else if ("capacity".equals(sort)) out.sort(Comparator.comparingInt(Room::getCapacity).reversed());
        else if ("name".equals(sort)) out.sort(Comparator.comparing(Room::getName));
        return out;
    }

    /** Adds a new room or replaces the one with the same id. */
    public synchronized void save(Room r) {
        rooms.put(r.getId(), r);
        write();
    }

    private void write() {
        List<String> lines = new ArrayList<>();
        for (Room r : rooms.values()) {
            lines.add(CsvUtil.toLine(r.getId(), r.getName(), r.getType(), r.getBuilding(), r.getFloor(),
                    r.getCapacity(), r.getArea(), r.getPrice(), String.join(";", r.getFacilities()),
                    r.getDescription(), r.getImage(), r.isActive()));
        }
        csv.writeAll(lines);
    }
}
