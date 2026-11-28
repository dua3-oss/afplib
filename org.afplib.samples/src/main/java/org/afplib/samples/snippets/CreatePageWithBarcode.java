package org.afplib.samples.snippets;

import java.io.FileOutputStream;
import java.io.IOException;
import java.nio.charset.Charset;
import java.util.Arrays;

import org.afplib.AfpBuilder;
import org.afplib.afplib.AMB;
import org.afplib.afplib.AMI;
import org.afplib.afplib.BAG;
import org.afplib.afplib.BBC;
import org.afplib.afplib.BDA;
import org.afplib.afplib.BDD;
import org.afplib.afplib.BDDCOLOR;
import org.afplib.afplib.BDDTYPE;
import org.afplib.afplib.BDDUBASE;
import org.afplib.afplib.BDT;
import org.afplib.afplib.BOG;
import org.afplib.afplib.BPG;
import org.afplib.afplib.BPT;
import org.afplib.afplib.CGCSGID;
import org.afplib.afplib.DescriptorPosition;
import org.afplib.afplib.EAG;
import org.afplib.afplib.EBC;
import org.afplib.afplib.EDT;
import org.afplib.afplib.EOG;
import org.afplib.afplib.EPG;
import org.afplib.afplib.EPT;
import org.afplib.afplib.FullyQualifiedName;
import org.afplib.afplib.FullyQualifiedNameFQNFormat;
import org.afplib.afplib.FullyQualifiedNameFQNType;
import org.afplib.afplib.MBC;
import org.afplib.afplib.MBCRG;
import org.afplib.afplib.MCD;
import org.afplib.afplib.MCDRG;
import org.afplib.afplib.MCF;
import org.afplib.afplib.MCFRG;
import org.afplib.afplib.MappingOption;
import org.afplib.afplib.MappingOptionMapValue;
import org.afplib.afplib.MeasurementUnits;
import org.afplib.afplib.MeasurementUnitsXoaBase;
import org.afplib.afplib.MeasurementUnitsYoaBase;
import org.afplib.afplib.OBD;
import org.afplib.afplib.OBP;
import org.afplib.afplib.OBPRGLength;
import org.afplib.afplib.OBPRefCSys;
import org.afplib.afplib.OBPXoaOrent;
import org.afplib.afplib.OBPXocaOrent;
import org.afplib.afplib.OBPYoaOrent;
import org.afplib.afplib.OBPYocaOrent;
import org.afplib.afplib.ObjectAreaSize;
import org.afplib.afplib.ObjectAreaSizeSizeType;
import org.afplib.afplib.PGD;
import org.afplib.afplib.PGDXpgBase;
import org.afplib.afplib.PGDYpgBase;
import org.afplib.afplib.PTD;
import org.afplib.afplib.PTDXPBASE;
import org.afplib.afplib.PTDYPBASE;
import org.afplib.afplib.PTX;
import org.afplib.afplib.ResourceLocalIdentifier;
import org.afplib.afplib.ResourceLocalIdentifierResType;
import org.afplib.afplib.SCFL;
import org.afplib.afplib.STC;
import org.afplib.afplib.STCFRGCOLOR;
import org.afplib.afplib.STO;
import org.afplib.afplib.STOBORNTION;
import org.afplib.afplib.STOIORNTION;
import org.afplib.afplib.TRN;
import org.afplib.base.SF;
import org.afplib.io.AfpOutputStream;

/**
 * Demonstration on how to create a new AFP file with a page and some text on it.
 *
 */
public class CreatePageWithBarcode {

