package com.dua3.afp.lib;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;

import com.dua3.afp.lib.afplib.AfplibFactory;
import com.dua3.afp.lib.afplib.BAG;
import com.dua3.afp.lib.afplib.BMO;
import com.dua3.afp.lib.afplib.BRG;
import com.dua3.afp.lib.afplib.BRS;
import com.dua3.afp.lib.afplib.CGCSGID;
import com.dua3.afp.lib.afplib.CharacterRotation;
import com.dua3.afp.lib.afplib.FullyQualifiedName;
import com.dua3.afp.lib.afplib.FullyQualifiedNameFQNFormat;
import com.dua3.afp.lib.afplib.FullyQualifiedNameFQNType;
import com.dua3.afp.lib.afplib.MCD;
import com.dua3.afp.lib.afplib.MCDRG;
import com.dua3.afp.lib.afplib.MCF;
import com.dua3.afp.lib.afplib.MCFRG;
import com.dua3.afp.lib.afplib.MDR;
import com.dua3.afp.lib.afplib.MDRRG;
import com.dua3.afp.lib.afplib.MIO;
import com.dua3.afp.lib.afplib.MIORG;
import com.dua3.afp.lib.afplib.MPS;
import com.dua3.afp.lib.afplib.MPSRG;
import com.dua3.afp.lib.afplib.MPSRGLength;
import com.dua3.afp.lib.afplib.MappingOption;
import com.dua3.afp.lib.afplib.MappingOptionMapValue;
import com.dua3.afp.lib.afplib.ResourceLocalIdentifier;
import com.dua3.afp.lib.afplib.ResourceLocalIdentifierResType;
import com.dua3.afp.lib.afplib.ResourceSectionNumber;
import com.dua3.afp.lib.afplib.TextOrientation;
import com.dua3.afp.lib.afplib.TextOrientationBAxis;
import com.dua3.afp.lib.afplib.TextOrientationIAxis;
import com.dua3.afp.lib.base.SF;
import com.dua3.afp.lib.io.AfpInputStream;
import com.dua3.afp.lib.io.AfpOutputStream;
import org.junit.jupiter.api.Test;

public class RepeatingGroupTest {

    /**
     * repeatingGroupVariableLength.afp looks like this:
     * BRG
     * BRS
     * BMO
     * BAG
     * MCF (repeating group defines its length)
     * MPS (repeating group length is defined in MPS.RGLength)
     * ...
     * EAG
     * EMO
     * ERS
     * ERG
     *
     * @throws IOException
     */
    @Test
    public void testRepeatingGroup() throws IOException {

        try (AfpInputStream afpin = new AfpInputStream(new FileInputStream("testdata/repeatingGroupVariableLength.afp"))) {
            SF sf = afpin.readStructuredField();
            assertTrue(sf instanceof BRG);

            sf = afpin.readStructuredField();
            assertTrue(sf instanceof BRS);

            sf = afpin.readStructuredField();
            assertTrue(sf instanceof BMO);

            sf = afpin.readStructuredField();
            assertTrue(sf instanceof BAG);

            sf = afpin.readStructuredField();
            assertTrue(sf instanceof MCF);

            MCF mcf = (MCF) sf;
            assertEquals(4, mcf.getRG().size());

            assertEquals(6, mcf.getRG().getFirst().getTriplets().size());
            assertTrue(mcf.getRG().getFirst().getTriplets().get(0) instanceof FullyQualifiedName);
            assertTrue(mcf.getRG().getFirst().getTriplets().get(1) instanceof FullyQualifiedName);
            assertTrue(mcf.getRG().getFirst().getTriplets().get(2) instanceof ResourceSectionNumber);
            assertTrue(mcf.getRG().getFirst().getTriplets().get(3) instanceof ResourceLocalIdentifier);
            assertTrue(mcf.getRG().getFirst().getTriplets().get(4) instanceof CharacterRotation);
            assertTrue(mcf.getRG().getFirst().getTriplets().get(5) instanceof TextOrientation);

            sf = afpin.readStructuredField();
            assertTrue(sf instanceof MPS);

            MPS mps = (MPS) sf;
            assertEquals(1, mps.getFixedLengthRG().size());
            assertEquals("S1EX002A", mps.getFixedLengthRG().getFirst().getPsegName());

        }

    }

