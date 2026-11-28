package org.afplib.helper.formdef;

import java.io.IOException;
import java.util.LinkedList;

import org.afplib.afplib.BDG;
import org.afplib.afplib.BDT;
import org.afplib.afplib.BMM;
import org.afplib.afplib.EDG;
import org.afplib.afplib.EFM;
import org.afplib.afplib.EMM;
import org.afplib.afplib.ERG;
import org.afplib.base.SF;
import org.afplib.io.AfpInputStream;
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
    public static Formdef scan(AfpInputStream in) throws IOException {
        Formdef formdef = new FormdefImpl();
        SF sf;

        LinkedList<SF> sfbuffer = null;
        while ((sf = in.readStructuredField()) != null) {
            LOG.trace("{}", sf);

            switch (sf) {
                case ERG ignored -> {return null;}
                case BDT ignored -> {return null;}
                case EFM ignored -> {return formdef;}
                case BDG ignored -> sfbuffer = new LinkedList<>();
                case EDG ignored -> {
                    sfbuffer.add(sf);
                    formdef.setBDG(sfbuffer.toArray(SF[]::new));
                    sfbuffer = null;
                }
                case BMM ignored -> sfbuffer = new LinkedList<>();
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
