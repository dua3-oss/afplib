package org.afplib;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;

import org.afplib.afplib.AfplibFactory;
import org.afplib.afplib.BAG;
import org.afplib.afplib.BMO;
import org.afplib.afplib.BRG;
import org.afplib.afplib.BRS;
import org.afplib.afplib.CGCSGID;
import org.afplib.afplib.CharacterRotation;
import org.afplib.afplib.FullyQualifiedName;
import org.afplib.afplib.FullyQualifiedNameFQNFormat;
import org.afplib.afplib.FullyQualifiedNameFQNType;
import org.afplib.afplib.MCD;
import org.afplib.afplib.MCDRG;
import org.afplib.afplib.MCF;
import org.afplib.afplib.MCFRG;
import org.afplib.afplib.MDR;
import org.afplib.afplib.MDRRG;
import org.afplib.afplib.MIO;
import org.afplib.afplib.MIORG;
import org.afplib.afplib.MPS;
import org.afplib.afplib.MPSRG;
import org.afplib.afplib.MPSRGLength;
import org.afplib.afplib.MappingOption;
import org.afplib.afplib.MappingOptionMapValue;
import org.afplib.afplib.ResourceLocalIdentifier;
import org.afplib.afplib.ResourceLocalIdentifierResType;
import org.afplib.afplib.ResourceSectionNumber;
import org.afplib.afplib.TextOrientation;
import org.afplib.afplib.TextOrientationBAxis;
import org.afplib.afplib.TextOrientationIAxis;
import org.afplib.base.SF;
import org.afplib.io.AfpInputStream;
import org.afplib.io.AfpOutputStream;
import org.junit.Test;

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
        MCF mcf = AfplibFactory.eINSTANCE.createMCF();
        MCFRG rg = AfplibFactory.eINSTANCE.createMCFRG();
        mcf.getRG().add(rg);
        FullyQualifiedName fqn = AfplibFactory.eINSTANCE.createFullyQualifiedName();
        fqn.setFQName("T1000000");
        fqn.setFQNFormat(FullyQualifiedNameFQNFormat.CONST_CHARACTERSTRING_VALUE);
        fqn.setFQNType(FullyQualifiedNameFQNType.CONST_CODE_PAGE_NAME_REFERENCE_VALUE);
        rg.getTriplets().add(fqn);

        fqn = AfplibFactory.eINSTANCE.createFullyQualifiedName();
        fqn.setFQName("C0000000");
        fqn.setFQNFormat(FullyQualifiedNameFQNFormat.CONST_CHARACTERSTRING_VALUE);
        fqn.setFQNType(FullyQualifiedNameFQNType.CONST_FONT_CHARACTER_SET_NAME_REFERENCE_VALUE);
        rg.getTriplets().add(fqn);

        ResourceSectionNumber section = AfplibFactory.eINSTANCE.createResourceSectionNumber();
        section.setResSNum(0);
        rg.getTriplets().add(section);

        ResourceLocalIdentifier lid = AfplibFactory.eINSTANCE.createResourceLocalIdentifier();
        lid.setResLID(1);
        lid.setResType(ResourceLocalIdentifierResType.CONST_CODED_FONT_VALUE);
        rg.getTriplets().add(lid);

        CharacterRotation rot = AfplibFactory.eINSTANCE.createCharacterRotation();
        rot.setCharRot(0);
        rg.getTriplets().add(rot);

        TextOrientation orent = AfplibFactory.eINSTANCE.createTextOrientation();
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
        MPS mps = AfplibFactory.eINSTANCE.createMPS();
        MPSRG rg = AfplibFactory.eINSTANCE.createMPSRG();
        rg.setReserved(0);
        rg.setPsegName("S1EX002A");
        mps.getFixedLengthRG().add(rg);

        rg = AfplibFactory.eINSTANCE.createMPSRG();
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
