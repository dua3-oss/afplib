package com.dua3.afp.lib;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.nio.charset.Charset;

import com.dua3.afp.lib.afplib.AMB;
import com.dua3.afp.lib.afplib.AMI;
import com.dua3.afp.lib.afplib.BAG;
import com.dua3.afp.lib.afplib.BMO;
import com.dua3.afp.lib.afplib.BPT;
import com.dua3.afp.lib.afplib.BRG;
import com.dua3.afp.lib.afplib.BRS;
import com.dua3.afp.lib.afplib.EAG;
import com.dua3.afp.lib.afplib.MCF;
import com.dua3.afp.lib.afplib.NOPCS;
import com.dua3.afp.lib.afplib.PGD;
import com.dua3.afp.lib.afplib.PTD;
import com.dua3.afp.lib.afplib.PTX;
import com.dua3.afp.lib.afplib.SCFL;
import com.dua3.afp.lib.afplib.STO;
import com.dua3.afp.lib.afplib.TRN;
import com.dua3.afp.lib.base.SF;
import com.dua3.afp.lib.io.AfpInputStream;
import com.dua3.afp.lib.io.AfpOutputStream;
import org.junit.jupiter.api.Test;

public class ChainedSequenceTest {

    /**
     * cs.afp looks like this:
     * BRG
     * BRS
     * BMO
     * BAG
     * ...
     * EAG
     * BPT
     * PTX
     * STO
     * SCFL
     * ...
     * EPT
     * EMO
     * ERS
     * ERG
     *
     * @throws IOException
     */
    @Test
    public void testCS() throws IOException {

        try (AfpInputStream afpin = new AfpInputStream(new FileInputStream("testdata/cs.afp"))) {
            SF sf = afpin.readStructuredField();
            assertTrue(sf instanceof BRG);

            sf = afpin.readStructuredField();
            assertTrue(sf instanceof BRS);

            sf = afpin.readStructuredField();
            assertTrue(sf instanceof BMO);

            sf = afpin.readStructuredField();
            assertTrue(sf instanceof BAG);

            sf = afpin.readStructuredField();
            assertTrue(sf instanceof MCF);

            sf = afpin.readStructuredField();
            assertTrue(sf instanceof PGD);

            sf = afpin.readStructuredField();
            assertTrue(sf instanceof PTD);

            sf = afpin.readStructuredField();
            assertTrue(sf instanceof EAG);

            sf = afpin.readStructuredField();
            assertTrue(sf instanceof BPT);

            sf = afpin.readStructuredField();
            assertTrue(sf instanceof PTX);

            PTX ptx = (PTX) sf;
            assertEquals(10, ptx.getCS().size());

            assertTrue(ptx.getCS().get(0) instanceof STO);
            assertTrue(ptx.getCS().get(1) instanceof SCFL);
            assertTrue(ptx.getCS().get(2) instanceof AMB);
            assertTrue(ptx.getCS().get(3) instanceof AMI);
            assertTrue(ptx.getCS().get(4) instanceof TRN);
            assertTrue(ptx.getCS().get(5) instanceof SCFL);
            assertTrue(ptx.getCS().get(6) instanceof AMB);
            assertTrue(ptx.getCS().get(7) instanceof AMI);
            assertTrue(ptx.getCS().get(8) instanceof TRN);
            assertTrue(ptx.getCS().get(9) instanceof NOPCS);

            assertEquals("Simplify", new String(((TRN) ptx.getCS().get(4)).getTRNDATA(), Charset.forName("IBM500")));
            assertEquals(" your life", new String(((TRN) ptx.getCS().get(8)).getTRNDATA(), Charset.forName("IBM500")));

        }
    }

    @Test
    public void testSaveCS() throws IOException {
        File ftmp = File.createTempFile("tmp", ".afp");
        ftmp.deleteOnExit();
        try (AfpInputStream afpin = new AfpInputStream(new FileInputStream("testdata/cs.afp"));
             AfpOutputStream afpout = new AfpOutputStream(new FileOutputStream(ftmp))) {

            SF sf;
            while ((sf = afpin.readStructuredField()) != null)
                afpout.writeStructuredField(sf);
        }

        try (AfpInputStream afpin = new AfpInputStream(new FileInputStream(ftmp))) {
            SF sf = afpin.readStructuredField();
            assertTrue(sf instanceof BRG);

            sf = afpin.readStructuredField();
            assertTrue(sf instanceof BRS);

            sf = afpin.readStructuredField();
            assertTrue(sf instanceof BMO);

            sf = afpin.readStructuredField();
            assertTrue(sf instanceof BAG);

            sf = afpin.readStructuredField();
            assertTrue(sf instanceof MCF);

            sf = afpin.readStructuredField();
            assertTrue(sf instanceof PGD);

            sf = afpin.readStructuredField();
            assertTrue(sf instanceof PTD);

            sf = afpin.readStructuredField();
            assertTrue(sf instanceof EAG);

            sf = afpin.readStructuredField();
            assertTrue(sf instanceof BPT);

            sf = afpin.readStructuredField();
            assertTrue(sf instanceof PTX);

            PTX ptx = (PTX) sf;
            assertEquals(10, ptx.getCS().size());

            assertTrue(ptx.getCS().get(0) instanceof STO);
            assertTrue(ptx.getCS().get(1) instanceof SCFL);
            assertTrue(ptx.getCS().get(2) instanceof AMB);
            assertTrue(ptx.getCS().get(3) instanceof AMI);
            assertTrue(ptx.getCS().get(4) instanceof TRN);
            assertTrue(ptx.getCS().get(5) instanceof SCFL);
            assertTrue(ptx.getCS().get(6) instanceof AMB);
            assertTrue(ptx.getCS().get(7) instanceof AMI);
            assertTrue(ptx.getCS().get(8) instanceof TRN);
            assertTrue(ptx.getCS().get(9) instanceof NOPCS);

            assertEquals("Simplify", new String(((TRN) ptx.getCS().get(4)).getTRNDATA(), Charset.forName("IBM500")));
            assertEquals(" your life", new String(((TRN) ptx.getCS().get(8)).getTRNDATA(), Charset.forName("IBM500")));

        }
    }

}
