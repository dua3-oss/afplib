package com.dua3.afp.lib.helper.formdef;

import org.jspecify.annotations.Nullable;

import java.util.HashMap;

import com.dua3.afp.lib.afplib.BMM;
import com.dua3.afp.lib.afplib.ExtendedResourceLocalIdentifier;
import com.dua3.afp.lib.afplib.FullyQualifiedName;
import com.dua3.afp.lib.afplib.FullyQualifiedNameFQNFormat;
import com.dua3.afp.lib.afplib.MFC;
import com.dua3.afp.lib.afplib.MMC;
import com.dua3.afp.lib.afplib.MMCRG;
import com.dua3.afp.lib.afplib.MMCRGkey;
import com.dua3.afp.lib.afplib.MMT;
import com.dua3.afp.lib.afplib.MMTRG;
import com.dua3.afp.lib.base.SF;
import com.dua3.afp.lib.base.Triplet;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class MediumMap {

    private static final Logger LOG = LogManager.getLogger(MediumMap.class);

    private @Nullable String mmname;
    private @Nullable Plex plex;
    private @Nullable Integer bin; // maybe null
    private @Nullable String mediaName; // maybe null
    private SF[] sfs;

    private boolean isHashCodeSet;
    private int hashCode;

    private @Nullable MFC mfc;

    public MediumMap(SF[] mediumMap) {
        this.sfs = mediumMap;

        if (!(mediumMap[0] instanceof BMM)) {
            LOG.error("INTERNAL ERROR: creating medium map but no leading BMM");
            System.exit(1);
        }

        BMM bmm = (BMM) mediumMap[0];
        mmname = bmm.getMMName();

        HashMap<Integer, String> lid2MediumName = new HashMap<>();

        for (SF sf : mediumMap) {
            switch (sf) {
                case MMT mmt:
                    mapMediumType(lid2MediumName, mmt);
                    break;
                case MFC field:
                    mfc = field;
                    break;
                case MMC mmc:
                    int mediaHigh = 0;
                    for (MMCRG rg : mmc.getRg()) {
                        switch (MMCRGkey.get(rg.getKey())) {
                            case CONST_DUPLEXCONTROL:
                                if (rg.getValue() == 1) plex = Plex.SIMPLEX;
                                else plex = Plex.DUPLEX;
                                break;
                            case CONST_MEDIASOURCESELECTOR:
                                bin = rg.getValue();
                                break;
                            case CONST_MEDIATYPELOCAL_IDHIGHORDERBYTE:
                                mediaHigh = rg.getValue();
                                break;
                            case CONST_MEDIATYPELOCAL_IDLOWORDERBYTE: {
                                int mediaId = mediaHigh << 8 | rg.getValue();
                                mediaName = lid2MediumName.get(mediaId);
                                LOG.debug("mediaName: {}", mediaName);
                                break;
                            }
                            default:
                                break;
                        }
                    }
                    break;
                default:
                    break;
            }
        }

    }

    private void mapMediumType(HashMap<Integer, String> lid2MediumName, MMT mmt) {
        for (MMTRG rg : mmt.getRG()) {
            Integer lid = null;
            String name = null;
            for (Triplet t : rg.getTriplets()) {
                switch (t) {
                    case FullyQualifiedName fqn:
                        if (fqn.getFQNFormat() == FullyQualifiedNameFQNFormat.CONST_CHARACTERSTRING_VALUE)
                            name = fqn.getFQName();
                        break;
                    case ExtendedResourceLocalIdentifier resourceId:
                        lid = resourceId.getResLID();
                        break;
                    default:
                        break;
                }
            }
            if (lid != null && name != null) {
                LOG.debug("mapping media {} to lid {}", name, lid);
                lid2MediumName.put(lid, name);
            } else {
                LOG.warn("could not map media: {},{}", name, lid);
            }
        }
    }

    public @Nullable String getMmname() {
        return mmname;
    }

    public @Nullable Plex getPlex() {
        return plex;
    }

    public SF[] getSfs() {
        return sfs;
    }

    public @Nullable Integer getBin() {
        return bin;
    }

    public @Nullable String getMediaName() {
        return mediaName;
    }

    public @Nullable MFC getMFC() {
        return mfc;
    }

    /**
     * returns a hash code based on the binary
     * content of the structured field envelope
     * forming the medium map (BMM-EMM).
     */
    @Override
    public int hashCode() {
        if (isHashCodeSet) return hashCode;
        if (sfs == null || sfs.length == 0) return 0;

        hashCode = MediumHasher.hashCode(sfs);
        isHashCodeSet = true;
        return hashCode;
    }

    @Override
    public boolean equals(@Nullable Object obj) {
        if (obj == null) return false;
        if (!(obj instanceof MediumMap other)) return false;
        if (sfs.length != other.sfs.length) return false;
        for (int i = 0; i < sfs.length; i++) {
            if (!sfs[i].sameContent(other.sfs[i])) return false;
        }
        return true;
    }

    @Override
    public String toString() {
        return "MediumMap [mmname=" + mmname + ", plex=" + plex + ", bin="
                + bin + ", mediaName=" + mediaName + "]";
    }

}
