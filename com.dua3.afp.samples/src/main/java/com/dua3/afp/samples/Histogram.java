package com.dua3.afp.samples;

import java.io.BufferedInputStream;
import java.io.FileInputStream;
import java.io.IOException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import com.dua3.afp.lib.base.SF;
import com.dua3.afp.lib.base.Triplet;
import com.dua3.afp.lib.io.AfpInputStream;
import com.dua3.afp.lib.base.AfpObject;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public final class Histogram {

    private static final Logger LOG = LogManager.getLogger(Histogram.class);

    private Histogram() {}

    public static void main(String[] args) {

        HashMap<String, Integer> histogram = new HashMap<>();
        HashMap<String, Integer> sizeHistogram = new HashMap<>();

        try (AfpInputStream in = new AfpInputStream(
                new BufferedInputStream(new FileInputStream(args[0])))) {

            SF sf;
            while ((sf = in.readStructuredField()) != null) {

                for (AfpObject child : sf.contents()) {
                    if (child instanceof Triplet triplet) {
                        String type = triplet.getClass().getSimpleName();
                        histogram.merge(type, 1, Integer::sum);
                        sizeHistogram.merge(type, triplet.getTripletLength(), Integer::sum);
                    }
                }

                String type = sf.getClass().getSimpleName();
                histogram.merge(type, 1, Integer::sum);
                sizeHistogram.merge(type, sf.getLength(), Integer::sum);
            }

            List<String> top = histogram.entrySet()
                    .stream()
                    .sorted(Map.Entry.comparingByValue((i1, i2) -> Integer.compare(i2, i1)))
                    .map(Map.Entry::getKey)
                    .collect(Collectors.toList());

            List<String> topSize = sizeHistogram.entrySet()
                    .stream()
                    .sorted(Map.Entry.comparingByValue((i1, i2) -> Integer.compare(i2, i1)))
                    .map(Map.Entry::getKey)
                    .collect(Collectors.toList());

            System.out.println(String.format("%16s\t%s", "Type", "Count"));
            for (String t : top) {
                String d = t.length() <= 16 ? t : t.substring(0, 13) + "...";
                System.out.println(String.format("%16s\t%d", d, histogram.get(t)));
            }
            System.out.println();
            System.out.println(String.format("%16s\t%s", "Type", "Size"));
            for (String t : topSize) {
                String d = t.length() <= 16 ? t : t.substring(0, 13) + "...";
                System.out.println(String.format("%16s\t%d", d, sizeHistogram.get(t)));
            }

        } catch (IOException e) {
            e.printStackTrace();
        }
    }

}
