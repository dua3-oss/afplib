package com.dua3.afp.lib;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.FileInputStream;
import java.io.IOException;
import java.util.List;

import com.dua3.afp.lib.afplib.BFN;
import com.dua3.afp.lib.afplib.FNC;
import com.dua3.afp.lib.afplib.FNCFNIRGLen;
import com.dua3.afp.lib.afplib.FND;
import com.dua3.afp.lib.afplib.FNI;
import com.dua3.afp.lib.afplib.FNIRG;
import com.dua3.afp.lib.afplib.FNO;
import com.dua3.afp.lib.afplib.FNP;
import com.dua3.afp.lib.base.SF;
import com.dua3.afp.lib.io.AfpInputStream;
import org.junit.jupiter.api.Test;

public class FNIRGTest {

    @Test
    public void testLength10() throws IOException {
        try (AfpInputStream afpin = new AfpInputStream(new FileInputStream("testdata/fnirg10.afp"))) {
            SF sf = afpin.readStructuredField();
            assertTrue(sf instanceof BFN);

            sf = afpin.readStructuredField();
            assertTrue(sf instanceof FND);

            sf = afpin.readStructuredField();
            assertTrue(sf instanceof FNC);

            assertEquals(FNCFNIRGLen.CONST_FNI_SIZE10_VALUE, ((FNC) sf).getFNIRGLen().intValue());

            sf = afpin.readStructuredField();
            assertTrue(sf instanceof FNO);

            sf = afpin.readStructuredField();
            assertTrue(sf instanceof FNP);

            sf = afpin.readStructuredField();
            assertTrue(sf instanceof FNI);

            List<FNIRG> rg = ((FNI) sf).getRg();
            FNIRG fnirg = rg.getFirst();
//			assertEquals(10, fnirg.getTripletLength());
            assertEquals("U00000AA", fnirg.getGCGID());
            assertNull(fnirg.getAscendHt());

            fnirg = rg.get(1);
//			assertEquals(10, fnirg.getTripletLength());
            assertEquals("U00000AB", fnirg.getGCGID());
            assertNull(fnirg.getAscendHt());
        }
    }

}
