package com.dua3.afp.lib;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.io.ByteArrayOutputStream;
import java.io.IOException;

import com.dua3.afp.lib.afplib.AfplibFactory;
import com.dua3.afp.lib.afplib.MediaFidelity;
import com.dua3.afp.lib.afplib.PFC;
import com.dua3.afp.lib.io.AfpOutputStream;
import org.junit.jupiter.api.Test;

public class MediaFidelityTest {

    @Test
    public void testMediaFidelity() throws IOException {
        PFC pfc = AfplibFactory.INSTANCE.createPFC();
        MediaFidelity mf = AfplibFactory.INSTANCE.createMediaFidelity();
        pfc.getTriplets().add(mf);
        ByteArrayOutputStream bout = new ByteArrayOutputStream();
        AfpOutputStream out = new AfpOutputStream(bout);
        out.writeStructuredField(pfc);
        out.close();

        byte[] output = bout.toByteArray();
        assertEquals(20, output.length);
    }


}