    @Test
    public void testRGSaveWithVariableLength() throws IOException {
        MCF mcf = AfplibFactory.INSTANCE.createMCF();
        MCFRG rg = AfplibFactory.INSTANCE.createMCFRG();
        mcf.getRG().add(rg);
        FullyQualifiedName fqn = AfplibFactory.INSTANCE.createFullyQualifiedName();
        fqn.setFQName("T1000000");
        fqn.setFQNFormat(FullyQualifiedNameFQNFormat.CONST_CHARACTERSTRING_VALUE);
        fqn.setFQNType(FullyQualifiedNameFQNType.CONST_CODE_PAGE_NAME_REFERENCE_VALUE);
        rg.getTriplets().add(fqn);

        fqn = AfplibFactory.INSTANCE.createFullyQualifiedName();
        fqn.setFQName("C0000000");
        fqn.setFQNFormat(FullyQualifiedNameFQNFormat.CONST_CHARACTERSTRING_VALUE);
        fqn.setFQNType(FullyQualifiedNameFQNType.CONST_FONT_CHARACTER_SET_NAME_REFERENCE_VALUE);
        rg.getTriplets().add(fqn);

        ResourceSectionNumber section = AfplibFactory.INSTANCE.createResourceSectionNumber();
        section.setResSNum(0);
        rg.getTriplets().add(section);

        ResourceLocalIdentifier lid = AfplibFactory.INSTANCE.createResourceLocalIdentifier();
        lid.setResLID(1);
        lid.setResType(ResourceLocalIdentifierResType.CONST_CODED_FONT_VALUE);
        rg.getTriplets().add(lid);

        CharacterRotation rot = AfplibFactory.INSTANCE.createCharacterRotation();
        rot.setCharRot(0);
        rg.getTriplets().add(rot);

        TextOrientation orent = AfplibFactory.INSTANCE.createTextOrientation();
        orent.setIAxis(TextOrientationIAxis.CONST0DEGREES_VALUE);
        orent.setBAxis(TextOrientationBAxis.CONST90DEGREES_VALUE);
        rg.getTriplets().add(orent);

        File ftmp = File.createTempFile("tmp", ".afp");
        ftmp.deleteOnExit();
        try (AfpOutputStream afpout = new AfpOutputStream(new FileOutputStream(ftmp))) {
            afpout.writeStructuredField(mcf);
        }

        try (AfpInputStream afpin = new AfpInputStream(new FileInputStream(ftmp))) {
            mcf = (MCF) afpin.readStructuredField();

            assertEquals(1, mcf.getRG().size());

            assertEquals(43, mcf.getRG().getFirst().getRGLength().intValue());
            assertEquals(6, mcf.getRG().getFirst().getTriplets().size());
            assertTrue(mcf.getRG().getFirst().getTriplets().get(0) instanceof FullyQualifiedName);
            assertTrue(mcf.getRG().getFirst().getTriplets().get(1) instanceof FullyQualifiedName);
            assertTrue(mcf.getRG().getFirst().getTriplets().get(2) instanceof ResourceSectionNumber);
            assertTrue(mcf.getRG().getFirst().getTriplets().get(3) instanceof ResourceLocalIdentifier);
            assertTrue(mcf.getRG().getFirst().getTriplets().get(4) instanceof CharacterRotation);
            assertTrue(mcf.getRG().getFirst().getTriplets().get(5) instanceof TextOrientation);

        }

    }

    @Test
    public void testRGSaveWithFixedLength() throws IOException {
        MPS mps = AfplibFactory.INSTANCE.createMPS();
        MPSRG rg = AfplibFactory.INSTANCE.createMPSRG();
        rg.setReserved(0);
        rg.setPsegName("S1EX002A");
        mps.getFixedLengthRG().add(rg);

        rg = AfplibFactory.INSTANCE.createMPSRG();
        rg.setReserved(0);
        rg.setPsegName("S1EX002B");
        mps.getFixedLengthRG().add(rg);

        File ftmp = File.createTempFile("tmp", ".afp");
        ftmp.deleteOnExit();
        try (AfpOutputStream afpout = new AfpOutputStream(new FileOutputStream(ftmp))) {
            afpout.writeStructuredField(mps);
        }

        try (AfpInputStream afpin = new AfpInputStream(new FileInputStream(ftmp))) {
            mps = (MPS) afpin.readStructuredField();

            assertEquals(MPSRGLength.CONST_LENGTH12_VALUE, mps.getRGLength().intValue());

            assertEquals(2, mps.getFixedLengthRG().size());
            assertEquals("S1EX002A", mps.getFixedLengthRG().get(0).getPsegName());
            assertEquals("S1EX002B", mps.getFixedLengthRG().get(1).getPsegName());

        }

    }

    @Test
    public void testMCDRGSaveWithKindaFixedLength() throws IOException {
        MCD mcd = AfpBuilder.of(MCD::new)
                .withMember(MCD::getRG, AfpBuilder.of(MCDRG::new)
                        .withMember(MCDRG::getTriplets, AfpBuilder.of(MappingOption::new)
                                .with(MappingOption::setMapValue, MappingOptionMapValue.CONST_POSITIONANDTRIM_VALUE)
                                .build())
                        .build())
                .build();

        File ftmp = File.createTempFile("tmp", ".afp");
        ftmp.deleteOnExit();
        try (AfpOutputStream afpout = new AfpOutputStream(new FileOutputStream(ftmp))) {
            afpout.writeStructuredField(mcd);
        }

        try (AfpInputStream afpin = new AfpInputStream(new FileInputStream(ftmp))) {
            mcd = (MCD) afpin.readStructuredField();

            assertEquals(5, mcd.getRG().getFirst().getRGLength().intValue());
        }
    }

