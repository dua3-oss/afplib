package com.dua3.afp.samples;

import java.io.BufferedInputStream;
import java.io.FileInputStream;
import java.io.IOException;
import java.util.Optional;

import com.dua3.afp.lib.afplib.AttributeValue;
import com.dua3.afp.lib.afplib.BNG;
import com.dua3.afp.lib.afplib.BPG;
import com.dua3.afp.lib.afplib.EPG;
import com.dua3.afp.lib.afplib.FullyQualifiedName;
import com.dua3.afp.lib.afplib.TLE;
import com.dua3.afp.lib.base.SF;
import com.dua3.afp.lib.io.AfpInputStream;

public final class DumpTLE {

    private DumpTLE() {}

    public static void main(String[] args) {
        try (AfpInputStream in = new AfpInputStream(
                new BufferedInputStream(new FileInputStream(args[0])))) {

            int page = 0;
            int group = 0;
            boolean pageLevel = false;
            SF sf;
            while ((sf = in.readStructuredField()) != null) {

                if (sf instanceof BPG) {
                    page++;
                    pageLevel = true;
                }
                if (sf instanceof EPG) {
                    pageLevel = false;
                }
                if (sf instanceof BNG) {
                    group++;
                }

                if (sf instanceof TLE tle) {

                    Optional<FullyQualifiedName> fqn = tle.getTriplets().stream()
                            .filter(FullyQualifiedName.class::isInstance).map(FullyQualifiedName.class::cast)
                            .findFirst();
                    Optional<AttributeValue> value = tle.getTriplets().stream()
                            .filter(AttributeValue.class::isInstance).map(AttributeValue.class::cast)
                            .findFirst();

                    if (fqn.isPresent() && value.isPresent()) {
                        if (pageLevel) {
                            System.out.println("page " + page + " - " + fqn.get().getFQName() + ":" + value.get().getAttVal());
                        } else {
                            System.out.println("group " + group + " - " + fqn.get().getFQName() + ":" + value.get().getAttVal());
                        }
                    }
                }
            }
        } catch (IOException e) {
            e.printStackTrace();
        }

    }

}
