package com.dua3.afp.samples.snippets;

import java.io.BufferedInputStream;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.Charset;
import java.util.Arrays;

import com.dua3.afp.lib.AfpBuilder;
import com.dua3.afp.lib.afplib.AMB;
import com.dua3.afp.lib.afplib.AMI;
import com.dua3.afp.lib.afplib.AfplibFactory;
import com.dua3.afp.lib.afplib.BAG;
import com.dua3.afp.lib.afplib.BDT;
import com.dua3.afp.lib.afplib.BOC;
import com.dua3.afp.lib.afplib.BOG;
import com.dua3.afp.lib.afplib.BPG;
import com.dua3.afp.lib.afplib.BPT;
import com.dua3.afp.lib.afplib.CDD;
import com.dua3.afp.lib.afplib.CDDXocBase;
import com.dua3.afp.lib.afplib.CDDYocBase;
import com.dua3.afp.lib.afplib.CGCSGID;
import com.dua3.afp.lib.afplib.DescriptorPosition;
import com.dua3.afp.lib.afplib.EAG;
import com.dua3.afp.lib.afplib.EDT;
import com.dua3.afp.lib.afplib.EOC;
import com.dua3.afp.lib.afplib.EOG;
import com.dua3.afp.lib.afplib.EPG;
import com.dua3.afp.lib.afplib.EPT;
import com.dua3.afp.lib.afplib.FullyQualifiedName;
import com.dua3.afp.lib.afplib.FullyQualifiedNameFQNFormat;
import com.dua3.afp.lib.afplib.FullyQualifiedNameFQNType;
import com.dua3.afp.lib.afplib.MCD;
import com.dua3.afp.lib.afplib.MCDRG;
import com.dua3.afp.lib.afplib.MCF;
import com.dua3.afp.lib.afplib.MCFRG;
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
import com.dua3.afp.lib.afplib.OCD;
import com.dua3.afp.lib.afplib.ObjectAreaSize;
import com.dua3.afp.lib.afplib.ObjectAreaSizeSizeType;
import com.dua3.afp.lib.afplib.ObjectClassification;
import com.dua3.afp.lib.afplib.ObjectClassificationObjClass;
import com.dua3.afp.lib.afplib.PGD;
import com.dua3.afp.lib.afplib.PGDXpgBase;
import com.dua3.afp.lib.afplib.PGDYpgBase;
import com.dua3.afp.lib.afplib.PTD;
import com.dua3.afp.lib.afplib.PTDXPBASE;
import com.dua3.afp.lib.afplib.PTDYPBASE;
import com.dua3.afp.lib.afplib.PTX;
import com.dua3.afp.lib.afplib.ResourceLocalIdentifier;
import com.dua3.afp.lib.afplib.ResourceLocalIdentifierResType;
import com.dua3.afp.lib.afplib.SCFL;
import com.dua3.afp.lib.afplib.SEC;
import com.dua3.afp.lib.afplib.SECCOLSPCE;
import com.dua3.afp.lib.afplib.STO;
import com.dua3.afp.lib.afplib.STOBORNTION;
import com.dua3.afp.lib.afplib.STOIORNTION;
import com.dua3.afp.lib.afplib.TRN;
import com.dua3.afp.lib.base.SF;
import com.dua3.afp.lib.io.AfpOutputStream;

/**
 * Demonstration on how to create a new AFP file with a page and some text on it.
 *
 */
public class CreatePageWithPDFObject {

