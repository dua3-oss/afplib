package com.dua3.afp.samples;

import java.io.BufferedInputStream;
import java.io.BufferedOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;

import com.dua3.afp.lib.AfpBuilder;
import com.dua3.afp.lib.afplib.AfplibFactory;
import com.dua3.afp.lib.afplib.BAG;
import com.dua3.afp.lib.afplib.BMO;
import com.dua3.afp.lib.afplib.BOC;
import com.dua3.afp.lib.afplib.BOG;
import com.dua3.afp.lib.afplib.BRS;
import com.dua3.afp.lib.afplib.CDD;
import com.dua3.afp.lib.afplib.CDDXocBase;
import com.dua3.afp.lib.afplib.CDDYocBase;
import com.dua3.afp.lib.afplib.DescriptorPosition;
import com.dua3.afp.lib.afplib.EAG;
import com.dua3.afp.lib.afplib.EMO;
import com.dua3.afp.lib.afplib.EOC;
import com.dua3.afp.lib.afplib.EOG;
import com.dua3.afp.lib.afplib.ERS;
import com.dua3.afp.lib.afplib.MCD;
import com.dua3.afp.lib.afplib.MCDRG;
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

public class PDF2Overlay {

    private String ins;
    private String outs;

    public PDF2Overlay(String in, String out) {
        this.ins = in;
        this.outs = out;
    }

    public static void main(String[] args) {

        new PDF2Overlay(args[0], args[1]).run();

    }

    void run() {
        int dpi = 360;
        int xsize = 2976;
        int ysize = 4209;

        try (InputStream fin = new BufferedInputStream(new FileInputStream(ins));
             AfpOutputStream out = new AfpOutputStream(new BufferedOutputStream(new FileOutputStream(outs)))) {

            String ovlName = String.format("%8s", new File(outs).getName()).substring(0, 8);

            out.writeStructuredField(AfpBuilder.of(BRS::new)
                    .with(BRS::setRSName, ovlName)
                    .withMember(BRS::getTriplets, AfpBuilder.of(ResourceObjectType::new)
                            .with(ResourceObjectType::setObjType, ResourceObjectTypeObjType.CONST_OVERLAY_VALUE)
                            .with(ResourceObjectType::setConData, new byte[]{0, 0, 0, 0, 0, 0, 0})
                            .build())
                    .build());

            out.writeStructuredField(AfpBuilder.of(BMO::new)
                    .with(BMO::setOvlyName, ovlName)
                    .build());

            out.writeStructuredField(AfpBuilder.of(BAG::new)
                    .build());

            out.writeStructuredField(AfpBuilder.of(PGD::new)
                    .with(PGD::setXpgBase, PGDXpgBase.CONST10INCHES_VALUE)
                    .with(PGD::setYpgBase, PGDYpgBase.CONST10INCHES_VALUE)
                    .with(PGD::setXpgUnits, dpi * 10)
                    .with(PGD::setYpgUnits, dpi * 10)
                    .with(PGD::setXpgSize, xsize)
                    .with(PGD::setYpgSize, ysize)
                    .with(PGD::setReserved, 0)
                    .build());

            out.writeStructuredField(AfpBuilder.of(EAG::new)
                    .build());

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

            out.writeStructuredField(AfpBuilder.of(EMO::new)
                    .with(EMO::setOvlyName, ovlName)
                    .build());

            out.writeStructuredField(AfpBuilder.of(ERS::new)
                    .with(ERS::setRSName, ovlName)
                    .build());

        } catch (IOException e) {
            e.printStackTrace();
        }
    }

}
