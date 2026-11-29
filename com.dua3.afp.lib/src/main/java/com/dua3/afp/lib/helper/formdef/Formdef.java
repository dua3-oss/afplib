package com.dua3.afp.lib.helper.formdef;

import org.jspecify.annotations.Nullable;

import java.io.IOException;

import com.dua3.afp.lib.base.SF;
import com.dua3.afp.lib.io.AfpOutputStream;

/**
 * Formdef is basically a collection of medium maps. Supports finding
 * by various keys and adding (creating) new medium maps.
 *
 */
public interface Formdef {

    @Nullable MediumMap findByName(String mmname);

    @Nullable MediumMap findFirstByBin(int bin);

    @Nullable MediumMap findFirstByBin(int bin, Plex plex);

    @Nullable MediumMap findFirstByMediaName(String media);

    @Nullable MediumMap findFirstByMediaName(String media, Plex plex);

    @Nullable MediumMap findByHash(int hash);

    @Nullable MediumMap findEqual(MediumMap map);

    MediumMap[] mediumMaps();

    void add(SF[] mediumMap);

    void add(String newMMName, SF[] mediumMap);

    void setBDG(SF[] bdg);

    /**
     * writes the formdef to the output stream, possibly encapsulating
     * it in a BRS/ERS envelope. In this case the name of the resource
     * will be F1INLINE.
     *
     * @param out        afp file or formdef to write to.
     * @param asResource weather to wrap it into BRS/ERS
     * @throws IOException
     */
    void save(AfpOutputStream out, boolean asResource) throws IOException;

}
