package org.afplib.samples.snippets;

import java.io.BufferedInputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;

import org.afplib.AfpBuilder;
import org.afplib.afplib.AfplibFactory;
import org.afplib.afplib.BAG;
import org.afplib.afplib.BDT;
import org.afplib.afplib.BOC;
import org.afplib.afplib.BOG;
import org.afplib.afplib.BPG;
import org.afplib.afplib.BRG;
import org.afplib.afplib.BRS;
import org.afplib.afplib.CGCSGID;
import org.afplib.afplib.DescriptorPosition;
import org.afplib.afplib.EAG;
import org.afplib.afplib.EDT;
import org.afplib.afplib.EOC;
import org.afplib.afplib.EOG;
import org.afplib.afplib.EPG;
import org.afplib.afplib.ERG;
import org.afplib.afplib.ERS;
import org.afplib.afplib.FullyQualifiedName;
import org.afplib.afplib.FullyQualifiedNameFQNFormat;
import org.afplib.afplib.FullyQualifiedNameFQNType;
import org.afplib.afplib.IOB;
import org.afplib.afplib.IOBObjType;
import org.afplib.afplib.IOBRefCSys;
import org.afplib.afplib.IOBXoaOrent;
import org.afplib.afplib.IOBYoaOrent;
import org.afplib.afplib.MCD;
import org.afplib.afplib.MCDRG;
import org.afplib.afplib.MDR;
import org.afplib.afplib.MDRRG;
import org.afplib.afplib.MPO;
import org.afplib.afplib.MPORG;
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
import org.afplib.afplib.OCD;
import org.afplib.afplib.ObjectAreaSize;
import org.afplib.afplib.ObjectAreaSizeSizeType;
import org.afplib.afplib.ObjectClassification;
import org.afplib.afplib.ObjectClassificationObjClass;
import org.afplib.afplib.PGD;
import org.afplib.afplib.PGDXpgBase;
import org.afplib.afplib.PGDYpgBase;
import org.afplib.afplib.ResourceObjectType;
import org.afplib.afplib.ResourceObjectTypeObjType;
import org.afplib.io.AfpOutputStream;

public class IncludeImage {

    public void createAFPWithObjectContainerImage(AfpOutputStream out, File image) throws IOException {

        int dpi = 300; // TODO adjust to image content
        int width = 712;
        int height = 498;
        
        byte[] imageType = new byte[] { 0x06, 0x07, 0x2B, 0x12, 0x00, 0x04, 0x01, 0x01, 0x0E, 0x00, 0x00, 0x00, 0x00, 0x00, 0x00, 0x00 };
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
                        .with(ResourceObjectType::setConData, new byte [] { 0x00, 0x00, 0x00, 0x00, 0x00, 0x00, 0x00 })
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
        try(BufferedInputStream in = new BufferedInputStream(new FileInputStream(image))) {

            long toRead = image.length();
            byte[] buffer = new byte[32000];
            
            while(toRead > 0) {
                int len = in.read(buffer);
                if(len <= 0) break;
                
                byte[] b = new byte[len];
                
                System.arraycopy(buffer, 0, b, 0, len);
                
                OCD ocd = AfplibFactory.eINSTANCE.createOCD();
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