    public void createAFPwithPage(AfpOutputStream out) throws IOException {

        int xpos = 100;
        int ypos = 100;

        byte[] data = new byte[]{0x00, 0x00, 0x12, 0x00, 0x12, 0x00, 0x00, 0x00, 0x00, 0x00,  // some DMC specific introducer - see BCOCA spec
                0x30, 0x30, 0x31, 0x30, 0x30, 0x31, 0x30, 0x31,             // actual data encoded in EBCDIC starts this line
                0x30, 0x30, 0x36, 0x34, 0x31, 0x30, 0x30, 0x30, 0x30, 0x35,
                0x35, 0x31, 0x30, 0x30, 0x30, 0x30, 0x30, 0x30, 0x30, 0x30,
                0x30, 0x30, 0x30, 0x30, 0x30, 0x30};

        BDT bdt = AfpBuilder.of(BDT::new)                                            // Begin Document
                .with(BDT::setDocName, "MYFIRST")
                .withMember(BDT::getTriplets, AfpBuilder.of(CGCSGID::new)
                        .with(CGCSGID::setGCSGID, 65535)
                        .with(CGCSGID::setCPGID, 500)            // Encode all CHARs in EBCDIC
                        .build())
                .build();

        BPG bpg = AfpBuilder.of(BPG::new)                                            // Begin Page
                .with(BPG::setPageName, "00000001")
                .build();

        BAG bag = AfpBuilder.of(BAG::new)                                            // Active Environment Group
                .build();

        PGD pgd = AfpBuilder.of(PGD::new)                                            // Page descriptor
                .with(PGD::setXpgBase, PGDXpgBase.CONST10INCHES_VALUE)
                .with(PGD::setYpgBase, PGDYpgBase.CONST10INCHES_VALUE)
                .with(PGD::setXpgUnits, 14400)                    // 1440 dpi resolution
                .with(PGD::setYpgUnits, 14400)                    // 1440 dpi resolution
                .with(PGD::setXpgSize, 12240)                    // 8.5 inch
                .with(PGD::setYpgSize, 15840)                    // 11 inch
                .with(PGD::setReserved, 0)
                .build();

        EAG eag = AfpBuilder.of(EAG::new)
                .build();

        BBC bbc = AfpBuilder.of(BBC::new).build();

        BOG bog = AfpBuilder.of(BOG::new)
                .build();

        OBD obd = AfpBuilder.of(OBD::new)
                .withMember(OBD::getTriplets, AfpBuilder.of(DescriptorPosition::new)
                        .with(DescriptorPosition::setDesPosID, 1)
                        .build())
                .withMember(OBD::getTriplets, AfpBuilder.of(MeasurementUnits::new)
                        .with(MeasurementUnits::setXoaBase, MeasurementUnitsXoaBase.CONST10INCHES_VALUE)
                        .with(MeasurementUnits::setYoaBase, MeasurementUnitsYoaBase.CONST10INCHES_VALUE)
                        .with(MeasurementUnits::setXoaUnits, 240 * 10) // 240 dpi
                        .with(MeasurementUnits::setYoaUnits, 240 * 10)
                        .build())
                .withMember(OBD::getTriplets, AfpBuilder.of(ObjectAreaSize::new)
                        .with(ObjectAreaSize::setSizeType, ObjectAreaSizeSizeType.CONST_OBJECT_AREA_SIZE_VALUE)
                        .with(ObjectAreaSize::setXoaSize, 120) // 1/2 inch
                        .with(ObjectAreaSize::setYoaSize, 120)
                        .build())
                .build();

        OBP obp = AfpBuilder.of(OBP::new)
                .with(OBP::setOAPosID, 1)
                .with(OBP::setRGLength, OBPRGLength.CONST_LENGTH23_VALUE)
                .with(OBP::setXoaOset, xpos)
                .with(OBP::setYoaOset, ypos)
                .with(OBP::setXoaOrent, OBPXoaOrent.CONST0DEGREES_VALUE)
                .with(OBP::setYoaOrent, OBPYoaOrent.CONST90DEGREES_VALUE)
                .with(OBP::setXocaOset, 0)
                .with(OBP::setYocaOset, 0)
                .with(OBP::setXocaOrent, OBPXocaOrent.CONST0DEGREES_VALUE)
                .with(OBP::setYocaOrent, OBPYocaOrent.CONST90DEGREES_VALUE)
                .with(OBP::setRefCSys, OBPRefCSys.CONST_PAGE_OR_OVERLAY_VALUE)
                .build();

        MBC mbc = AfpBuilder.of(MBC::new)
                .withMember(MBC::getRG, AfpBuilder.of(MBCRG::new)
                        .withMember(MBCRG::getTriplets, AfpBuilder.of(MappingOption::new)
                                .with(MappingOption::setMapValue, MappingOptionMapValue.CONST_POSITION_VALUE)
                                .build())
                        .build())
                .build();

        BDD bdd = AfpBuilder.of(BDD::new)
                .with(BDD::setUBASE, BDDUBASE.CONST10IN_VALUE)
                .with(BDD::setReserved, 0)
                .with(BDD::setXUPUB, 3000) // 300 dpi
                .with(BDD::setYUPUB, 300)
                .with(BDD::setXEXTENT, 65535)
                .with(BDD::setYEXTENT, 65535)
                .with(BDD::setReserved2, 0)
                .with(BDD::setTYPE, BDDTYPE.CONST_DATA_MATRIX_VALUE)
                .with(BDD::setMOD, 0)
                .with(BDD::setLID, 255)
                .with(BDD::setCOLOR, BDDCOLOR.CONST_DEVICEDEFAULT_VALUE)
                .with(BDD::setMODULEWIDTH, 16)
                .with(BDD::setELEMENTHEIGHT, 65535)
                .build();

        EOG eog = AfpBuilder.of(EOG::new)
                .build();

        BDA bda = AfpBuilder.of(BDA::new)
                .with(BDA::setFlags, 128) // No HRI, no Asterisk
                .with(BDA::setXoffset, 1)
                .with(BDA::setYoffset, 1)
                .with(BDA::setData, data)
                .build();

        EBC ebc = AfpBuilder.of(EBC::new)                                            // End Page
                .build();

        EPG epg = AfpBuilder.of(EPG::new)                                            // End Page
                .build();

        EDT edt = AfpBuilder.of(EDT::new)                                            // End Document
                .build();


        for (SF sf : Arrays.asList(bdt, bpg, bag, pgd, eag, bbc, bog, obd, obp, mbc, bdd, eog, bda, ebc, epg, edt)) {
            out.writeStructuredField(sf);
        }
    }

    public static void main(String[] args) {
        try {
            new CreatePageWithBarcode().createAFPwithPage(new AfpOutputStream(new FileOutputStream("testbcoca.afp")));
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

}
