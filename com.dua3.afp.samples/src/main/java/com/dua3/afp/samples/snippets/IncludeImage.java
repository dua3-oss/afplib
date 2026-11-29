package com.dua3.afp.samples.snippets;

import java.io.BufferedInputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;

import com.dua3.afp.lib.AfpBuilder;
import com.dua3.afp.lib.afplib.AfplibFactory;
import com.dua3.afp.lib.afplib.BAG;
import com.dua3.afp.lib.afplib.BDT;
import com.dua3.afp.lib.afplib.BOC;
import com.dua3.afp.lib.afplib.BOG;
import com.dua3.afp.lib.afplib.BPG;
import com.dua3.afp.lib.afplib.BRG;
import com.dua3.afp.lib.afplib.BRS;
import com.dua3.afp.lib.afplib.CGCSGID;
import com.dua3.afp.lib.afplib.DescriptorPosition;
import com.dua3.afp.lib.afplib.EAG;
import com.dua3.afp.lib.afplib.EDT;
import com.dua3.afp.lib.afplib.EOC;
import com.dua3.afp.lib.afplib.EOG;
import com.dua3.afp.lib.afplib.EPG;
import com.dua3.afp.lib.afplib.ERG;
import com.dua3.afp.lib.afplib.ERS;
import com.dua3.afp.lib.afplib.FullyQualifiedName;
import com.dua3.afp.lib.afplib.FullyQualifiedNameFQNFormat;
import com.dua3.afp.lib.afplib.FullyQualifiedNameFQNType;
import com.dua3.afp.lib.afplib.IOB;
import com.dua3.afp.lib.afplib.IOBObjType;
import com.dua3.afp.lib.afplib.IOBRefCSys;
import com.dua3.afp.lib.afplib.IOBXoaOrent;
import com.dua3.afp.lib.afplib.IOBYoaOrent;
import com.dua3.afp.lib.afplib.MCD;
import com.dua3.afp.lib.afplib.MCDRG;
import com.dua3.afp.lib.afplib.MDR;
import com.dua3.afp.lib.afplib.MDRRG;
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
import com.dua3.afp.lib.afplib.ResourceObjectType;
import com.dua3.afp.lib.afplib.ResourceObjectTypeObjType;
import com.dua3.afp.lib.io.AfpOutputStream;

public class IncludeImage {

