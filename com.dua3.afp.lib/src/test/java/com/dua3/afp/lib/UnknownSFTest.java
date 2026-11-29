package com.dua3.afp.lib;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;

import com.dua3.afp.lib.base.SF;
import com.dua3.afp.lib.base.UNKNSF;
import com.dua3.afp.lib.io.AfpInputStream;
import com.dua3.afp.lib.io.AfpOutputStream;
import org.junit.jupiter.api.Test;

public class UnknownSFTest {

    @Test
    public void unknownSF() throws IOException {
        File ftmp = File.createTempFile("tmp", ".afp");
        ftmp.deleteOnExit();

        try (AfpInputStream afpin = new AfpInputStream(new FileInputStream("testdata/unknownSF.afp"));
             AfpOutputStream afpout = new AfpOutputStream(new FileOutputStream(ftmp))) {

            SF sf = afpin.readStructuredField();
            assertTrue(sf instanceof UNKNSF);

            afpout.writeStructuredField(sf);
        }

        try (FileInputStream f1 = new FileInputStream(ftmp); FileInputStream f2 = new FileInputStream("testdata/unknownSF.afp")) {
            byte[] b1 = new byte[1024];
            byte[] b2 = new byte[1024];
            int l;
            while ((l = f1.read(b1)) > 0) {
                int l2 = f2.read(b2);
                assertEquals(l, l2);
                assertArrayEquals(b1, b2);
            }
        }

    }

}
