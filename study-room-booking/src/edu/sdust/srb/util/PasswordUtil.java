package edu.sdust.srb.util;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

/** Hashes passwords with SHA-256 so users.csv never stores them in plain text. */
public final class PasswordUtil {
    private PasswordUtil() { }

    /** The username is used as a simple salt, so equal passwords give different hashes. */
    public static String hash(String username, String password) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] digest = md.digest((username + ":" + password).getBytes(StandardCharsets.UTF_8));
            StringBuilder hex = new StringBuilder();
            for (byte b : digest) hex.append(String.format("%02x", b));
            return hex.toString();
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException(e);
        }
    }

    /** Prints a hash, used once to create the seed users.csv. */
    public static void main(String[] args) {
        System.out.println(hash(args[0], args[1]));
    }
}
