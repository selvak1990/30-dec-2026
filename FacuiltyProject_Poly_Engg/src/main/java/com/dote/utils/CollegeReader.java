package com.dote.utils;
import java.io.BufferedReader;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

import com.dote.model.College;



public class CollegeReader {
	 // ---------- Method 1: reads the CSV file ----------
    public static List<College> load(String resource) throws IOException {
        InputStream in = CollegeReader.class.getClassLoader().getResourceAsStream(resource);
        if (in == null) {
            throw new FileNotFoundException(
                "CSV file '" + resource + "' not found in src/main/resources");
        }

        List<College> list = new ArrayList<>();
        try (BufferedReader br = new BufferedReader(
                new InputStreamReader(in, StandardCharsets.UTF_8))) {
            br.readLine(); // skip header
            String line;
            while ((line = br.readLine()) != null) {
                if (line.isBlank() || line.trim().startsWith("#")) continue;
                String[] p = line.split(",", 3);
                if (p.length < 3) continue;   // skip broken lines
                list.add(new College(clean(p[0]), clean(p[1]), clean(p[2])));
            }
        }
        return list;
    }   // ← load method ends here

    // ---------- Method 2: removes [ ] " ' from a value ----------
    private static String clean(String s) {
        s = s.replaceAll("[\\[\\]\"']", "").trim();
        if (s.endsWith(",")) s = s.substring(0, s.length() - 1).trim();
        return s;
    }

}   // ← class ends here