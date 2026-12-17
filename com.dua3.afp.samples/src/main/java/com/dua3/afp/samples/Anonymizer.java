package com.dua3.afp.samples;

import java.io.BufferedInputStream;
import java.io.BufferedOutputStream;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.nio.charset.Charset;
import java.util.Random;

import com.dua3.afp.lib.afplib.PTX;
import com.dua3.afp.lib.afplib.SFName;
import com.dua3.afp.lib.afplib.TRN;
import com.dua3.afp.lib.base.Triplet;
import com.dua3.afp.lib.base.UNKNSF;
import com.dua3.afp.lib.io.AfpFilter;
import com.dua3.afp.lib.io.AfpInputStream;
import com.dua3.afp.lib.io.AfpOutputStream;
import com.dua3.afp.lib.io.Filter;

public final class Anonymizer {

    private static final String VOWELS = "aeiou";
    private static final String CONSONANTS = "bcdfghklmnpst";
    private static final String DIGITS = "0123456789";

    private static Random random = new Random();

    private Anonymizer() {}

    private static char getRandom(String characters) {
        int index = random.nextInt(characters.length());
        return characters.charAt(index);
    }

    static void anonymize(TRN trn) {
        Charset charset = Charset.forName("IBM500");
        StringBuilder text = new StringBuilder(new String(trn.getTRNDATA(), charset));

        boolean addConsonant = true;
        for (int i = 0; i < text.length(); i++) {
            char c = text.charAt(i);

            boolean isUpperCase = Character.isUpperCase(c);
            if (isUpperCase) {
                c = Character.toLowerCase(c);
            }
            if ('a' <= c && c <= 'z') {
                if (addConsonant) {
                    c = getRandom(CONSONANTS);
                    addConsonant = false;
                } else {
                    c = getRandom(VOWELS);
                    addConsonant = true;
                }
            } else if ('0' <= c && c <= '9') {
                c = getRandom(DIGITS);
                addConsonant = true;
            } else {
                c = 'x';
                addConsonant = true;
            }
            if (isUpperCase) {
                c = Character.toUpperCase(c);
            }
            text.replace(i, i + 1, "" + c);
        }
        byte[] s = text.toString().getBytes(charset);
        trn.setTRNDATA(s);
    }

    public static void main(String[] args) {
        try (AfpInputStream in = new AfpInputStream(
                new BufferedInputStream(new FileInputStream(args[0])));
             AfpOutputStream out = new AfpOutputStream(
                     new BufferedOutputStream(new FileOutputStream(args[1])))) {

            AfpFilter.filter(in, out, (Filter) sf -> {
                if (sf instanceof UNKNSF) return Filter.STATE.UNTOUCHED;
                switch (SFName.valueOf(sf.getId())) {
                    case PTX:
                        PTX ptx = (PTX) sf;
                        for (Triplet t : ptx.getCS()) {
                            if (t instanceof TRN) {
                                anonymize((TRN) t);
                            }
                        }
                        return Filter.STATE.MODIFIED;
                }
                return Filter.STATE.UNTOUCHED;
            });

        } catch (IOException e) {
            e.printStackTrace();
        }
    }

}
