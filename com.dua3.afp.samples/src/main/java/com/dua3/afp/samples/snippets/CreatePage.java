package com.dua3.afp.samples.snippets;

import java.io.FileOutputStream;
import java.io.IOException;
import java.nio.charset.Charset;
import java.util.Arrays;

import com.dua3.afp.lib.AfpBuilder;
import com.dua3.afp.lib.afplib.AMB;
import com.dua3.afp.lib.afplib.AMI;
import com.dua3.afp.lib.afplib.BAG;
import com.dua3.afp.lib.afplib.BDT;
import com.dua3.afp.lib.afplib.BPG;
import com.dua3.afp.lib.afplib.BPT;
import com.dua3.afp.lib.afplib.CGCSGID;
import com.dua3.afp.lib.afplib.EAG;
import com.dua3.afp.lib.afplib.EDT;
import com.dua3.afp.lib.afplib.EPG;
import com.dua3.afp.lib.afplib.EPT;
import com.dua3.afp.lib.afplib.FullyQualifiedName;
import com.dua3.afp.lib.afplib.FullyQualifiedNameFQNFormat;
import com.dua3.afp.lib.afplib.FullyQualifiedNameFQNType;
import com.dua3.afp.lib.afplib.MCF;
import com.dua3.afp.lib.afplib.MCFRG;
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
public class CreatePage {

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


        for (SF sf : Arrays.asList(bdt, bpg, bag, mcf, pgd, ptd, eag, bpt, ptx, ept, epg, edt)) {
            out.writeStructuredField(sf);
        }
    }

    public static void main(String[] args) {
        try {
            new CreatePage().createAFPwithPage(new AfpOutputStream(new FileOutputStream("test.afp")));
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

}
