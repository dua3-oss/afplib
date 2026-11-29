package com.dua3.afp.lib;

import java.util.List;

import com.dua3.afp.lib.afplib.BRS;
import com.dua3.afp.lib.afplib.FullyQualifiedName;
import com.dua3.afp.lib.afplib.FullyQualifiedNameFQNType;
import com.dua3.afp.lib.afplib.IOB;
import com.dua3.afp.lib.afplib.IOBObjType;
import com.dua3.afp.lib.afplib.IPO;
import com.dua3.afp.lib.afplib.IPS;
import com.dua3.afp.lib.afplib.ObjectClassification;
import com.dua3.afp.lib.afplib.ResourceObjectType;
import com.dua3.afp.lib.afplib.ResourceObjectTypeObjType;
import com.dua3.afp.lib.base.Triplet;
import org.jspecify.annotations.Nullable;

/**
 * Identifies an AFP resource.
 *
 * @author Yan Hackl-Feldbusch <yan@hcsystems.de>
 *
 */
public class ResourceKey {
    int type;
    @Nullable String name;
    @Nullable String objId;

    public ResourceKey(int type, @Nullable String name) {
        init(type, name, null);
    }

    public ResourceKey(int type, @Nullable String name, byte[] objId) {
        StringBuilder id = new StringBuilder();
        for (byte o : objId)
            id.append(String.format("%02x", o));
        init(type, name, id.toString());
    }

    public ResourceKey(ResourceObjectTypeObjType type, @Nullable String objName) {
        this(type.getValue(), objName);
    }

    public ResourceKey(int type, @Nullable String name, @Nullable String objId) {
        init(type, name, objId == null ? null : objId.toLowerCase());
    }

    public ResourceKey(ResourceObjectTypeObjType type, @Nullable String objName,
                       byte[] regObjId) {
        this(type.getValue(), objName, regObjId);
    }

    public ResourceKey(ResourceObjectTypeObjType type, @Nullable String objName,
                       @Nullable String regObjId) {
        this(type.getValue(), objName, regObjId);
    }

    private void init(int type, @Nullable String name, @Nullable String objId) {
        this.type = type;
        this.name = name;
        this.objId = objId;
    }

    public int getType() {
        return type;
    }

    public @Nullable String getName() {
        return name;
    }

    public @Nullable String getObjId() {
        return objId;
    }

    public boolean matches(@Nullable BRS brs) {
        if (brs == null) return false;

        int brsType = -1;
        String rsName = brs.getRSName();
        ObjectClassification clazz = null;

        for (Object m : brs.getTriplets()) {
            if (m instanceof ResourceObjectType rot) {
                brsType = rot.getObjType();
            }
            if (m instanceof FullyQualifiedName fqn
                    && fqn.getFQNType() == FullyQualifiedNameFQNType.CONST_REPLACE_FIRST_GID_NAME_VALUE) {
                rsName = fqn.getFQName();
            }
            if (m instanceof ObjectClassification oc) {
                clazz = oc;
            }
        }

        if (type != brsType) {
            return false;
        }

        if (name == null) {
            if (rsName != null) {
                return false;
            }
        } else if (!name.equals(rsName)) {
            return false;
        }

        if (objId == null) {
            return clazz == null;
        } else {
            if (clazz == null) return false;
            StringBuilder rsObjId = null;
            rsObjId = new StringBuilder();
            for (byte o : clazz.getRegObjId()) {
                rsObjId.append(String.format("%02x", o));
            }

            return objId.contentEquals(rsObjId);
        }
    }

    @Override
    public int hashCode() {
        final int prime = 31;
        int result = 1;
        result = prime * result + ((name == null) ? 0 : name.hashCode());
        result = prime * result + ((objId == null) ? 0 : objId.hashCode());
        result = prime * result + type;
        return result;
    }

