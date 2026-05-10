package com.mycompany.appointmentsystem;

import java.io.*;
import java.net.URISyntaxException;
import java.util.*;

public class FileManager {

    private static final String DATA_DIR;

    static {
        String dir;
        try {
            File jarFile = new File(
                FileManager.class.getProtectionDomain().getCodeSource().getLocation().toURI()
            );
            File base = jarFile.isFile() ? jarFile.getParentFile() : jarFile;
            dir = base.getAbsolutePath() + File.separator + "data" + File.separator;
        } catch (URISyntaxException e) {
            dir = "data" + File.separator;
        }
        DATA_DIR = dir;
        new File(DATA_DIR).mkdirs();
    }

    private static String escapeCsv(String value) {
        if (value == null) return "";
        if (value.contains(",") || value.contains("\"") || value.contains("\n")) {
            return "\"" + value.replace("\"", "\"\"") + "\"";
        }
        return value;
    }

    private static String[] parseCsvLine(String line) {
        List<String> fields = new ArrayList<>();
        StringBuilder sb = new StringBuilder();
        boolean inQuotes = false;
        for (int i = 0; i < line.length(); i++) {
            char c = line.charAt(i);
            if (inQuotes) {
                if (c == '"') {
                    if (i + 1 < line.length() && line.charAt(i + 1) == '"') {
                        sb.append('"');
                        i++;
                    } else {
                        inQuotes = false;
                    }
                } else {
                    sb.append(c);
                }
            } else {
                if (c == '"') {
                    inQuotes = true;
                } else if (c == ',') {
                    fields.add(sb.toString());
                    sb.setLength(0);
                } else {
                    sb.append(c);
                }
            }
        }
        fields.add(sb.toString());
        return fields.toArray(new String[0]);
    }

    public static void saveCSV(String filename, String header, List<String[]> rows) {
        try (PrintWriter pw = new PrintWriter(new FileWriter(DATA_DIR + filename))) {
            pw.println(header);
            for (String[] row : rows) {
                StringBuilder sb = new StringBuilder();
                for (int i = 0; i < row.length; i++) {
                    if (i > 0) sb.append(",");
                    sb.append(escapeCsv(row[i]));
                }
                pw.println(sb.toString());
            }
        } catch (IOException e) {
            System.out.println("Save error: " + e.getMessage());
        }
    }

    public static List<String[]> loadCSV(String filename) {
        List<String[]> rows = new ArrayList<>();
        File f = new File(DATA_DIR + filename);

        if (!f.exists()) return rows;

        try (BufferedReader br = new BufferedReader(new FileReader(f))) {
            String line;
            boolean firstLine = true;
            while ((line = br.readLine()) != null) {
                if (firstLine) {
                    firstLine = false;
                    continue;
                }
                if (!line.trim().isEmpty()) {
                    rows.add(parseCsvLine(line));
                }
            }
        } catch (IOException e) {
            System.out.println("Load error: " + e.getMessage());
        }
        return rows;
    }

    public static int getNextId(String filename) {
        List<String[]> rows = loadCSV(filename);
        int max = 0;
        for (String[] row : rows) {
            try {
                int id = Integer.parseInt(row[0].trim());
                if (id > max) max = id;
            } catch (NumberFormatException ignored) {}
        }
        return max + 1;
    }
}
