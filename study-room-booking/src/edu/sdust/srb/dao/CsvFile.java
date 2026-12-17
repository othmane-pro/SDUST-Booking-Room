package edu.sdust.srb.dao;

import edu.sdust.srb.util.CsvUtil;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.List;

/**
 * One CSV file with a header line. The DAOs keep their records in memory and
 * call {@link #writeAll} to rewrite the whole file after every change, which is
 * simple and safe enough for the few hundred rows this project stores.
 */
class CsvFile {
    private final File file;
    private final String header;

    CsvFile(File file, String header) {
        this.file = file;
        this.header = header;
    }

    boolean exists() { return file.exists(); }

    /** Every data row (header and blank lines skipped), already split into fields. */
    List<List<String>> readAll() {
        List<List<String>> rows = new ArrayList<>();
        if (!file.exists()) return rows;
        try (BufferedReader in = Files.newBufferedReader(file.toPath(), StandardCharsets.UTF_8)) {
            String line;
            boolean first = true;
            while ((line = in.readLine()) != null) {
                if (first) { first = false; continue; }
                if (!line.isBlank()) rows.add(CsvUtil.parseLine(line));
            }
        } catch (IOException e) {
            throw new UncheckedIOException("Cannot read " + file, e);
        }
        return rows;
    }

    void writeAll(List<String> lines) {
        file.getParentFile().mkdirs();
        try (BufferedWriter out = Files.newBufferedWriter(file.toPath(), StandardCharsets.UTF_8)) {
            out.write(header);
            out.newLine();
            for (String l : lines) {
                out.write(l);
                out.newLine();
            }
        } catch (IOException e) {
            throw new UncheckedIOException("Cannot write " + file, e);
        }
    }
}