    public void createAFPwithPage(AfpOutputStream out) throws IOException {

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

        MCF mcf = AfpBuilder.of(MCF::new)                                            // Map coded font
                .withMember(MCF::getRG, AfpBuilder.of(MCFRG::new)
                        .withMember(MCFRG::getTriplets, AfpBuilder.of(FullyQualifiedName::new)
                                .with(FullyQualifiedName::setFQNType, FullyQualifiedNameFQNType.CONST_CODE_PAGE_NAME_REFERENCE_VALUE)
                                .with(FullyQualifiedName::setFQNFormat, FullyQualifiedNameFQNFormat.CONST_CHARACTERSTRING_VALUE)
                                .with(FullyQualifiedName::setFQName, "T1000395")  // codepage
                                .build())            // Codepage reference
                        .withMember(MCFRG::getTriplets, AfpBuilder.of(FullyQualifiedName::new)
                                .with(FullyQualifiedName::setFQNType, FullyQualifiedNameFQNType.CONST_FONT_CHARACTER_SET_NAME_REFERENCE_VALUE)
                                .with(FullyQualifiedName::setFQNFormat, FullyQualifiedNameFQNFormat.CONST_CHARACTERSTRING_VALUE)
                                .with(FullyQualifiedName::setFQName, "C1N20000")  // Font
                                .build())            // Font reference
                        .withMember(MCFRG::getTriplets, AfpBuilder.of(ResourceLocalIdentifier::new)
                                .with(ResourceLocalIdentifier::setResType, ResourceLocalIdentifierResType.CONST_CODED_FONT_VALUE)
                                .with(ResourceLocalIdentifier::setResLID, 1) // identifier
                                .build())
                        .build())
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

        PTD ptd = AfpBuilder.of(PTD::new)                                            // Page Text Descriptor
                .with(PTD::setXPBASE, PTDXPBASE.CONST_TENINCHES_VALUE)
                .with(PTD::setYPBASE, PTDYPBASE.CONST_TENINCHES_VALUE)
                .with(PTD::setXPUNITVL, 14400)                    // 1440 dpi resolution
                .with(PTD::setYPUNITVL, 14400)                    // 1440 dpi resolution
                .with(PTD::setXPEXTENT, 12240)                    // 8.5 inch
                .with(PTD::setYPEXTENT, 15840)                    // 11 inch
                .build();

        EAG eag = AfpBuilder.of(EAG::new)
                .build();

        BPT bpt = AfpBuilder.of(BPT::new)
                .build();

        byte[] text = new String("Hello World").getBytes(Charset.forName("IBM500")); // Encode our text in EBCDIC

        PTX ptx = AfpBuilder.of(PTX::new)
                .withMember(PTX::getCS, AfpBuilder.of(STO::new)                                // Text Orientation -> Left to Right // Top to Bottom
                        .with(STO::setIORNTION, STOIORNTION.CONST0DEGREES_VALUE)
                        .with(STO::setBORNTION, STOBORNTION.CONST90DEGREES_VALUE)
                        .build())
                .withMember(PTX::getCS, AfpBuilder.of(AMB::new)
                        .with(AMB::setDSPLCMNT, 1440)            // Text Cursor to 1 inch from top edge of the paper
                        .build())
                .withMember(PTX::getCS, AfpBuilder.of(AMI::new)
                        .with(AMI::setDSPLCMNT, 720)                // Text Cursor to 0.5 inches from left edge of the paper
                        .build())
                .withMember(PTX::getCS, AfpBuilder.of(SEC::new)                                // Text Color
                        .with(SEC::setCOLSPCE, SECCOLSPCE.CONST_CMYK_VALUE)
                        .with(SEC::setCOLSIZE1, 8)
                        .with(SEC::setCOLSIZE2, 8)
                        .with(SEC::setCOLSIZE3, 8)
                        .with(SEC::setCOLSIZE4, 8)
                        .with(SEC::setCOLVALUE, new byte[]{(byte) 0x90, (byte) 0xB2, 0x00, 0x00})
                        .build())
                .withMember(PTX::getCS, AfpBuilder.of(SCFL::new)
                        .with(SCFL::setLID, 1)                    // identifier mapped in MCF above
                        .build())
                .withMember(PTX::getCS, AfpBuilder.of(TRN::new)
                        .with(TRN::setTRNDATA, text)
                        .build())
                .build();

        EPT ept = AfpBuilder.of(EPT::new)
                .build();

        EPG epg = AfpBuilder.of(EPG::new)                                            // End Page
                .build();

        EDT edt = AfpBuilder.of(EDT::new)                                            // End Document
                .build();


        for (SF sf : Arrays.asList(bdt, bpg, bag, mcf, pgd, ptd, eag)) {
            out.writeStructuredField(sf);
        }

        int dpi = 360;
        int xsize = 2976;
        int ysize = 4209;
        InputStream fin = new BufferedInputStream(new FileInputStream("testdata/mushrooms.pdf"));
        pdfoc(dpi, xsize, ysize, fin, out, "MUSHROOM");

        for (SF sf : Arrays.asList(bpt, ptx, ept, epg, edt)) {
            out.writeStructuredField(sf);
        }

    }

