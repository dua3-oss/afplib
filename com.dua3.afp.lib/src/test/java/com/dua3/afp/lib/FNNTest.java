package com.dua3.afp.lib;

import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.PrintWriter;

import com.dua3.afp.lib.base.SF;
import com.dua3.afp.lib.io.AfpInputStream;
import com.dua3.afp.lib.io.AfpOutputStream;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

public class FNNTest {

    @BeforeEach
    public void setup() {
        new File("out").mkdirs();
    }

    @Test
    public void testOpenAndSaveType1Font() throws IOException {
        try (AfpInputStream ain = new AfpInputStream(new FileInputStream("testdata/C0X00006.afp")); AfpOutputStream aout = new AfpOutputStream(new FileOutputStream("out/C0X00006.afp"))) {

            SF sf;
            while ((sf = ain.readStructuredField()) != null) {
                aout.writeStructuredField(sf);
            }

            PrintWriter report = new PrintWriter(System.out);
            boolean result = BinaryAFPCompare.equals(new File("testdata/C0X00006.afp"), new File("out/C0X00006.afp"), report);
            report.flush();
            assertTrue(result);

        }
    }

}