    @Override
    public boolean equals(@Nullable Object obj) {
        if (this == obj)
            return true;
        if (obj == null)
            return false;
        if (getClass() != obj.getClass())
            return false;
        ResourceKey other = (ResourceKey) obj;
        if (name == null) {
            if (other.name != null)
                return false;
        } else if (!name.equals(other.name))
            return false;
        if (objId == null) {
            if (other.objId != null)
                return false;
        } else if (!objId.equals(other.objId))
            return false;
        return type == other.type;
    }

    @Override
    public String toString() {
        return "ResourceKey [type=" + type + ", name=" + name + ", objId="
                + objId + "]";
    }

    public static @Nullable ResourceKey toResourceKey(@Nullable BRS brs) {
        if (brs == null) return null;

        int brsType = -1;
        String rsName = brs.getRSName();
        StringBuilder rsObjId = null;

        for (Object m : brs.getTriplets()) {
            if (m instanceof ResourceObjectType rot) {
                brsType = rot.getObjType();
            }
            if (m instanceof FullyQualifiedName fqn
                    && fqn.getFQNType() == FullyQualifiedNameFQNType.CONST_REPLACE_FIRST_GID_NAME_VALUE) {
                rsName = fqn.getFQName();
            }
            if (m instanceof ObjectClassification oc) {
                rsObjId = new StringBuilder();
                for (byte o : oc.getRegObjId())
                    rsObjId.append(String.format("%02x", o));
            }
        }
        if (brsType == -1) return null;
        if (rsObjId != null) return new ResourceKey(brsType, rsName, rsObjId.toString());
        return new ResourceKey(brsType, rsName);
    }

    public static ResourceKey toResourceKey(IPO ipo) {
        String objName = ipo.getOvlyName();
        objName = overrideGID(ipo.getTriplets(), objName);
        return new ResourceKey(ResourceObjectTypeObjType.CONST_OVERLAY, objName);
    }

    public static ResourceKey toResourceKey(IPS ips) {
        String objName = ips.getPsegName();
        objName = overrideGID(ips.getTriplets(), objName);
        return new ResourceKey(ResourceObjectTypeObjType.CONST_PAGE_SEGMENT, objName);
    }

    public static @Nullable ResourceKey toResourceKey(IOB iob) {
        IOBObjType type = IOBObjType.get(iob.getObjType());
        if (type == null) return null;

        ResourceKey key = null;
        String objName = iob.getObjName();

        objName = overrideGID(iob.getTriplets(), objName);

        switch (type) {
            case CONST_BAR_CODE_BCOCA:
                key = new ResourceKey(ResourceObjectTypeObjType.CONST_BCOCA, objName);
                break;
            case CONST_GRAPHICS_GOCA:
                key = new ResourceKey(ResourceObjectTypeObjType.CONST_GOCA, objName);
                break;
            case CONST_IMAGE_IOCA:
                key = new ResourceKey(ResourceObjectTypeObjType.CONST_IOCA, objName);
                break;
            case CONST_OTHEROBJECTDATA:
                for (Triplet t : iob.getTriplets()) {
                    if (t instanceof ObjectClassification clazz) {
                        key = new ResourceKey(ResourceObjectTypeObjType.CONST_OBJECT_CONTAINER, objName, clazz.getRegObjId());
                        break;
                    }
                }
                break;
            case CONST_PAGE_SEGMENT:
                key = new ResourceKey(ResourceObjectTypeObjType.CONST_PAGE_SEGMENT, objName);
                break;
        }

        return key;
    }

    private static @Nullable String overrideGID(List<Triplet> triplets, @Nullable String objName) {
        for (Triplet triplet : triplets) {
            if (triplet instanceof FullyQualifiedName fqn
                    && fqn.getFQNType() != null
                    && fqn.getFQNType() == FullyQualifiedNameFQNType.CONST_REPLACE_FIRST_GID_NAME_VALUE) {
                return fqn.getFQName();
            }
        }
        return objName;
    }
}
