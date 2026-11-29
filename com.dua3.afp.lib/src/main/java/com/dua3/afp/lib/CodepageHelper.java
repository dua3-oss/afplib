package com.dua3.afp.lib;

import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.nio.charset.UnsupportedCharsetException;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

/**
 * Helper to convert CGCGID triplet into Java code page.
 *
 * @author Yan Hackl-Feldbusch <yan@hcsystems.de>
 *
 */
public final class CodepageHelper {

    private static final Logger LOG = LogManager.getLogger(CodepageHelper.class);

    public static final Charset CHARSET_IBM500 = Charset.forName("ibm500");

    private CodepageHelper() {}

    public static Charset getCharset(int cpgid, int gcsgid) {
        Charset result;


        switch (cpgid) {
            case 1200 -> {
                result = StandardCharsets.UTF_16;
            }
            case 1252 -> {
                result = Charset.forName("windows-1252");
            }
            default -> {
                try {
                    result = Charset.forName("cp" + cpgid);
                } catch (UnsupportedCharsetException e) {
                    LOG.error("unknown gpgid {}", cpgid);
                    result = CHARSET_IBM500; // FIXME
                }
            }
        }

        return result;
    }


}
