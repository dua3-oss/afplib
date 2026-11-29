package com.dua3.afp.lib.helper.formdef;

import org.jspecify.annotations.Nullable;


import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.Arrays;

import com.dua3.afp.lib.base.SF;
import com.dua3.afp.lib.io.AfpOutputStream;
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
    public static int hashCode(SF @Nullable [] sfs) {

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
