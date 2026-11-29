package com.dua3.afp.lib;

import com.dua3.afp.lib.afplib.BRS;
import com.dua3.afp.lib.afplib.ResourceObjectType;
import com.dua3.afp.lib.base.SF;
import com.dua3.afp.lib.base.Triplet;
import com.dua3.afp.lib.io.AfpFormatException;
import com.dua3.afp.lib.io.AfpInputStream;
import org.junit.jupiter.api.Test;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class AfpInputStreamTest {

    @Test
    public void testReadStructuredField() throws IOException {
        String sf = "5A001CD3A8CE000000C6F1C1F1F0F1F1F100000A21FE00000000000000";
        byte[] b = new byte[sf.length() / 2];
        for (int i = 0; i < sf.length(); i += 2) {
            Integer ii = Integer.valueOf(sf.substring(i, i + 2), 16);
            b[i / 2] = (byte) ii.intValue();
        }
        assertEquals((byte) 0xD3, b[3]);

        ByteArrayInputStream bin = new ByteArrayInputStream(b);
        AfpInputStream afpin = new AfpInputStream(bin);

        SF s = afpin.readStructuredField();
        assertNull(afpin.readStructuredField());
        afpin.close();

        assertTrue(s instanceof BRS);
        assertEquals(8, ((BRS) s).getRSName().length());
        assertEquals("F1A10111", ((BRS) s).getRSName());
        List<Triplet> g = ((BRS) s).getTriplets();

        assertTrue(g.getFirst() instanceof ResourceObjectType);
        Object e = g.getFirst();

        assertEquals(0xfe, ((ResourceObjectType) e).getObjType().intValue());
    }

    @Test
    public void testLastReadBuffer() throws IOException {

        String sf = "5A001CD3A8CE000000C6F1C1F1F0F1F1F100000A21FE00000000000000";
        byte[] b = new byte[sf.length() / 2];
        for (int i = 0; i < sf.length(); i += 2) {
            Integer ii = Integer.valueOf(sf.substring(i, i + 2), 16);
            b[i / 2] = (byte) ii.intValue();
        }
        assertEquals((byte) 0xD3, b[3]);

        ByteArrayInputStream bin = new ByteArrayInputStream(b);
        AfpInputStream afpin = new AfpInputStream(bin);

        afpin.readStructuredField();
        byte[] lastBuffer = afpin.getLastReadBuffer();
        afpin.close();

        assertEquals(b.length, lastBuffer.length);
        for (int i = 0; i < b.length; i++)
            assertEquals(b[i], lastBuffer[i]);

    }

    @Test
    public void testPrematureEndOfFile() throws IOException {
        String sf = "5A001CD3A8CE000000C6F1C1F1F0F1F1F100000A21FE00";
        byte[] b = new byte[sf.length() / 2];
        for (int i = 0; i < sf.length(); i += 2) {
            Integer ii = Integer.valueOf(sf.substring(i, i + 2), 16);
            b[i / 2] = (byte) ii.intValue();
        }
        assertEquals((byte) 0xD3, b[3]);

        assertThrows(AfpFormatException.class, () -> {
            try (AfpInputStream afpin = new AfpInputStream(new ByteArrayInputStream(b))) {
                afpin.readStructuredField();
            }
        });
    }
}
