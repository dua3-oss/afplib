package com.dua3.afp.lib.helper.formdef;

import org.jspecify.annotations.Nullable;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

import com.dua3.afp.lib.afplib.BDG;
import com.dua3.afp.lib.afplib.BDT;
import com.dua3.afp.lib.afplib.BMM;
import com.dua3.afp.lib.afplib.EDG;
import com.dua3.afp.lib.afplib.EFM;
import com.dua3.afp.lib.afplib.EMM;
import com.dua3.afp.lib.afplib.ERG;
import com.dua3.afp.lib.base.SF;
import com.dua3.afp.lib.io.AfpInputStream;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

/**
 * Reads the formdef and finds all medium maps
 *
 */
public final class FormdefScanner {

    private static final Logger LOG = LogManager.getLogger(FormdefScanner.class);

    private FormdefScanner() {}

    /**
     * Scans the input for medium maps and adds to the
     * formdef.
     * <p>
     * This scanner will modify the AfpInputStreams position.
     * If you need to keep position, please provide a new
     * AfpInputStream.
     *
     * @param in formdef or afp file to read medium maps from
     * @return formdef in memory representation of the formdef
     * @throws IOException
     */
    public static @Nullable Formdef scan(AfpInputStream in) throws IOException {
        Formdef formdef = new FormdefImpl();
        SF sf;

        List<SF> sfbuffer = null;
        while ((sf = in.readStructuredField()) != null) {
            LOG.trace("{}", sf);

            switch (sf) {
                case ERG ignored -> {return null;}
                case BDT ignored -> {return null;}
                case EFM ignored -> {return formdef;}
                case BDG ignored -> sfbuffer = new ArrayList<>();
                case EDG ignored -> {
                    sfbuffer.add(sf);
                    formdef.setBDG(sfbuffer.toArray(SF[]::new));
                    sfbuffer = null;
                }
                case BMM ignored -> sfbuffer = new ArrayList<>();
                case EMM ignored -> {
                    sfbuffer.add(sf);
                    formdef.add(sfbuffer.toArray(SF[]::new));
                    sfbuffer = null;
                }
                default -> {}
            }

            if (sfbuffer != null) sfbuffer.add(sf);
        }

        return null;
    }

}
