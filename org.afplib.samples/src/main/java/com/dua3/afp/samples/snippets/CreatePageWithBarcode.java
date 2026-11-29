package com.dua3.afp.samples.snippets;

import java.io.FileOutputStream;
import java.io.IOException;
import java.util.Arrays;

import com.dua3.afp.lib.AfpBuilder;
import com.dua3.afp.lib.afplib.BAG;
import com.dua3.afp.lib.afplib.BBC;
import com.dua3.afp.lib.afplib.BDA;
import com.dua3.afp.lib.afplib.BDD;
import com.dua3.afp.lib.afplib.BDDCOLOR;
import com.dua3.afp.lib.afplib.BDDTYPE;
import com.dua3.afp.lib.afplib.BDDUBASE;
import com.dua3.afp.lib.afplib.BDT;
import com.dua3.afp.lib.afplib.BOG;
import com.dua3.afp.lib.afplib.BPG;
import com.dua3.afp.lib.afplib.CGCSGID;
import com.dua3.afp.lib.afplib.DescriptorPosition;
import com.dua3.afp.lib.afplib.EAG;
import com.dua3.afp.lib.afplib.EBC;
import com.dua3.afp.lib.afplib.EDT;
import com.dua3.afp.lib.afplib.EOG;
import com.dua3.afp.lib.afplib.EPG;
import com.dua3.afp.lib.afplib.MBC;
import com.dua3.afp.lib.afplib.MBCRG;
import com.dua3.afp.lib.afplib.MappingOption;
import com.dua3.afp.lib.afplib.MappingOptionMapValue;
import com.dua3.afp.lib.afplib.MeasurementUnits;
import com.dua3.afp.lib.afplib.MeasurementUnitsXoaBase;
import com.dua3.afp.lib.afplib.MeasurementUnitsYoaBase;
import com.dua3.afp.lib.afplib.OBD;
import com.dua3.afp.lib.afplib.OBP;
import com.dua3.afp.lib.afplib.OBPRGLength;
import com.dua3.afp.lib.afplib.OBPRefCSys;
import com.dua3.afp.lib.afplib.OBPXoaOrent;
import com.dua3.afp.lib.afplib.OBPXocaOrent;
import com.dua3.afp.lib.afplib.OBPYoaOrent;
import com.dua3.afp.lib.afplib.OBPYocaOrent;
import com.dua3.afp.lib.afplib.ObjectAreaSize;
import com.dua3.afp.lib.afplib.ObjectAreaSizeSizeType;
import com.dua3.afp.lib.afplib.PGD;
import com.dua3.afp.lib.afplib.PGDXpgBase;
import com.dua3.afp.lib.afplib.PGDYpgBase;
import com.dua3.afp.lib.base.SF;
import com.dua3.afp.lib.io.AfpOutputStream;

/**
 * Demonstration on how to create a new AFP file with a page and some text on it.
 *
 */
public class CreatePageWithBarcode {

    public void createAFPwithPage(AfpOutputStream out) throws IOException {

        int xpos = 100;
        int ypos = 100;

        byte[] data = {0x00, 0x00, 0x12, 0x00, 0x12, 0x00, 0x00, 0x00, 0x00, 0x00,  // some DMC specific introducer - see BCOCA spec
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
