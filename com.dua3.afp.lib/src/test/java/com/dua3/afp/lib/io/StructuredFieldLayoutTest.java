package com.dua3.afp.lib.io;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HexFormat;
import java.util.List;

import com.dua3.afp.lib.afplib.CPC;
import com.dua3.afp.lib.afplib.CPI;
import com.dua3.afp.lib.afplib.CPIRG;
import com.dua3.afp.lib.afplib.FNC;
import com.dua3.afp.lib.afplib.FNI;
import com.dua3.afp.lib.afplib.FNIRG;
import com.dua3.afp.lib.afplib.FNO;
import com.dua3.afp.lib.afplib.FNORG;
import com.dua3.afp.lib.afplib.GNOP1;
import com.dua3.afp.lib.afplib.IPD;
import com.dua3.afp.lib.afplib.TileTOC;
import com.dua3.afp.lib.afplib.TileTOCRG;
import com.dua3.afp.lib.base.SF;
import com.dua3.afp.lib.base.Triplet;
import org.junit.jupiter.api.Test;

public class StructuredFieldLayoutTest {
    @Test
    public void fontOrientationUses26BytesAndSignedMinimumSpacing() throws IOException {
        FNO orientation = new FNO();
        FNORG group = new FNORG();
        group.setCharRot(0x2d00);
        group.setMaxBOset(-2);
        group.setOrntFlgs(0x18);
        group.setReserved(0xffff);
        group.setReserved2(0xff);
        group.setReserved3(0xffff);
        group.setMinASp(-17);
        orientation.getRg().add(group);

        byte[] encoded = encode(orientation);
        assertArrayEquals(HexFormat.of().parseHex(
                "5a0022d3ae89000000" + "00002d00fffe000000000000080000000000000000000000ffef"), encoded);

        encoded[9] = 1;
        try (var in = new AfpInputStream(new ByteArrayInputStream(encoded))) {
            FNORG decoded = ((FNO) in.readStructuredField()).getRg().getFirst();
            assertEquals(256, decoded.getReserved().intValue());
            assertEquals(-17, decoded.getMinASp().intValue());
        }
    }

    @Test
    public void fontIndexUsesTheWidthDeclaredByFontControl() throws IOException {
        for (int groupLength : new int[]{10, 28}) {
            FNC control = new FNC();
            control.setPatTech(0x1f);
            control.setFNIRGLen(groupLength);
            FNI index = new FNI();
            FNIRG first = new FNIRG();
            first.setGCGID("LA020000");
            first.setCharInc(115);
            first.setAscendHt(-42);
            FNIRG second = new FNIRG();
            second.setGCGID("LA030000");
            second.setCharInc(116);
            index.getRg().addAll(List.of(first, second));

            byte[] encoded = encode(control, index);
            int indexStart = 31;
            assertEquals(indexStart + 9 + 2 * groupLength, encoded.length);
            assertEquals(groupLength, encoded[24] & 0xff);
            try (var in = new AfpInputStream(new ByteArrayInputStream(encoded))) {
                in.readStructuredField();
                List<FNIRG> groups = ((FNI) in.readStructuredField()).getRg();
                assertEquals(2, groups.size());
                assertEquals("LA030000", groups.getLast().getGCGID());
                if (groupLength == 10) {
                    assertNull(groups.getFirst().getAscendHt());
                } else {
                    assertEquals(-42, groups.getFirst().getAscendHt().intValue());
                }
            }
        }
    }

    @Test
    public void codePageIndexUsesTheDeclaredCodePointAndUnicodeWidths() throws IOException {
        for (int format : new int[]{0x0a, 0x0b, 0xfe, 0xff}) {
            boolean doubleByte = format == 0x0b || format == 0xff;
            boolean unicode = format == 0xfe || format == 0xff;
            CPC control = new CPC();
            control.setCPIRGLen(format);
            if (unicode) {
                control.setDefaultUnicodeScalar(0x1f600);
            }
            CPI index = new CPI();
            CPIRG first = new CPIRG();
            first.setGCGID("LA020000");
            first.setCodePoint(doubleByte ? 0x1234 : 0x34);
            byte[] scalars = HexFormat.of().parseHex("0000004100000301");
            if (unicode) {
                first.setUnicodeScalars(scalars);
            }
            CPIRG second = new CPIRG();
            second.setGCGID("LA030000");
            second.setCodePoint(doubleByte ? 0x1235 : 0x35);
            index.getRg().addAll(List.of(first, second));

            byte[] encoded = encode(control, index);
            int groupLength = doubleByte ? 11 : 10;
            int controlLength = unicode ? 26 : 22;
            assertEquals(controlLength + 9 + 2 * groupLength + (unicode ? 2 + scalars.length : 0), encoded.length);
            assertEquals(format, encoded[18] & 0xff);
            try (var in = new AfpInputStream(new ByteArrayInputStream(encoded))) {
                CPC decodedControl = (CPC) in.readStructuredField();
                assertEquals(control.getDefaultUnicodeScalar(), decodedControl.getDefaultUnicodeScalar());
                List<CPIRG> groups = ((CPI) in.readStructuredField()).getRg();
                assertEquals(2, groups.size());
                assertEquals(first.getCodePoint(), groups.getFirst().getCodePoint());
                assertEquals(second.getCodePoint(), groups.getLast().getCodePoint());
                if (unicode) {
                    assertEquals(2, groups.getFirst().getCount().intValue());
                    assertArrayEquals(scalars, groups.getFirst().getUnicodeScalars());
                    assertEquals(0, groups.getLast().getCount().intValue());
                }
            }
        }
    }

    @Test
    public void tileTablePreservesEightByteDataOffsets() {
        TileTOC toc = new TileTOC();
        TileTOCRG group = new TileTOCRG();
        group.setDATAPOS(0x0123456789abcdefL);
        toc.getRg().add(group);

        IPD[] fields = SDFHelper.sdf2ipds(List.of(toc));
        byte[] data = fields[0].getIOCAdat();
        assertEquals(32, data.length);
        assertArrayEquals(HexFormat.of().parseHex("febb001c0000"), Arrays.copyOf(data, 6));
        assertArrayEquals(HexFormat.of().parseHex("0123456789abcdef"), Arrays.copyOfRange(data, 24, 32));
        TileTOC decoded = (TileTOC) SDFHelper.ipds2sdf(List.of(fields))[0];
        assertEquals(group.getDATAPOS(), decoded.getRg().getFirst().getDATAPOS());
    }

    @Test
    public void graphicsNoOperationOccupiesOneByteAtTheEndOfTheStream() {
        var factory = new StructuredFieldFactory();
        byte[] data = {(byte) 0xff};
        assertEquals(1, factory.binary_cmd(data, 0, List.of(new GNOP1())));
        assertArrayEquals(new byte[]{0}, data);

        List<Triplet> commands = new ArrayList<>();
        factory.cmd(commands, data, 0, data.length - 1);
        assertEquals(1, commands.size());
        assertSame(GNOP1.class, commands.getFirst().getClass());
        assertEquals(1, commands.getFirst().getTripletLength());
    }

    private static byte[] encode(SF... fields) throws IOException {
        var bytes = new ByteArrayOutputStream();
        try (var out = new AfpOutputStream(bytes)) {
            for (SF field : fields) {
                out.writeStructuredField(field);
            }
        }
        return bytes.toByteArray();
    }
}
