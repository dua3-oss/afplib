package org.afplib.samples.snippets;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.nio.file.Files;
import java.util.Arrays;
import java.util.LinkedList;
import java.util.List;

import org.afplib.AfpBuilder;
import org.afplib.afplib.BAG;
import org.afplib.afplib.BDT;
import org.afplib.afplib.BIM;
import org.afplib.afplib.BOG;
import org.afplib.afplib.BPG;
import org.afplib.afplib.BandImage;
import org.afplib.afplib.BandImageData;
import org.afplib.afplib.BandImageRG;
import org.afplib.afplib.BeginImage;
import org.afplib.afplib.BeginSegment;
import org.afplib.afplib.BeginTile;
import org.afplib.afplib.CGCSGID;
import org.afplib.afplib.DescriptorPosition;
import org.afplib.afplib.EAG;
import org.afplib.afplib.EDT;
import org.afplib.afplib.EIM;
import org.afplib.afplib.EOG;
import org.afplib.afplib.EPG;
import org.afplib.afplib.EndImage;
import org.afplib.afplib.EndSegment;
import org.afplib.afplib.EndTile;
import org.afplib.afplib.IDD;
import org.afplib.afplib.IDDUNITBASE;
import org.afplib.afplib.IDESize;
import org.afplib.afplib.IDEStructure;
import org.afplib.afplib.IOCAFunctionSetIdentification;
import org.afplib.afplib.IPD;
import org.afplib.afplib.ImageEncoding;
import org.afplib.afplib.ImageEncodingBITORDR;
import org.afplib.afplib.ImageEncodingCOMPRID;
import org.afplib.afplib.ImageEncodingRECID;
import org.afplib.afplib.MIO;
import org.afplib.afplib.MIORG;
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
import org.afplib.afplib.TilePosition;
import org.afplib.afplib.TileSize;
import org.afplib.afplib.TileTOC;
import org.afplib.base.SF;
import org.afplib.base.Triplet;
import org.afplib.io.AfpOutputStream;
import org.afplib.io.SDFHelper;

/**
 * Demonstration on how to create a new AFP file with a page and some text on it.
 *
 */
public class CreatePageWithIOCAImage {