    @Test
    public void testMDRSave() throws IOException {
        MDR mdr = AfpBuilder.of(MDR::new)
                .withMember(MDR::getRG, AfpBuilder.of(MDRRG::new)
                        .withMember(MDRRG::getTriplets, AfpBuilder.of(FullyQualifiedName::new)
                                .with(FullyQualifiedName::setFQNType, FullyQualifiedNameFQNType.CONST_DATA_OBJECT_EXTERNAL_RESOURCE_REFERENCE_VALUE)
                                .with(FullyQualifiedName::setFQNFormat, FullyQualifiedNameFQNFormat.CONST_CHARACTERSTRING_VALUE)
                                .with(FullyQualifiedName::setFQName, "Arial")
                                .build()) // size = 9
                        .withMember(MDRRG::getTriplets, AfpBuilder.of(FullyQualifiedName::new)
                                .with(FullyQualifiedName::setFQNType, FullyQualifiedNameFQNType.CONST_DATA_OBJECT_INTERNAL_RESOURCE_REFERENCE_VALUE)
                                .with(FullyQualifiedName::setFQNFormat, FullyQualifiedNameFQNFormat.CONST_CHARACTERSTRING_VALUE)
                                .with(FullyQualifiedName::setFQName, "1")
                                .build()) // size = 5
                        .build())
                .withMember(MDR::getRG, AfpBuilder.of(MDRRG::new)
                        .withMember(MDRRG::getTriplets, AfpBuilder.of(CGCSGID::new)
                                .with(CGCSGID::setGCSGID, 0)
                                .with(CGCSGID::setCPGID, 500)
                                .build()) // size = 6
                        .withMember(MDRRG::getTriplets, AfpBuilder.of(FullyQualifiedName::new)
                                .with(FullyQualifiedName::setFQNType, FullyQualifiedNameFQNType.CONST_DATA_OBJECT_EXTERNAL_RESOURCE_REFERENCE_VALUE)
                                .with(FullyQualifiedName::setFQNFormat, FullyQualifiedNameFQNFormat.CONST_CHARACTERSTRING_VALUE)
                                .with(FullyQualifiedName::setFQName, "Arial Narrow")
                                .build()) // size = 16
                        .withMember(MDRRG::getTriplets, AfpBuilder.of(FullyQualifiedName::new)
                                .with(FullyQualifiedName::setFQNType, FullyQualifiedNameFQNType.CONST_DATA_OBJECT_INTERNAL_RESOURCE_REFERENCE_VALUE)
                                .with(FullyQualifiedName::setFQNFormat, FullyQualifiedNameFQNFormat.CONST_CHARACTERSTRING_VALUE)
                                .with(FullyQualifiedName::setFQName, "2")
                                .build()) // size = 5
                        .build())
                .build();

        File ftmp = File.createTempFile("tmp", ".afp");
        ftmp.deleteOnExit();
        try (AfpOutputStream afpout = new AfpOutputStream(new FileOutputStream(ftmp))) {
            afpout.writeStructuredField(mdr);
        }

        try (AfpInputStream afpin = new AfpInputStream(new FileInputStream(ftmp))) {
            mdr = (MDR) afpin.readStructuredField();

            assertEquals(9 + 5 + 2, mdr.getRG().get(0).getRGLength().intValue());
            assertEquals(6 + 16 + 5 + 2, mdr.getRG().get(1).getRGLength().intValue());
        }
    }

    @Test
    public void testMIORGLength() throws IOException {
        MIO mio = AfpBuilder.of(MIO::new)
                .withMember(MIO::getRG, AfpBuilder.of(MIORG::new)
//	        .with(MIORG::setRGLength, (int) 5)
                        .withMember(MIORG::getTriplets, AfpBuilder.of(MappingOption::new)
                                .with(MappingOption::setMapValue, MappingOptionMapValue.CONST_POSITIONANDTRIM_VALUE)
                                .build())
                        .build())
                .build();

        File ftmp = File.createTempFile("tmp", ".afp");
        ftmp.deleteOnExit();
        try (AfpOutputStream afpout = new AfpOutputStream(new FileOutputStream(ftmp))) {
            afpout.writeStructuredField(mio);
        }

        try (AfpInputStream afpin = new AfpInputStream(new FileInputStream(ftmp))) {
            mio = (MIO) afpin.readStructuredField();

            assertEquals(5, mio.getRG().getFirst().getRGLength().intValue());
        }
    }


}
