package com.dua3.afp.lib.io;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.Arrays;
import java.util.LinkedList;
import java.util.List;

import com.dua3.afp.lib.afplib.AfplibFactory;
import com.dua3.afp.lib.afplib.IPD;
import com.dua3.afp.lib.base.Triplet;

public final class SDFHelper {

    private SDFHelper() {}

    public static IPD[] sdf2ipds(List<Triplet> triplets) {

        List<IPD> ipds = new LinkedList<>();

        StructuredFieldFactory factory = new StructuredFieldFactory();
        byte[] iddbuffer = new byte[32000];
        byte[] buffer = new byte[32000];

        int pos = 0;
        for (Triplet t : triplets) {

            int length = factory.binary_sdf(buffer, 0, Arrays.asList(t));

            if (pos + length >= iddbuffer.length) {
                ipds.add(createIPD(iddbuffer, pos));
                pos = 0;
            }

            System.arraycopy(buffer, 0, iddbuffer, pos, length);
            pos += length;

        }
        ipds.add(createIPD(iddbuffer, pos));

        return ipds.toArray(IPD[]::new);
    }

    public static Triplet[] ipds2sdf(List<IPD> ipds) {
        List<Triplet> result = new LinkedList<>();

        ByteArrayOutputStream bout = new ByteArrayOutputStream();
        for (IPD ipd : ipds) {
            try {
                bout.write(ipd.getIOCAdat());
            } catch (IOException e) {}
        }

        byte[] buffer = bout.toByteArray();

        StructuredFieldFactory factory = new StructuredFieldFactory();
        factory.sdf(result, buffer, 0, buffer.length);

        return result.toArray(Triplet[]::new);
    }

    private static IPD createIPD(byte[] iddbuffer, int pos) {
        byte[] buf = new byte[pos];
        System.arraycopy(iddbuffer, 0, buf, 0, pos);
        IPD ipd = AfplibFactory.INSTANCE.createIPD();
        ipd.setIOCAdat(buf);
        return ipd;
    }

}
