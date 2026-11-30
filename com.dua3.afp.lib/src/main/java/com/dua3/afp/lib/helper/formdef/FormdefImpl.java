package com.dua3.afp.lib.helper.formdef;

import org.jspecify.annotations.Nullable;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

import com.dua3.afp.lib.AfpBuilder;
import com.dua3.afp.lib.afplib.AfplibFactory;
import com.dua3.afp.lib.afplib.BMM;
import com.dua3.afp.lib.afplib.BRS;
import com.dua3.afp.lib.afplib.EMM;
import com.dua3.afp.lib.afplib.ERS;
import com.dua3.afp.lib.afplib.ResourceObjectType;
import com.dua3.afp.lib.afplib.ResourceObjectTypeObjType;
import com.dua3.afp.lib.base.SF;
import com.dua3.afp.lib.io.AfpOutputStream;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

class FormdefImpl implements Formdef {

    private static final Logger LOG = LogManager.getLogger(FormdefImpl.class);

    private final List<MediumMap> maps = new ArrayList<>();

    private SF @Nullable [] bdg;

    FormdefImpl() {
    }

    @Override
    public @Nullable MediumMap findByName(String mmname) {
        for (MediumMap map : maps) {
            if (mmname.equals(map.getMmname()))
                return map;
        }
        return null;
    }

    @Override
    public @Nullable MediumMap findFirstByBin(int bin) {
        for (MediumMap map : maps) {
            if (map.getBin() != null && map.getBin() == bin)
                return map;
        }
        return null;
    }

    @Override
    public @Nullable MediumMap findFirstByBin(int bin, Plex plex) {
        if (plex == Plex.UNKNOWN) return findFirstByBin(bin);
        for (MediumMap map : maps) {
            if (map.getBin() != null && map.getBin() == bin) {
                if (map.getPlex() != null && map.getPlex() == plex)
                    return map;
            }
        }
        return null;
    }

    @Override
    public @Nullable MediumMap findFirstByMediaName(String media) {
        for (MediumMap map : maps) {
            if (media.equals(map.getMediaName()))
                return map;
        }
        return null;
    }

    @Override
    public @Nullable MediumMap findFirstByMediaName(String media, Plex plex) {
        if (plex == Plex.UNKNOWN) return findFirstByMediaName(media);
        for (MediumMap map : maps) {
            if (media.equals(map.getMediaName())) {
                if (map.getPlex() != null && map.getPlex() == plex)
                    return map;
            }
        }
        return null;
    }

    @Override
    public @Nullable MediumMap findByHash(int hash) {
        List<MediumMap> result = new ArrayList<>();
        for (MediumMap map : maps) {
            if (hash == map.hashCode())
                result.add(map);
        }
        if (result.isEmpty()) return null;
        if (result.size() == 1) return result.getFirst();
        LOG.error("at least {} and {} share the same hash value - cannot continue.", result.getFirst(), result.get(1));
        System.exit(1);
        return null;
    }

    @Override
    public @Nullable MediumMap findEqual(MediumMap map) {
        int hash = map.hashCode();

        List<MediumMap> result = new ArrayList<>();
        for (MediumMap m : maps) {
            if (hash == m.hashCode())
                result.add(m);
        }
        if (result.isEmpty()) return null;

        SF[] sfs1 = map.getSfs();

        for (MediumMap m : maps) {
            SF[] sfs2 = m.getSfs();
            if (sfs2.length != sfs1.length) continue;
            boolean equals = true;
            for (int i = 0; i < sfs2.length; i++) {
                if (sfs1[i] instanceof BMM && sfs2[i] instanceof BMM) continue;
                if (sfs1[i] instanceof EMM && sfs2[i] instanceof EMM) continue;
                if (!sfs2[i].sameContent(sfs1[i])) {
                    equals = false;
                    break;
                }
            }
            if (equals) return m;
        }
        return null;
    }

    @Override
    public MediumMap[] mediumMaps() {
        return maps.toArray(MediumMap[]::new);
    }

    @Override
    public void add(SF[] mediumMap) {

        MediumMap map = new MediumMap(mediumMap);
        maps.add(map);
        LOG.debug("added medium map {}", map);

    }

    @Override
    public void add(String newMMName, SF[] mediumMap) {
        SF[] sfs = new SF[mediumMap.length];

        int i = 0;
        for (SF sf : mediumMap) {
            if (sf instanceof BMM) {
                BMM bmm = (BMM) sf.deepCopy();
                bmm.setMMName(newMMName);
                sfs[i++] = bmm;
            } else if (sf instanceof EMM) {
                EMM emm = (EMM) sf.deepCopy();
                emm.setMMName(newMMName);
                sfs[i++] = emm;
            } else {
                sfs[i++] = sf;
            }
        }
        add(sfs);
    }

    @Override
    public void setBDG(SF[] bdg) {
        this.bdg = bdg;
    }

    @Override
    public void save(AfpOutputStream out, boolean asResource) throws IOException {
        if (asResource) {
            BRS brs = AfpBuilder.of(BRS::new)
                    .with(BRS::setRSName, "F1INLINE")
                    .withMember(BRS::getTriplets, AfpBuilder.of(ResourceObjectType::new)
                            .with(ResourceObjectType::setObjType, ResourceObjectTypeObjType.CONST_FORM_MAP_VALUE)
                            .with(ResourceObjectType::setConData, new byte[]{0, 0, 0, 0, 0, 0, 0})
                            .build())
                    .build();

            out.writeStructuredField(brs);
        }

        out.writeStructuredField(AfplibFactory.INSTANCE.createBFM());

        if (bdg != null) {
            for (SF sf : bdg)
                out.writeStructuredField(sf);
        }

        for (MediumMap map : maps) {
            for (SF sf : map.getSfs())
                out.writeStructuredField(sf);
        }

        out.writeStructuredField(AfplibFactory.INSTANCE.createEFM());

        if (asResource) {
            ERS ers = AfpBuilder.of(ERS::new)
                    .with(ERS::setRSName, "F1INLINE")
                    .build();

            out.writeStructuredField(ers);
        }

    }

    @Override
    public String toString() {
        return "FormdefImpl [maps=" + maps + "]";
    }

}
