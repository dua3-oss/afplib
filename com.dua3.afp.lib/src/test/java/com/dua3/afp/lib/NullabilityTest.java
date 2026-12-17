package com.dua3.afp.lib;

import com.dua3.afp.lib.afplib.BDT;
import com.dua3.afp.lib.afplib.SFName;
import com.dua3.afp.lib.base.SF;
import com.dua3.afp.lib.io.AfpInputStream;
import org.jspecify.annotations.NullMarked;
import org.jspecify.annotations.Nullable;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class NullabilityTest {
    @Test
    public void rejectsNullForNonNullPublicParameters() {
        assertThrows(NullPointerException.class, () -> AfpBuilder.of(null));
    }

    @Test
    public void generatedModelExposesOptionalValuesAndNonNullLists() throws Exception {
        BDT bdt = new BDT();
        assertNull(bdt.getDocName());
        assertNotNull(bdt.getTriplets());
        assertTrue(bdt.attributes().containsKey("DocName"));
        assertNull(bdt.attributes().get("DocName"));
        assertNotNull(BDT.class.getPackage().getAnnotation(NullMarked.class));
        assertNotNull(BDT.class.getMethod("getDocName").getAnnotatedReturnType().getAnnotation(Nullable.class));
        assertNotNull(BDT.class.getMethod("setDocName", String.class)
                .getAnnotatedParameterTypes()[0].getAnnotation(Nullable.class));
        assertNull(BDT.class.getMethod("getTriplets").getAnnotatedReturnType().getAnnotation(Nullable.class));
        assertNotNull(SF.class.getMethod("getRawData").getAnnotatedReturnType().getAnnotation(Nullable.class));
        assertNotNull(SF.class.getMethod("setRawData", byte[].class)
                .getAnnotatedParameterTypes()[0].getAnnotation(Nullable.class));
        assertNull(AfpBuilder.of(BDT::new).with(BDT::setDocName, null).build().getDocName());
    }

    @Test
    public void structuredFieldNameLookupsDoNotReturnNull() {
        assertSame(SFName.BAG, SFName.valueOf(0xD3A8C9));
        for (SFName name : SFName.values()) {
            assertSame(name, SFName.valueOf(name.getValue()));
            assertSame(name, SFName.valueOf(name.name()));
        }
        assertThrows(IllegalArgumentException.class, () -> SFName.valueOf(0));
        assertThrows(IllegalArgumentException.class, () -> SFName.valueOf("not a structured field"));
        assertThrows(NullPointerException.class, () -> SFName.valueOf(null));
    }

    @Test
    public void endOfInputIsNullable() throws Exception {
        assertNotNull(AfpInputStream.class.getMethod("readStructuredField")
                .getAnnotatedReturnType().getAnnotation(Nullable.class));
    }
}