    public void createAFPWithObjectContainerImage(AfpOutputStream out, File image) throws IOException {

        int dpi = 300; // TODO adjust to image content
        int width = 712;
        int height = 498;

        byte[] imageType = {0x06, 0x07, 0x2B, 0x12, 0x00, 0x04, 0x01, 0x01, 0x0E, 0x00, 0x00, 0x00, 0x00, 0x00, 0x00, 0x00};
        String ext = image.getName().substring(image.getName().indexOf('.'));

        // TODO if image is not a tiff change imageType

        out.writeStructuredField(AfpBuilder.of(BRG::new)
                .withMember(BRG::getTriplets, AfpBuilder.of(CGCSGID::new)
                        .with(CGCSGID::setCPGID, 500)            // EBCDIC encoding
                        .with(CGCSGID::setGCSGID, 65535)
                        .build())
                .build());

        out.writeStructuredField(AfpBuilder.of(BRS::new)
                .withMember(BRS::getTriplets, AfpBuilder.of(ObjectClassification::new)
                        .with(ObjectClassification::setObjClass, ObjectClassificationObjClass.CONST_TIMEINVARIANT_VALUE)
                        .with(ObjectClassification::setStrucFlgs, 64512) // container, environment group and data in OCD
                        .with(ObjectClassification::setRegObjId, imageType)
                        .build())
                .withMember(BRS::getTriplets, AfpBuilder.of(ResourceObjectType::new)
                        .with(ResourceObjectType::setObjType, ResourceObjectTypeObjType.CONST_OBJECT_CONTAINER_VALUE)
                        .with(ResourceObjectType::setConData, new byte[]{0x00, 0x00, 0x00, 0x00, 0x00, 0x00, 0x00})
                        .build())
                .with(BRS::setRSName, "OC000001")
                .build());

        out.writeStructuredField(AfpBuilder.of(BOC::new)
                .with(BOC::setObjCName, "OC000001")
                .withMember(BOC::getTriplets, AfpBuilder.of(ObjectClassification::new)
                        .with(ObjectClassification::setObjClass, ObjectClassificationObjClass.CONST_TIMEINVARIANT_VALUE)
                        .with(ObjectClassification::setStrucFlgs, 64512) // container, environment group and data in OCD
                        .with(ObjectClassification::setRegObjId, imageType)
                        .build())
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
                        .with(ObjectAreaSize::setXoaSize, width)
                        .with(ObjectAreaSize::setYoaSize, height)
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
                                .with(MappingOption::setMapValue, MappingOptionMapValue.CONST_SCALETOFIT_VALUE)
                                .build())
                        .build())
                .build());

        out.writeStructuredField(AfpBuilder.of(EOG::new)
                .build());

        // now read image content into OCD but max 32k per structured field
        try (BufferedInputStream in = new BufferedInputStream(new FileInputStream(image))) {

            long toRead = image.length();
            byte[] buffer = new byte[32000];

            while (toRead > 0) {
                int len = in.read(buffer);
                if (len <= 0) break;

                byte[] b = new byte[len];

                System.arraycopy(buffer, 0, b, 0, len);

                OCD ocd = AfplibFactory.INSTANCE.createOCD();
                ocd.setObjCdat(b);
                out.writeStructuredField(ocd);

                toRead -= len;
            }

        }

        out.writeStructuredField(AfpBuilder.of(EOC::new).build());

        out.writeStructuredField(AfpBuilder.of(ERS::new).build());

        out.writeStructuredField(AfpBuilder.of(ERG::new).build());

        // End of resource group containing the image as an object container

        out.writeStructuredField(AfpBuilder.of(BDT::new)                            // Begin Document
                .with(BDT::setDocName, "MYFIRST")
                .withMember(BDT::getTriplets, AfpBuilder.of(CGCSGID::new)
                        .with(CGCSGID::setGCSGID, 65535)
                        .with(CGCSGID::setCPGID, 500)            // Encode all CHARs in EBCDIC
                        .build())
                .build());

        out.writeStructuredField(AfpBuilder.of(BPG::new)                           // Begin Page
                .with(BPG::setPageName, "00000001")
                .build());

        out.writeStructuredField(AfpBuilder.of(BAG::new)                          // Active Environment Group
                .build());

        out.writeStructuredField(AfpBuilder.of(MDR::new)
                .withMember(MDR::getRG, AfpBuilder.of(MDRRG::new)
                        .withMember(MDRRG::getTriplets, AfpBuilder.of(FullyQualifiedName::new)
                                .with(FullyQualifiedName::setFQNType, FullyQualifiedNameFQNType.CONST_OTHER_OBJECT_DATA_REFERENCE_VALUE)
                                .with(FullyQualifiedName::setFQNFormat, FullyQualifiedNameFQNFormat.CONST_CHARACTERSTRING_VALUE)
                                .with(FullyQualifiedName::setFQName, "OC000001")
                                .build())
                        .withMember(MDRRG::getTriplets, AfpBuilder.of(ObjectClassification::new)
                                .with(ObjectClassification::setObjClass, ObjectClassificationObjClass.CONST_TIMEINVARIANT_VALUE)
                                .with(ObjectClassification::setStrucFlgs, 64512) // container, environment group and data in OCD
                                .with(ObjectClassification::setRegObjId, imageType)
                                .build())
                        .build())
                .build());

        out.writeStructuredField(AfpBuilder.of(PGD::new)                            // Page descriptor
                .with(PGD::setXpgBase, PGDXpgBase.CONST10INCHES_VALUE)
                .with(PGD::setYpgBase, PGDYpgBase.CONST10INCHES_VALUE)
                .with(PGD::setXpgUnits, 14400)                  // 1440 dpi resolution
                .with(PGD::setYpgUnits, 14400)                  // 1440 dpi resolution
                .with(PGD::setXpgSize, 12240)                   // 8.5 inch
                .with(PGD::setYpgSize, 15840)                   // 11 inch
                .with(PGD::setReserved, 0)
                .build());

        out.writeStructuredField(AfpBuilder.of(EAG::new).build());

        out.writeStructuredField(AfpBuilder.of(IOB::new)
                .with(IOB::setObjName, "OC000001")
                .with(IOB::setObjType, IOBObjType.CONST_OTHEROBJECTDATA_VALUE)
                .with(IOB::setXoaOset, 300)
                .with(IOB::setYoaOset, 150)
                .with(IOB::setXoaOrent, IOBXoaOrent.CONST0DEGREES_VALUE)
                .with(IOB::setYoaOrent, IOBYoaOrent.CONST90DEGREES_VALUE)
                .with(IOB::setXocaOset, 0)
                .with(IOB::setYocaOset, 0)
                .with(IOB::setRefCSys, IOBRefCSys.CONST_PAGEOROVERLAYCOORDINATESYSTEM_VALUE)
                .withMember(IOB::getTriplets, AfpBuilder.of(ObjectClassification::new)
                        .with(ObjectClassification::setObjClass, ObjectClassificationObjClass.CONST_TIMEINVARIANT_VALUE)
                        .with(ObjectClassification::setStrucFlgs, 64512) // container, environment group and data in OCD
                        .with(ObjectClassification::setRegObjId, imageType)
                        .build())
                .withMember(IOB::getTriplets, AfpBuilder.of(MeasurementUnits::new)
                        .with(MeasurementUnits::setXoaBase, MeasurementUnitsXoaBase.CONST10INCHES_VALUE)
                        .with(MeasurementUnits::setYoaBase, MeasurementUnitsYoaBase.CONST10INCHES_VALUE)
                        .with(MeasurementUnits::setXoaUnits, dpi * 10)
                        .with(MeasurementUnits::setYoaUnits, dpi * 10)
                        .build())
                .withMember(IOB::getTriplets, AfpBuilder.of(ObjectAreaSize::new)
                        .with(ObjectAreaSize::setSizeType, ObjectAreaSizeSizeType.CONST_OBJECT_AREA_SIZE_VALUE)
                        .with(ObjectAreaSize::setXoaSize, width)
                        .with(ObjectAreaSize::setYoaSize, height)
                        .build())
                .build());

        out.writeStructuredField(AfpBuilder.of(EPG::new).build());

        out.writeStructuredField(AfpBuilder.of(EDT::new).build());

    }

    public static void main(String[] args) {
        try {
            new IncludeImage().createAFPWithObjectContainerImage(new AfpOutputStream(new FileOutputStream(args[0])), new File(args[1]));
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

}
