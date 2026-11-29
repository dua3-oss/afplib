package com.dua3.afp.lib;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.ByteArrayOutputStream;
import java.io.FileInputStream;
import java.io.IOException;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;

import com.dua3.afp.lib.afplib.AfplibFactory;
import com.dua3.afp.lib.afplib.AttributeValue;
import com.dua3.afp.lib.afplib.BPS;
import com.dua3.afp.lib.afplib.BRG;
import com.dua3.afp.lib.afplib.BRS;
import com.dua3.afp.lib.afplib.CGCSGID;
import com.dua3.afp.lib.afplib.Comment;
import com.dua3.afp.lib.afplib.EPS;
import com.dua3.afp.lib.afplib.ERS;
import com.dua3.afp.lib.afplib.TLE;
import com.dua3.afp.lib.base.SF;
import com.dua3.afp.lib.io.AfpInputStream;
import com.dua3.afp.lib.io.AfpOutputStream;
import org.junit.jupiter.api.Test;

public class CodepageTest {

    /**
     * asciiComment.afp looks like this:
     * BRG with RGrpName encoded in EBCDIC (IBM 500)
     * CGCSGID (setting codepage for following triplets to 850 - ASCII)
     * Comment with CHAR encoded in ASCII
     * ERG
     *
     * @throws IOException
     */
    @Test
    public void testAsciiComment() throws IOException {

        try (AfpInputStream afpin = new AfpInputStream(new FileInputStream("testdata/asciiComment.afp"))) {
            SF sf = afpin.readStructuredField();
            assertTrue(sf instanceof BRG);

            BRG brg = (BRG) sf;
            assertEquals("RESGRP00", brg.getRGrpName());

            assertTrue(brg.getTriplets().get(1) instanceof Comment);
            Comment comment = (Comment) brg.getTriplets().get(1);
            assertEquals("My ASCII Comment", comment.getComment());
        }

    }

    /**
     * asciiAndEbcdicComment.afp looks like this:
     * BRG with RGrpName encoded in EBCDIC (IBM 500)
     * BRS
     * ResourceObjectType
     * CGCSGID (setting codepage for following triplets to 850 - ASCII)
     * Comment with CHAR encoded in ASCII
     * BPS
     * Comment with CHAR encoded in EBCDIC (BPS is resetting codepage to EBCDIC)
     * EPS
     * ERS
     * BRS (resets the triplet codepage to EBCDIC)
     * ResourceObjectType
     * Comment (in EBCDIC)
     * ...
     * ERG
     *
     * @throws IOException
     */
    @Test
    public void testAsciiAndEbcdicComment() throws IOException {

        try (AfpInputStream afpin = new AfpInputStream(new FileInputStream("testdata/asciiAndEbcdicComment.afp"))) {
            SF sf = afpin.readStructuredField();
            assertTrue(sf instanceof BRG);

            BRG brg = (BRG) sf;
            assertEquals("RESGRP00", brg.getRGrpName());

            sf = afpin.readStructuredField();
            assertTrue(sf instanceof BRS);
            BRS brs = (BRS) sf;
            assertEquals("MYRES000", brs.getRSName());

            assertTrue(brs.getTriplets().get(2) instanceof Comment);
            Comment comment = (Comment) brs.getTriplets().get(2);
            assertEquals("This is ASCII", comment.getComment());

            sf = afpin.readStructuredField();
            assertTrue(sf instanceof BPS);
            BPS bps = (BPS) sf;
            assertTrue(bps.getTriplets().getFirst() instanceof Comment);
            comment = (Comment) bps.getTriplets().getFirst();
            assertEquals("This is EBCDIC", comment.getComment());

            sf = afpin.readStructuredField();
            assertTrue(sf instanceof EPS);

            sf = afpin.readStructuredField();
            assertTrue(sf instanceof ERS);

            sf = afpin.readStructuredField();
            assertTrue(sf instanceof BRS);
            brs = (BRS) sf;
            assertEquals("MYRES001", brs.getRSName());

            assertTrue(brs.getTriplets().get(1) instanceof Comment);
            comment = (Comment) brs.getTriplets().get(1);
            assertEquals("This is EBCDIC", comment.getComment());
        }

    }

    @Test
    public void testDifferentCodePageOnTLE() throws IOException {
        ByteArrayOutputStream bout;
        try (AfpOutputStream aout = new AfpOutputStream(bout = new ByteArrayOutputStream())) {
            final TLE tle = AfplibFactory.INSTANCE.createTLE();

            final CGCSGID cgcsgid = AfplibFactory.INSTANCE.createCGCSGID();
            cgcsgid.setCPGID(850);
            cgcsgid.setGCSGID(0);
            tle.getTriplets().add(cgcsgid);

            final AttributeValue value = AfplibFactory.INSTANCE.createAttributeValue();
            value.setAttVal(" abc");

            tle.getTriplets().add(value);
            aout.writeStructuredField(tle);
        }

        byte[] data = bout.toByteArray();
        // last 4 bytes of the TLE is the attribute value
        String testString = new String(data, data.length - 4, 4, StandardCharsets.US_ASCII);
        assertEquals(" abc", testString);


        try (AfpOutputStream aout = new AfpOutputStream(bout = new ByteArrayOutputStream())) {
            final TLE tle = AfplibFactory.INSTANCE.createTLE();

            final AttributeValue value = AfplibFactory.INSTANCE.createAttributeValue();
            value.setAttVal(" abc");

            tle.getTriplets().add(value);
            aout.writeStructuredField(tle);
        }

        data = bout.toByteArray();
        // last 4 bytes of the TLE is the attribute value
        testString = new String(data, data.length - 4, 4, Charset.forName("IBM500"));
        assertEquals(" abc", testString);
    }

    @Test
    public void testCP1141SupportOnTLE() throws IOException {

        final ByteArrayOutputStream baos = new ByteArrayOutputStream();

        try (AfpOutputStream aout = new AfpOutputStream(baos)) {
            final String TEST_VALUE = "[abcd]";

            final TLE tle = AfplibFactory.INSTANCE.createTLE();

            final CGCSGID cgcsgid = AfplibFactory.INSTANCE.createCGCSGID();
            cgcsgid.setCPGID(1141);
            cgcsgid.setGCSGID(695);
            tle.getTriplets().add(cgcsgid);

            final AttributeValue value = AfplibFactory.INSTANCE.createAttributeValue();
            value.setAttVal(TEST_VALUE);

            tle.getTriplets().add(value);
            aout.writeStructuredField(tle);


            byte[] data = baos.toByteArray();
            final String testString = new String(data, data.length - TEST_VALUE.length(), TEST_VALUE.length(), Charset.forName("CP1141"));

            assertEquals(TEST_VALUE, testString);

        }
    }


}
