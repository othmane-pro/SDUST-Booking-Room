package edu.sdust.srb.dao;

import edu.sdust.srb.model.Booking;
import edu.sdust.srb.util.CsvUtil;

import java.io.File;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/**
 * Data access for bookings.csv:
 * id,username,roomId,date,startHour,hours,people,purpose,note,total,status,createdAt
 */
public class BookingDao {
    private static final DateTimeFormatter ID_DAY = DateTimeFormatter.ofPattern("yyyyMMdd");

    private final CsvFile csv;
    private final List<Booking> bookings = new ArrayList<>();

    public BookingDao(File dataDir) {
        csv = new CsvFile(new File(dataDir, "bookings.csv"),
                "id,username,roomId,date,startHour,hours,people,purpose,note,total,status,createdAt");
        if (!csv.exists()) {
            seedDemoData();
            return;
        }
        for (List<String> f : csv.readAll()) {
            Booking b = new Booking();
            b.setId(f.get(0));
            b.setUsername(f.get(1));
            b.setRoomId(f.get(2));
            b.setDate(LocalDate.parse(f.get(3)));
            b.setStartHour(Integer.parseInt(f.get(4)));
            b.setHours(Integer.parseInt(f.get(5)));
            b.setPeople(Integer.parseInt(f.get(6)));
            b.setPurpose(f.get(7));
            b.setNote(f.get(8));
            b.setTotal(Integer.parseInt(f.get(9)));
            b.setStatus(f.get(10));
            b.setCreatedAt(LocalDateTime.parse(f.get(11)));
            bookings.add(b);
        }
    }

    /** All bookings of one user, newest date first. */
    public synchronized List<Booking> findByUser(String username) {
        List<Booking> out = new ArrayList<>();
        for (Booking b : bookings) if (b.getUsername().equals(username)) out.add(b);
        out.sort(Comparator.comparing(Booking::getStart).reversed());
        return out;
    }

    public synchronized List<Booking> findActiveByRoomAndDate(String roomId, LocalDate date) {
        List<Booking> out = new ArrayList<>();
        for (Booking b : bookings) {
            if (b.getRoomId().equals(roomId) && b.getDate().equals(date) && Booking.CONFIRMED.equals(b.getStatus())) {
                out.add(b);
            }
        }
        return out;
    }

    public synchronized List<Booking> findActiveByUserAndDate(String username, LocalDate date) {
        List<Booking> out = new ArrayList<>();
        for (Booking b : bookings) {
            if (b.getUsername().equals(username) && b.getDate().equals(date) && Booking.CONFIRMED.equals(b.getStatus())) {
                out.add(b);
            }
        }
        return out;
    }

    public synchronized List<Booking> findAll() {
        List<Booking> out = new ArrayList<>(bookings);
        out.sort(Comparator.comparing(Booking::getStart).reversed());
        return out;
    }

    /** Gives the booking an id like BK2026120703 and saves it. */
    public synchronized void add(Booking b) {
        String prefix = "BK" + b.getDate().format(ID_DAY);
        int n = 1;
        for (Booking x : bookings) if (x.getId().startsWith(prefix)) n++;
        b.setId(prefix + String.format("%02d", n));
        b.setCreatedAt(LocalDateTime.now().withNano(0));
        bookings.add(b);
        save();
    }

    /** Cancels the user's own booking. Returns false when it is not theirs or cannot be cancelled. */
    public synchronized boolean cancel(String id, String username) {
        for (Booking b : bookings) {
            if (b.getId().equals(id) && b.getUsername().equals(username) && b.isCancellable()) {
                b.setStatus(Booking.CANCELLED);
                save();
                return true;
            }
        }
        return false;
    }

    private void save() {
        List<String> lines = new ArrayList<>();
        for (Booking b : bookings) {
            lines.add(CsvUtil.toLine(b.getId(), b.getUsername(), b.getRoomId(), b.getDate(), b.getStartHour(),
                    b.getHours(), b.getPeople(), b.getPurpose(), b.getNote(), b.getTotal(), b.getStatus(),
                    b.getCreatedAt()));
        }
        csv.writeAll(lines);
    }

    /**
     * First run only: create a few bookings around today, so the availability
     * grid and "My Bookings" have something to show.
     */
    private void seedDemoData() {
        LocalDate t = LocalDate.now();
        Object[][] demo = {
            // user, room, day offset, start, hours, people, purpose, price, status
            {"202301010101", "A101", -18, 18, 2, 1, "Self study", 12, Booking.CONFIRMED},
            {"202301010101", "B201", -22, 10, 2, 8, "Project meeting", 55, Booking.CANCELLED},
            {"202301010101", "A102", 1, 14, 2, 4, "Group discussion", 28, Booking.CONFIRMED},
            {"202301010101", "B202", 3, 9, 1, 1, "Self study", 8, Booking.CONFIRMED},
            {"202301010102", "A102", 0, 20, 1, 3, "Group discussion", 28, Booking.CONFIRMED},
            {"202301010102", "A102", 1, 10, 2, 5, "Presentation practice", 28, Booking.CONFIRMED},
            {"202301010102", "B201", 1, 9, 3, 10, "Project meeting", 55, Booking.CONFIRMED},
            {"202301010102", "D301", 0, 19, 2, 1, "Self study", 10, Booking.CONFIRMED},
            {"202301010103", "A102", 1, 18, 2, 6, "Project meeting", 28, Booking.CONFIRMED},
            {"202301010103", "C105", 2, 15, 3, 7, "Group discussion", 32, Booking.CONFIRMED},
        };
        for (Object[] d : demo) {
            Booking b = new Booking();
            b.setUsername((String) d[0]);
            b.setRoomId((String) d[1]);
            b.setDate(t.plusDays((Integer) d[2]));
            b.setStartHour((Integer) d[3]);
            b.setHours((Integer) d[4]);
            b.setPeople((Integer) d[5]);
            b.setPurpose((String) d[6]);
            b.setNote("");
            b.setTotal((Integer) d[7] * (Integer) d[4]);
            b.setStatus((String) d[8]);
            String prefix = "BK" + b.getDate().format(ID_DAY);
            int n = 1;
            for (Booking x : bookings) if (x.getId().startsWith(prefix)) n++;
            b.setId(prefix + String.format("%02d", n));
            b.setCreatedAt(b.getStart().minusDays(1));
            bookings.add(b);
        }
        save();
    }
}
