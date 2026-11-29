package com.dua3.afp.lib;

import java.io.BufferedInputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;

import com.dua3.afp.lib.io.AfpInputStream;
import com.dua3.afp.lib.io.AfpMappedFile;
import org.junit.jupiter.api.Test;

public class StreamVsMappedFile {

    private static final String TEST_FILE = "testdata/bim.afp"; // TODO find some larger file

    @Test
    public void testMappedFile() throws IOException {
        try (AfpMappedFile afp = new AfpMappedFile(new File(TEST_FILE))) {
            // run once to load all the classes involved
            while (afp.next() != null) ;
        }

        try (AfpMappedFile afp = new AfpMappedFile(new File(TEST_FILE))) {
            long counter = 0;
            long milis = System.nanoTime();
            while (afp.next() != null) counter++;

            System.out.println("MappedFile: " + (System.nanoTime() - milis) / counter + " nanos per sf");
        }
    }

    @Test
    public void testStream() throws IOException {
        try (AfpInputStream afp = new AfpInputStream(new BufferedInputStream(new FileInputStream(TEST_FILE)))) {
            // run once to load all the classes involved
            while (afp.readStructuredField() != null) ;
        }

        try (AfpInputStream afp = new AfpInputStream(new BufferedInputStream(new FileInputStream(TEST_FILE)))) {
            long counter = 0;
            long milis = System.nanoTime();
            while (afp.readStructuredField() != null) counter++;

            System.out.println("Stream: " + (System.nanoTime() - milis) / counter + " nanos per sf");
        }

    }

}
