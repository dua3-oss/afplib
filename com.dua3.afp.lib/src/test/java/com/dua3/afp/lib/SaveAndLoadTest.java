package com.dua3.afp.lib;

import static org.junit.jupiter.api.Assertions.*;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;

import com.dua3.afp.lib.afplib.AfplibFactory;
import com.dua3.afp.lib.afplib.BRG;
import com.dua3.afp.lib.afplib.CGCSGID;
import com.dua3.afp.lib.afplib.Comment;
import com.dua3.afp.lib.base.SF;
import com.dua3.afp.lib.io.AfpInputStream;
import com.dua3.afp.lib.io.AfpOutputStream;
import org.junit.jupiter.api.Test;

public class SaveAndLoadTest {

    @Test
    public void simpleSF() throws IOException {
        File ftmp = File.createTempFile("tmp", ".afp");
        ftmp.deleteOnExit();
        try (AfpOutputStream afpout = new AfpOutputStream(new FileOutputStream(ftmp))) {
            BRG brg = AfplibFactory.INSTANCE.createBRG();
            brg.setRGrpName("MYRESGRP");
            afpout.writeStructuredField(brg);
        }

        try (AfpInputStream afpin = new AfpInputStream(new FileInputStream(ftmp))) {
            SF sf = afpin.readStructuredField();
            assertTrue(sf instanceof BRG);
            BRG brg = (BRG) sf;
            assertEquals("MYRESGRP", brg.getRGrpName());

            assertNull(afpin.readStructuredField());
        }
    }

    @Test
    public void triplet() throws IOException {
        File ftmp = File.createTempFile("tmp", ".afp");
        ftmp.deleteOnExit();
        try (AfpOutputStream afpout = new AfpOutputStream(new FileOutputStream(ftmp))) {
            BRG brg = AfplibFactory.INSTANCE.createBRG();
            brg.setRGrpName("MYRESGRP");

            Comment comment = AfplibFactory.INSTANCE.createComment();
            comment.setComment("My Comment");
            brg.getTriplets().add(comment);

            afpout.writeStructuredField(brg);
        }

        try (AfpInputStream afpin = new AfpInputStream(new FileInputStream(ftmp))) {
            SF sf = afpin.readStructuredField();
            assertTrue(sf instanceof BRG);
            BRG brg = (BRG) sf;
            assertEquals("MYRESGRP", brg.getRGrpName());

            assertEquals(1, brg.getTriplets().size());
            Comment comment = (Comment) brg.getTriplets().getFirst();
            assertEquals("My Comment", comment.getComment());

            assertNull(afpin.readStructuredField());
        }
    }

    @Test
    public void tripletInASCII() throws IOException {
        File ftmp = File.createTempFile("tmp", ".afp");
        ftmp.deleteOnExit();
        try (AfpOutputStream afpout = new AfpOutputStream(new FileOutputStream(ftmp))) {
            BRG brg = AfplibFactory.INSTANCE.createBRG();
            brg.setRGrpName("MYRESGRP");

            CGCSGID cgcsgid = AfplibFactory.INSTANCE.createCGCSGID();
            cgcsgid.setGCSGID(65535);
            cgcsgid.setCPGID(850);
            brg.getTriplets().add(cgcsgid);

            Comment comment = AfplibFactory.INSTANCE.createComment();
            comment.setComment("My Comment");
            brg.getTriplets().add(comment);

            afpout.writeStructuredField(brg);
        }

        try (AfpInputStream afpin = new AfpInputStream(new FileInputStream(ftmp))) {
            SF sf = afpin.readStructuredField();
            assertTrue(sf instanceof BRG);
            BRG brg = (BRG) sf;
            assertEquals("MYRESGRP", brg.getRGrpName());

            assertEquals(2, brg.getTriplets().size());
            assertTrue(brg.getTriplets().get(0) instanceof CGCSGID);

            Comment comment = (Comment) brg.getTriplets().get(1);
            assertEquals("My Comment", comment.getComment());

            assertNull(afpin.readStructuredField());
        }
    }

}
