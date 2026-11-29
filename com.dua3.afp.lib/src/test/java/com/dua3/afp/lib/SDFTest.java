package com.dua3.afp.lib;

import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;

import com.dua3.afp.lib.afplib.BIM;
import com.dua3.afp.lib.afplib.BOG;
import com.dua3.afp.lib.afplib.EIM;
import com.dua3.afp.lib.afplib.EOG;
import com.dua3.afp.lib.afplib.IDD;
import com.dua3.afp.lib.afplib.IPD;
import com.dua3.afp.lib.afplib.MIO;
import com.dua3.afp.lib.afplib.OBD;
import com.dua3.afp.lib.afplib.OBP;
import com.dua3.afp.lib.base.SF;
import com.dua3.afp.lib.io.AfpInputStream;
import com.dua3.afp.lib.io.AfpOutputStream;
import org.junit.jupiter.api.Test;

public class SDFTest {

    @Test
    public void readSDF() throws IOException {

        try (AfpInputStream afpin = new AfpInputStream(new FileInputStream("testdata/bim.afp"))) {
            SF sf = afpin.readStructuredField();
            assertTrue(sf instanceof BIM);

            sf = afpin.readStructuredField();
            assertTrue(sf instanceof BOG);

            sf = afpin.readStructuredField();
            assertTrue(sf instanceof OBD);

            sf = afpin.readStructuredField();
            assertTrue(sf instanceof OBP);

            sf = afpin.readStructuredField();
            assertTrue(sf instanceof MIO);

            sf = afpin.readStructuredField();
            assertTrue(sf instanceof IDD);

            sf = afpin.readStructuredField();
            assertTrue(sf instanceof EOG);

            sf = afpin.readStructuredField();
            assertTrue(sf instanceof IPD);
//
//			IPD ipd = (IPD) sf;
//			assertEquals(10, ipd.getSdfs().size());
//
//			assertTrue(ipd.getSdfs().get(0) instanceof BeginSegment);
//			assertTrue(ipd.getSdfs().get(1) instanceof BeginImage);
//			assertTrue(ipd.getSdfs().get(2) instanceof TileTOC);
//			assertTrue(ipd.getSdfs().get(3) instanceof BeginTile);
//			assertTrue(ipd.getSdfs().get(4) instanceof TilePosition);
//			assertTrue(ipd.getSdfs().get(5) instanceof TileSize);
//			assertTrue(ipd.getSdfs().get(6) instanceof ImageEncoding);
//			assertTrue(ipd.getSdfs().get(7) instanceof IDESize);
//			assertTrue(ipd.getSdfs().get(8) instanceof BandImage);
//			assertTrue(ipd.getSdfs().get(9) instanceof IDEStructure);
//
//			BandImage bands = (BandImage) ipd.getSdfs().get(8);
//			assertEquals(4, bands.getRg().size());
//
        }

    }

    @Test
    public void writeSDF() throws IOException {

        File ftmp = File.createTempFile("tmp", ".afp");
        ftmp.deleteOnExit();
        try (AfpOutputStream afpout = new AfpOutputStream(new FileOutputStream(ftmp));
             AfpInputStream afpin = new AfpInputStream(new FileInputStream("testdata/bim.afp"))) {
            SF sf;
            while ((sf = afpin.readStructuredField()) != null)
                afpout.writeStructuredField(sf);
        }

        try (AfpInputStream afpin = new AfpInputStream(new FileInputStream(ftmp))) {
            SF sf = afpin.readStructuredField();
            assertTrue(sf instanceof BIM);

            sf = afpin.readStructuredField();
            assertTrue(sf instanceof BOG);

            sf = afpin.readStructuredField();
            assertTrue(sf instanceof OBD);

            sf = afpin.readStructuredField();
            assertTrue(sf instanceof OBP);

            sf = afpin.readStructuredField();
            assertTrue(sf instanceof MIO);

            sf = afpin.readStructuredField();
            assertTrue(sf instanceof IDD);

            sf = afpin.readStructuredField();
            assertTrue(sf instanceof EOG);

            sf = afpin.readStructuredField();
            assertTrue(sf instanceof IPD);

//			IPD ipd = (IPD) sf;
//			assertEquals(10, ipd.getSdfs().size());
//
//			assertTrue(ipd.getSdfs().get(0) instanceof BeginSegment);
//			assertTrue(ipd.getSdfs().get(1) instanceof BeginImage);
//			assertTrue(ipd.getSdfs().get(2) instanceof TileTOC);
//			assertTrue(ipd.getSdfs().get(3) instanceof BeginTile);
//			assertTrue(ipd.getSdfs().get(4) instanceof TilePosition);
//			assertTrue(ipd.getSdfs().get(5) instanceof TileSize);
//			assertTrue(ipd.getSdfs().get(6) instanceof ImageEncoding);
//			assertTrue(ipd.getSdfs().get(7) instanceof IDESize);
//			assertTrue(ipd.getSdfs().get(8) instanceof BandImage);
//			assertTrue(ipd.getSdfs().get(9) instanceof IDEStructure);
//
//			BandImage bands = (BandImage) ipd.getSdfs().get(8);
//			assertEquals(4, bands.getRg().size());

        }

    }

    @Test
    public void testBIMwithSpanningIPD() throws IOException {

        try (AfpInputStream afpin = new AfpInputStream(new FileInputStream("testdata/IPDSpan.afp"))) {
            SF sf = afpin.readStructuredField();
            assertTrue(sf instanceof BIM);

            sf = afpin.readStructuredField();
            assertTrue(sf instanceof BOG);

            sf = afpin.readStructuredField();
            assertTrue(sf instanceof OBD);

            sf = afpin.readStructuredField();
            assertTrue(sf instanceof OBP);

            sf = afpin.readStructuredField();
            assertTrue(sf instanceof MIO);

            sf = afpin.readStructuredField();
            assertTrue(sf instanceof IDD);

            sf = afpin.readStructuredField();
            assertTrue(sf instanceof EOG);

            sf = afpin.readStructuredField();
            assertTrue(sf instanceof IPD);

            IPD ipd = (IPD) sf;
//			assertEquals(7, ipd.getSdfs().size());
//
//			assertTrue(ipd.getSdfs().get(0) instanceof BeginSegment);
//			assertTrue(ipd.getSdfs().get(1) instanceof BeginImage);
//			assertTrue(ipd.getSdfs().get(2) instanceof ImageSize);
//			assertTrue(ipd.getSdfs().get(3) instanceof ImageEncoding);
//			assertTrue(ipd.getSdfs().get(4) instanceof IDESize);
//			assertTrue(ipd.getSdfs().get(5) instanceof ImageLUTID);
//			assertTrue(ipd.getSdfs().get(6) instanceof ImageData);

            sf = afpin.readStructuredField();
            assertTrue(sf instanceof IPD);
            ipd = (IPD) sf;
            // ipd contains just image data no sdf
            // TODO
//			assertNotNull(ipd.getImageData());
//			assertEquals(5039, ipd.getImageData().length);

            sf = afpin.readStructuredField();
            assertTrue(sf instanceof IPD);

            ipd = (IPD) sf;
//			assertEquals(2, ipd.getSdfs().size());
//			assertTrue(ipd.getSdfs().get(0) instanceof EndImage);
//			assertTrue(ipd.getSdfs().get(1) instanceof EndSegment);

            sf = afpin.readStructuredField();
            assertTrue(sf instanceof EIM);

            sf = afpin.readStructuredField();
            assertNull(sf);

        }

    }

}
