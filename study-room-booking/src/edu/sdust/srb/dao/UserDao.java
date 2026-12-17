package edu.sdust.srb.dao;

import edu.sdust.srb.model.User;
import edu.sdust.srb.util.CsvUtil;
import edu.sdust.srb.util.PasswordUtil;

import java.io.File;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** Data access for users.csv: username,passwordHash,fullName,email,role */
public class UserDao {
    private final CsvFile csv;
    private final Map<String, User> users = new LinkedHashMap<>();

    public UserDao(File dataDir) {
        csv = new CsvFile(new File(dataDir, "users.csv"), "username,passwordHash,fullName,email,role");
        for (List<String> f : csv.readAll()) {
            User u = new User(f.get(0), f.get(1), f.get(2), f.get(3), f.get(4));
            users.put(u.getUsername(), u);
        }
    }

    public synchronized User findByUsername(String username) {
        return username == null ? null : users.get(username.trim());
    }

    /** Returns the user when username and password match, otherwise null. */
    public synchronized User authenticate(String username, String password) {
        User u = findByUsername(username);
        if (u != null && u.getPasswordHash().equals(PasswordUtil.hash(u.getUsername(), password))) {
            return u;
        }
        return null;
    }

    public synchronized boolean add(User u) {
        if (users.containsKey(u.getUsername())) return false;
        users.put(u.getUsername(), u);
        save();
        return true;
    }

    public synchronized int count() { return users.size(); }

    private void save() {
        List<String> lines = new ArrayList<>();
        for (User u : users.values()) {
            lines.add(CsvUtil.toLine(u.getUsername(), u.getPasswordHash(), u.getFullName(), u.getEmail(), u.getRole()));
        }
        csv.writeAll(lines);
    }
}