    public void createAFPwithPage(AfpOutputStream out) throws IOException {

        int dpi = 300;
        int xsize = 800;
        int ysize = 480;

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

        BIM bim = AfpBuilder.of(BIM::new)
                .build();

        BOG bog = AfpBuilder.of(BOG::new)
                .build();

        OBD obd = AfpBuilder.of(OBD::new)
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
                .build();

        OBP obp = AfpBuilder.of(OBP::new)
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
                .build();

        MIO mio = AfpBuilder.of(MIO::new)
                .withMember(MIO::getRG, AfpBuilder.of(MIORG::new)
                        .withMember(MIORG::getTriplets, AfpBuilder.of(MappingOption::new)
                                .with(MappingOption::setMapValue, MappingOptionMapValue.CONST_POSITIONANDTRIM_VALUE)
                                .build())
                        .build())
                .build();

        IDD idd = AfpBuilder.of(IDD::new)
                .with(IDD::setUNITBASE, IDDUNITBASE.CONST10INCHES_VALUE)
                .with(IDD::setXRESOL, dpi * 10)
                .with(IDD::setYRESOL, dpi * 10)
                .with(IDD::setXSIZE, xsize)
                .with(IDD::setYSIZE, ysize)
                .withMember(IDD::getSDFS, AfpBuilder.of(IOCAFunctionSetIdentification::new)
                        .with(IOCAFunctionSetIdentification::setCATEGORY, 1)
                        .with(IOCAFunctionSetIdentification::setFCNSET, 45)
                        .build())
                .build();

        EOG eog = AfpBuilder.of(EOG::new)
                .build();

        BeginSegment beginSegment = AfpBuilder.of(BeginSegment::new).build();
        BeginImage beginImage = AfpBuilder.of(BeginImage::new)
                .with(BeginImage::setOBJTYPE, 255)
                .build();

        TileTOC toc = AfpBuilder.of(TileTOC::new)
                .with(TileTOC::setReserved, 0)
                .build();

        BeginTile beginTile = AfpBuilder.of(BeginTile::new)
                .build();

        TilePosition tilePosition = AfpBuilder.of(TilePosition::new)
                .with(TilePosition::setXOFFSET, 0)
                .with(TilePosition::setYOFFSET, 0)
                .build();

        TileSize tileSize = AfpBuilder.of(TileSize::new)
                .with(TileSize::setTHSIZE, xsize)
                .with(TileSize::setTVSIZE, ysize)
                .build();

        ImageEncoding imageEncoding = AfpBuilder.of(ImageEncoding::new)
                .with(ImageEncoding::setCOMPRID, ImageEncodingCOMPRID.CONST_NO_COMPRESSION_VALUE)
                .with(ImageEncoding::setRECID, ImageEncodingRECID.CONST_RIDIC_VALUE)
                .with(ImageEncoding::setBITORDR, ImageEncodingBITORDR.CONST_LEFTTORIGHT_VALUE)
                .build();

        IDESize ideSize = AfpBuilder.of(IDESize::new)
                .with(IDESize::setIDESZ, 32)   // 4 planes each 8 bit
                .build();

        BandImage bandImage = AfpBuilder.of(BandImage::new)
                .with(BandImage::setBCOUNT, 4)
                .withMember(BandImage::getRg, AfpBuilder.of(BandImageRG::new)
                        .with(BandImageRG::setBITCNT, 8)
                        .build())
                .withMember(BandImage::getRg, AfpBuilder.of(BandImageRG::new)
                        .with(BandImageRG::setBITCNT, 8)
                        .build())
                .withMember(BandImage::getRg, AfpBuilder.of(BandImageRG::new)
                        .with(BandImageRG::setBITCNT, 8)
                        .build())
                .withMember(BandImage::getRg, AfpBuilder.of(BandImageRG::new)
                        .with(BandImageRG::setBITCNT, 8)
                        .build())
                .build();

        IDEStructure ideStructure = AfpBuilder.of(IDEStructure::new)
                .with(IDEStructure::setFLAGS, 0)
                .with(IDEStructure::setFORMAT, 4)
                .with(IDEStructure::setSIZE1, 8)
                .with(IDEStructure::setSIZE2, 8)
                .with(IDEStructure::setSIZE3, 8)
                .with(IDEStructure::setSIZE4, 8)
                .build();

        EndTile endTile = AfpBuilder.of(EndTile::new)
                .build();

        EndImage endImage = AfpBuilder.of(EndImage::new).build();
        EndSegment endSegment = AfpBuilder.of(EndSegment::new).build();

        List<Triplet> triplets = new LinkedList<>();
        triplets.addAll(Arrays.asList(beginSegment, beginImage,
                toc, beginTile, tilePosition, tileSize, imageEncoding, ideSize,
                bandImage, ideStructure));

        // get uncompressed image data separated in 4 planes (CMYK) and
        // split into 30kb chunks
        byte[][] imageData = getImageData();
        for (int i = 0; i < imageData.length; i++) {
            byte[][] chunks = divideArray(imageData[i], 30000);
            for (byte[] chunk : chunks) {
                triplets.add(AfpBuilder.of(BandImageData::new)
                        .with(BandImageData::setBANDNUM, i + 1)
                        .with(BandImageData::setRESERVED, 0)
                        .with(BandImageData::setDATA, chunk)
                        .build());
            }
        }

        triplets.addAll(Arrays.asList(endTile, endImage, endSegment));

        IPD[] ipds = SDFHelper.sdf2ipds(triplets);

        EIM eim = AfpBuilder.of(EIM::new)
                .build();

        EPG epg = AfpBuilder.of(EPG::new)                                            // End Page
                .build();

        EDT edt = AfpBuilder.of(EDT::new)                                            // End Document
                .build();

        for (SF sf : Arrays.asList(bdt, bpg, bag, pgd, eag, bim, bog, obd, obp, mio, idd, eog)) {
            out.writeStructuredField(sf);
        }
        for (SF sf : ipds) {
            out.writeStructuredField(sf);
        }
        for (SF sf : Arrays.asList(eim, epg, edt)) {
            out.writeStructuredField(sf);
        }

    }

    private byte[][] getImageData() throws IOException {

        String[] files = new String[]{
                "testdata/img_800x480_3x8bit_RGB_color_bars_CMYKWRGB_0.dat",
                "testdata/img_800x480_3x8bit_RGB_color_bars_CMYKWRGB_1.dat",
                "testdata/img_800x480_3x8bit_RGB_color_bars_CMYKWRGB_2.dat",
                "testdata/img_800x480_3x8bit_RGB_color_bars_CMYKWRGB_3.dat",
        };

        byte[][] data = new byte[files.length][];

        for (int i = 0; i < files.length; i++) {
            ByteArrayOutputStream bout = new ByteArrayOutputStream();
            Files.copy(new File(files[i]).toPath(), bout);
            data[i] = bout.toByteArray();
        }

        return data;
    }

    private static byte[][] divideArray(byte[] source, int chunksize) {

        byte[][] ret = new byte[(int) Math.ceil(source.length / (double) chunksize)][chunksize];

        int start = 0;

        for (byte[] bytes : ret) {
            if (start + chunksize > source.length) {
                System.arraycopy(source, start, bytes, 0, source.length - start);
            } else {
                System.arraycopy(source, start, bytes, 0, chunksize);
            }
            start += chunksize;
        }

        return ret;
    }

    public static void main(String[] args) {
        try {
            new CreatePageWithIOCAImage().createAFPwithPage(new AfpOutputStream(new FileOutputStream("ioca-test.afp")));
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

}
