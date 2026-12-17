package edu.sdust.srb.dao;

import jakarta.servlet.ServletContext;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.nio.file.Files;

/**
 * Creates the three DAOs once per web application and keeps them in the
 * ServletContext (application scope), so every servlet shares the same data.
 *
 * The CSV files are kept OUTSIDE the deployed web application, in the folder named by
 * the "dataDir" context parameter of web.xml (default: {catalina.base}/srb-data).
 * Tomcat deletes and re-creates the unpacked application folder every time a new WAR
 * is deployed, so files saved inside it would be lost. On the first start the folder
 * is filled with the starting data from WEB-INF/data (users and rooms).
 */
public final class DataStore {
    private static final String KEY = "srb.dataStore";
    private static final String[] SEED_FILES = {"users.csv", "rooms.csv"};

    private final File dir;
    private final UserDao users;
    private final RoomDao rooms;
    private final BookingDao bookings;

    private DataStore(File dir) {
        this.dir = dir;
        users = new UserDao(dir);
        rooms = new RoomDao(dir);
        bookings = new BookingDao(dir);
    }

    public static DataStore get(ServletContext ctx) {
        synchronized (ctx) {
            DataStore ds = (DataStore) ctx.getAttribute(KEY);
            if (ds == null) {
                File dir = dataDir(ctx);
                seed(ctx, dir);
                ds = new DataStore(dir);
                ctx.setAttribute(KEY, ds);
                ctx.log("Study Room Booking data folder: " + dir.getAbsolutePath());
            }
            return ds;
        }
    }

    private static File dataDir(ServletContext ctx) {
        String configured = ctx.getInitParameter("dataDir");
        String base = System.getProperty("catalina.base");
        if (configured != null && !configured.isBlank()) {
            configured = configured.trim().replace("${catalina.base}", base == null ? "." : base)
                    .replace("${user.home}", System.getProperty("user.home"));
            return new File(configured);
        }
        if (base != null) return new File(base, "srb-data");
        return new File(ctx.getRealPath("/WEB-INF/data"));          // last resort
    }

    /** Copies the starting files from WEB-INF/data the first time only; never overwrites saved data. */
    private static void seed(ServletContext ctx, File dir) {
        dir.mkdirs();
        for (String name : SEED_FILES) {
            File target = new File(dir, name);
            if (target.exists()) continue;
            try (InputStream in = ctx.getResourceAsStream("/WEB-INF/data/" + name)) {
                if (in != null) Files.copy(in, target.toPath());
            } catch (IOException e) {
                throw new UncheckedIOException("Cannot create " + target, e);
            }
        }
    }

    public File dir() { return dir; }
    public UserDao users() { return users; }
    public RoomDao rooms() { return rooms; }
    public BookingDao bookings() { return bookings; }
}