    private void pdfoc(int dpi, int xsize, int ysize, InputStream fin, AfpOutputStream out, String ovlName)
            throws IOException {

        out.writeStructuredField(AfpBuilder.of(BOC::new)
                .withMember(BOC::getTriplets, AfpBuilder.of(ObjectClassification::new)
                        .with(ObjectClassification::setObjClass, ObjectClassificationObjClass.CONST_TIMEINVARIANT_VALUE)
                        .with(ObjectClassification::setStrucFlgs, 64512)
                        .with(ObjectClassification::setRegObjId, new byte[]{0x06, 0x07, 0x2b, 0x12, 0x00, 0x04, 0x01, 0x01, 0x3f, 0x00, 0x00, 0x00, 0x00, 0x00, 0x00, 0x00})
                        .build())
                .with(BOC::setObjCName, ovlName)
                .build());

        out.writeStructuredField(AfpBuilder.of(BOG::new)
                .build());

        out.writeStructuredField(AfpBuilder.of(OBD::new)
                .withMember(OBD::getTriplets, AfpBuilder.of(DescriptorPosition::new)
                        .with(DescriptorPosition::setDesPosID, 1)
                        .build())
                .withMember(OBD::getTriplets, AfpBuilder.of(MeasurementUnits::new)
                        .with(MeasurementUnits::setXoaBase, MeasurementUnitsXoaBase.CONST10INCHES_VALUE)
                        .with(MeasurementUnits::setYoaBase, MeasurementUnitsYoaBase.CONST10INCHES_VALUE)
                        .with(MeasurementUnits::setXoaUnits, dpi * 10)
                        .with(MeasurementUnits::setYoaUnits, dpi * 10)
                        .build())
                .withMember(OBD::getTriplets, AfpBuilder.of(ObjectAreaSize::new)
                        .with(ObjectAreaSize::setSizeType, ObjectAreaSizeSizeType.CONST_OBJECT_AREA_SIZE_VALUE)
                        .with(ObjectAreaSize::setXoaSize, xsize)
                        .with(ObjectAreaSize::setYoaSize, ysize)
                        .build())
                .build());

        out.writeStructuredField(AfpBuilder.of(OBP::new)
                .with(OBP::setOAPosID, 1)
                .with(OBP::setRGLength, OBPRGLength.CONST_LENGTH23_VALUE)
                .with(OBP::setXoaOset, 0)
                .with(OBP::setYoaOset, 0)
                .with(OBP::setXoaOrent, OBPXoaOrent.CONST0DEGREES_VALUE)
                .with(OBP::setYoaOrent, OBPYoaOrent.CONST90DEGREES_VALUE)
                .with(OBP::setXocaOset, 0)
                .with(OBP::setYocaOset, 0)
                .with(OBP::setXocaOrent, OBPXocaOrent.CONST0DEGREES_VALUE)
                .with(OBP::setYocaOrent, OBPYocaOrent.CONST90DEGREES_VALUE)
                .with(OBP::setRefCSys, OBPRefCSys.CONST_PAGE_OR_OVERLAY_VALUE)
                .build());

        out.writeStructuredField(AfpBuilder.of(MCD::new)
                .withMember(MCD::getRG, AfpBuilder.of(MCDRG::new)
                        .withMember(MCDRG::getTriplets, AfpBuilder.of(MappingOption::new)
                                .with(MappingOption::setMapValue, MappingOptionMapValue.CONST_POSITIONANDTRIM_VALUE)
                                .build())
                        .build())
                .build());

        out.writeStructuredField(AfpBuilder.of(CDD::new)
                .with(CDD::setXocBase, CDDXocBase.CONST10IN_VALUE)
                .with(CDD::setYocBase, CDDYocBase.CONST10IN_VALUE)
                .with(CDD::setXocUnits, dpi * 10)
                .with(CDD::setYocUnits, dpi * 10)
                .with(CDD::setXocSize, xsize)
                .with(CDD::setXocSize, ysize)
                .build());

        out.writeStructuredField(AfpBuilder.of(EOG::new)
                .build());


        int MAX_OCD_SIZE = 30000;
        byte[] buffer = new byte[MAX_OCD_SIZE];
        int l;
        while ((l = fin.read(buffer)) > 0) {
            OCD ocd = AfplibFactory.INSTANCE.createOCD();
            byte[] c = new byte[l];
            System.arraycopy(buffer, 0, c, 0, l);
            ocd.setObjCdat(c);
            out.writeStructuredField(ocd);
        }

        out.writeStructuredField(AfpBuilder.of(EOC::new)
                .with(EOC::setObjCName, ovlName)
                .build());
    }

    public static void main(String[] args) {
        try {
            new CreatePageWithPDFObject().createAFPwithPage(new AfpOutputStream(new FileOutputStream("pdfoc-test.afp")));
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

}
