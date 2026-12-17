package com.dua3.afp.samples;

import java.io.BufferedInputStream;
import java.io.BufferedReader;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

import com.dua3.afp.lib.afplib.SFName;
import com.dua3.afp.lib.base.SF;
import com.dua3.afp.lib.base.UNKNSF;
import com.dua3.afp.lib.io.AfpInputStream;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public final class CountPagesAndResources {

    private static final Logger LOG = LogManager.getLogger(CountPagesAndResources.class);

    private CountPagesAndResources() {}

    public static void main(String[] args) {

        LOG.info("starting...");

        String[] files = {};
        List<String> f = new ArrayList<>();

        try {
            if (args.length == 0) {
                BufferedReader reader = new BufferedReader(new InputStreamReader(System.in, StandardCharsets.UTF_8));
                String s;
                while ((s = reader.readLine()) != null)
                    f.add(s);
                reader.close();
                files = f.toArray(String[]::new);
            } else {
                files = args;
            }
        } catch (IOException e) {
            e.printStackTrace();
            System.exit(1);
        }

        System.out.println("pages  res file");

        for (String s : files) {
            boolean progress = false;
            if (progress)
                System.out.printf("            %s", s);
            try (AfpInputStream in = new AfpInputStream(
                    new BufferedInputStream(new FileInputStream(s)))) {

                int pages = 0;
                int resources = 0;

                SF sf;
                while ((sf = in.readStructuredField()) != null) {
                    LOG.trace("{}", sf);
                    if (sf instanceof UNKNSF) continue;

                    switch (SFName.valueOf(sf.getId())) {
                        case BPG:
                            pages++;
                            if (progress && pages % 1000 == 0)
                                System.out.printf("\r%06d %04d %s", pages, resources, s);
                            break;
                        case BRS:
                            resources++;
                            if (progress && resources % 1000 == 0)
                                System.out.printf("\r%06d %04d %s", pages, resources, s);
                            break;
                    }
                }

                if (progress)
                    System.out.print("\r");
                System.out.printf("%06d %04d %s%n", pages, resources, s);

            } catch (Exception e) {
                if (progress)
                    System.out.print("\r");
                System.out.printf("000000 0000 %s:%s%n", s, e.getLocalizedMessage());
            }
        }

        LOG.info("done...");
    }

}
