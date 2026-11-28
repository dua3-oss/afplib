package org.afplib.helper.formdef;


import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.Arrays;

import org.afplib.base.SF;
import org.afplib.io.AfpOutputStream;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public final class MediumHasher {

    private static final Logger LOG = LogManager.getLogger(MediumHasher.class);

    private MediumHasher() {}

    /**
     * creates a hash code based on provided structured fields.
     *
     * @param sfs array of structured fields
     * @return hash code
     */
    public static int hashCode(SF[] sfs) {

        if (sfs == null || sfs.length == 0) return 0;

        ByteArrayOutputStream bout = new ByteArrayOutputStream();

        try (AfpOutputStream out = new AfpOutputStream(bout)) {
            for (SF sf : sfs)
                out.writeStructuredField(sf);
        } catch (IOException e) {
            LOG.error("hashcode error", e);
            return 0;
        }

        return Arrays.hashCode(bout.toByteArray());
    }

}
