package com.dua3.afp.lib;

import static com.dua3.afp.lib.CodepageHelper.getCharset;
import static org.junit.jupiter.api.Assertions.assertEquals;

import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;

import org.junit.jupiter.api.Test;

public class CodepageHelperTest {

    private static final int UNUSED = 123;

    @Test
    public void testGetCharset() throws Exception {
        assertEquals(Charset.forName("IBM500"), getCharset(500, UNUSED));
        assertEquals(Charset.forName("IBM850"), getCharset(850, UNUSED));

        assertEquals(StandardCharsets.UTF_16, getCharset(1200, UNUSED));
        assertEquals(Charset.forName("windows-1252"), getCharset(1252, UNUSED));
        assertEquals(Charset.forName("IBM01141"), getCharset(1141, UNUSED));

        assertEquals(Charset.forName("IBM273"), getCharset(273, UNUSED));

        assertEquals(Charset.forName("IBM500"), getCharset(9999999, UNUSED));
    }

}
