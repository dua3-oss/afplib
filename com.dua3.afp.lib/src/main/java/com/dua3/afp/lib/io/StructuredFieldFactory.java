package com.dua3.afp.lib.io;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.jspecify.annotations.Nullable;
import com.dua3.afp.lib.CodepageHelper;
import com.dua3.afp.lib.Data;
import com.dua3.afp.lib.afplib.*;
import com.dua3.afp.lib.base.BaseFactory;
import com.dua3.afp.lib.base.SF;
import com.dua3.afp.lib.base.Triplet;
import com.dua3.afp.lib.base.UNKNSF;

import java.nio.ByteBuffer;
import java.nio.charset.Charset;
import java.util.ArrayDeque;
import java.util.Arrays;
import java.util.Deque;
import java.util.List;

class StructuredFieldFactory extends AbstractStructuredFieldFactory {
    private static final Logger LOG = LogManager.getLogger(StructuredFieldFactory.class);

    private static final int FNO_GROUP_LENGTH = FNCFNORGLen.CONST_FNO_SIZE_VALUE;
    private static final int FNP_GROUP_LENGTH = FNCFNPRGLen.CONST_FNP_SIZE_VALUE;
    private static final int CFI_GROUP_LENGTH = 25;
    private static final int FNI_SHORT_GROUP_LENGTH = FNCFNIRGLen.CONST_FNI_SIZE10_VALUE;
    private static final int FNI_LONG_GROUP_LENGTH = FNCFNIRGLen.CONST_FNI_SIZE28_VALUE;

    Charset charset = CodepageHelper.CHARSET_IBM500;
    Deque<Charset> charsets = new ArrayDeque<>();
    private int fniGroupLength = FNI_LONG_GROUP_LENGTH;
    private int cpiFormat = CPCCPIRGLen.CONST_SINGLE_BYTE_VALUE;

    SF sf(byte[] buffer, int pos, int stop) {
        int id = Data.toUnsigned(buffer, pos + 3, pos + 5);
        SFName name;
        try {
            name = SFName.valueOf(id);
        } catch (IllegalArgumentException ignored) {
            LOG.warn("Invalid SFName ID: {}", id);
            name = null;
        }
        SF sf;
        switch (name) {
            case BAG -> {
                BAG obj = AfplibFactory.INSTANCE.createBAG();
                charsets.push(charset);
                charset = CodepageHelper.CHARSET_IBM500;
                if (stop >= pos + 17) {
                    triplet(obj.getTriplets(), buffer, pos + 17, stop);
                }

                if (stop >= pos + 16) {
                    obj.setAEGName(new String(buffer, pos + 9, 8, CodepageHelper.CHARSET_IBM500));
                }

                sf = obj;
            }
            case BBC -> {
                BBC obj = AfplibFactory.INSTANCE.createBBC();
                charsets.push(charset);
                charset = CodepageHelper.CHARSET_IBM500;
                if (stop >= pos + 17) {
                    triplet(obj.getTriplets(), buffer, pos + 17, stop);
                }

                if (stop >= pos + 16) {
                    obj.setBCdoName(new String(buffer, pos + 9, 8, CodepageHelper.CHARSET_IBM500));
                }

                sf = obj;
            }
            case BCA -> {
                BCA obj = AfplibFactory.INSTANCE.createBCA();
                charsets.push(charset);
                charset = CodepageHelper.CHARSET_IBM500;
                if (stop >= pos + 17) {
                    triplet(obj.getTriplets(), buffer, pos + 17, stop);
                }

                if (pos + 16 <= stop)
                    obj.setCATName(new String(buffer, pos + 9, 8, CodepageHelper.CHARSET_IBM500));

                sf = obj;
            }
            case BCF -> {
                BCF obj = AfplibFactory.INSTANCE.createBCF();
                charsets.push(charset);
                charset = CodepageHelper.CHARSET_IBM500;
                if (stop >= pos + 16) {
                    obj.setRSName(new String(buffer, pos + 9, 8, CodepageHelper.CHARSET_IBM500));
                }

                sf = obj;
            }
            case BCP -> {
                BCP obj = AfplibFactory.INSTANCE.createBCP();
                cpiFormat = CPCCPIRGLen.CONST_SINGLE_BYTE_VALUE;
                charsets.push(charset);
                charset = CodepageHelper.CHARSET_IBM500;
                if (stop >= pos + 17) {
                    triplet(obj.getTriplets(), buffer, pos + 17, stop);
                }

                if (stop >= pos + 16) {
                    obj.setRSName(new String(buffer, pos + 9, 8, CodepageHelper.CHARSET_IBM500));
                }

                sf = obj;
            }
            case BDA -> {
                BDA obj = AfplibFactory.INSTANCE.createBDA();
                if (pos + 9 <= stop) obj.setFlags(Data.toUnsigned(buffer, pos + 9, pos + 9));
                if (pos + 11 <= stop) obj.setXoffset(Data.toUnsigned(buffer, pos + 10, pos + 11));
                if (pos + 13 <= stop) obj.setYoffset(Data.toUnsigned(buffer, pos + 12, pos + 13));
                if (stop >= pos + 14) obj.setData(Arrays.copyOfRange(buffer, pos + 14, stop + 1));

                sf = obj;
            }
            case BDD -> {
                BDD obj = AfplibFactory.INSTANCE.createBDD();
                if (stop >= pos + 32) {
                    triplet(obj.getTriplets(), buffer, pos + 32, stop);
                }

                if (pos + 9 <= stop) obj.setUBASE(Data.toUnsigned(buffer, pos + 9, pos + 9));
                if (pos + 10 <= stop) obj.setReserved(Data.toUnsigned(buffer, pos + 10, pos + 10));
                if (pos + 12 <= stop) obj.setXUPUB(Data.toUnsigned(buffer, pos + 11, pos + 12));
                if (pos + 14 <= stop) obj.setYUPUB(Data.toUnsigned(buffer, pos + 13, pos + 14));
                if (pos + 16 <= stop) obj.setXEXTENT(Data.toUnsigned(buffer, pos + 15, pos + 16));
                if (pos + 18 <= stop) obj.setYEXTENT(Data.toUnsigned(buffer, pos + 17, pos + 18));
                if (pos + 20 <= stop) obj.setReserved2(Data.toUnsigned(buffer, pos + 19, pos + 20));
                if (pos + 21 <= stop) obj.setTYPE(Data.toUnsigned(buffer, pos + 21, pos + 21));
                if (pos + 22 <= stop) obj.setMOD(Data.toUnsigned(buffer, pos + 22, pos + 22));
                if (pos + 23 <= stop) obj.setLID(Data.toUnsigned(buffer, pos + 23, pos + 23));
                if (pos + 25 <= stop) obj.setCOLOR(Data.toUnsigned(buffer, pos + 24, pos + 25));
                if (pos + 26 <= stop)
                    obj.setMODULEWIDTH(Data.toUnsigned(buffer, pos + 26, pos + 26));

                if (pos + 28 <= stop)
                    obj.setELEMENTHEIGHT(Data.toUnsigned(buffer, pos + 27, pos + 28));

                if (pos + 29 <= stop) obj.setMULT(Data.toUnsigned(buffer, pos + 29, pos + 29));
                if (pos + 31 <= stop) obj.setWENE(Data.toUnsigned(buffer, pos + 30, pos + 31));

                sf = obj;
            }
            case BDG -> {
                BDG obj = AfplibFactory.INSTANCE.createBDG();
                charsets.push(charset);
                charset = CodepageHelper.CHARSET_IBM500;
                if (stop >= pos + 17) {
                    triplet(obj.getTriplets(), buffer, pos + 17, stop);
                }

                if (stop >= pos + 16) {
                    obj.setDEGName(new String(buffer, pos + 9, 8, CodepageHelper.CHARSET_IBM500));
                }

                sf = obj;
            }
            case BDI -> {
                BDI obj = AfplibFactory.INSTANCE.createBDI();
                charsets.push(charset);
                charset = CodepageHelper.CHARSET_IBM500;
                if (stop >= pos + 17) {
                    triplet(obj.getTriplets(), buffer, pos + 17, stop);
                }

                if (stop >= pos + 16) {
                    obj.setIndxName(new String(buffer, pos + 9, 8, CodepageHelper.CHARSET_IBM500));
                }

                sf = obj;
            }
            case BDM -> {
                BDM obj = AfplibFactory.INSTANCE.createBDM();
                charsets.push(charset);
                charset = CodepageHelper.CHARSET_IBM500;
                if (stop >= pos + 18) {
                    triplet(obj.getTriplets(), buffer, pos + 18, stop);
                }

                if (pos + 16 <= stop)
                    obj.setDMName(new String(buffer, pos + 9, 8, CodepageHelper.CHARSET_IBM500));

                if (pos + 17 <= stop) obj.setDatFmt(Data.toUnsigned(buffer, pos + 17, pos + 17));

                sf = obj;
            }
            case BDT -> {
                BDT obj = AfplibFactory.INSTANCE.createBDT();
                charsets.push(charset);
                charset = CodepageHelper.CHARSET_IBM500;
                if (stop >= pos + 19) {
                    triplet(obj.getTriplets(), buffer, pos + 19, stop);
                }

                if (pos + 16 <= stop)
                    obj.setDocName(new String(buffer, pos + 9, 8, CodepageHelper.CHARSET_IBM500));

                if (pos + 18 <= stop) obj.setReserved(Data.toUnsigned(buffer, pos + 17, pos + 18));

                sf = obj;
            }
            case BDX -> {
                BDX obj = AfplibFactory.INSTANCE.createBDX();
                charsets.push(charset);
                charset = CodepageHelper.CHARSET_IBM500;
                if (pos + 16 <= stop)
                    obj.setDMXName(new String(buffer, pos + 9, 8, CodepageHelper.CHARSET_IBM500));

                sf = obj;
            }
            case BFG -> {
                BFG obj = AfplibFactory.INSTANCE.createBFG();
                charsets.push(charset);
                charset = CodepageHelper.CHARSET_IBM500;
                if (stop >= pos + 16) {
                    obj.setFEGName(new String(buffer, pos + 9, 8, CodepageHelper.CHARSET_IBM500));
                }

                sf = obj;
            }
            case BFM -> {
                BFM obj = AfplibFactory.INSTANCE.createBFM();
                charsets.push(charset);
                charset = CodepageHelper.CHARSET_IBM500;
                if (stop >= pos + 17) {
                    triplet(obj.getTriplets(), buffer, pos + 17, stop);
                }

                if (stop >= pos + 16) {
                    obj.setFMName(new String(buffer, pos + 9, 8, CodepageHelper.CHARSET_IBM500));
                }

                sf = obj;
            }
            case BFN -> {
                BFN obj = AfplibFactory.INSTANCE.createBFN();
                fniGroupLength = FNI_LONG_GROUP_LENGTH;
                charsets.push(charset);
                charset = CodepageHelper.CHARSET_IBM500;
                if (stop >= pos + 17) {
                    triplet(obj.getTriplets(), buffer, pos + 17, stop);
                }

                if (stop >= pos + 16) {
                    obj.setRSName(new String(buffer, pos + 9, 8, CodepageHelper.CHARSET_IBM500));
                }

                sf = obj;
            }
            case BGR -> {
                BGR obj = AfplibFactory.INSTANCE.createBGR();
                charsets.push(charset);
                charset = CodepageHelper.CHARSET_IBM500;
                if (stop >= pos + 17) {
                    triplet(obj.getTriplets(), buffer, pos + 17, stop);
                }

                if (stop >= pos + 16) {
                    obj.setGdoName(new String(buffer, pos + 9, 8, CodepageHelper.CHARSET_IBM500));
                }

                sf = obj;
            }
            case BII -> {
                BII obj = AfplibFactory.INSTANCE.createBII();
                charsets.push(charset);
                charset = CodepageHelper.CHARSET_IBM500;
                if (stop >= pos + 16) {
                    obj.setImoName(new String(buffer, pos + 9, 8, CodepageHelper.CHARSET_IBM500));
                }

                sf = obj;
            }
            case BIM -> {
                BIM obj = AfplibFactory.INSTANCE.createBIM();
                charsets.push(charset);
                charset = CodepageHelper.CHARSET_IBM500;
                if (stop >= pos + 17) {
                    triplet(obj.getTriplets(), buffer, pos + 17, stop);
                }

                if (stop >= pos + 16) {
                    obj.setIdoName(new String(buffer, pos + 9, 8, CodepageHelper.CHARSET_IBM500));
                }

                sf = obj;
            }
            case BMM -> {
                BMM obj = AfplibFactory.INSTANCE.createBMM();
                charsets.push(charset);
                charset = CodepageHelper.CHARSET_IBM500;
                if (stop >= pos + 17) {
                    triplet(obj.getTriplets(), buffer, pos + 17, stop);
                }

                if (pos + 16 <= stop)
                    obj.setMMName(new String(buffer, pos + 9, 8, CodepageHelper.CHARSET_IBM500));

                sf = obj;
            }
            case BMO -> {
                BMO obj = AfplibFactory.INSTANCE.createBMO();
                charsets.push(charset);
                charset = CodepageHelper.CHARSET_IBM500;
                if (stop >= pos + 17) {
                    triplet(obj.getTriplets(), buffer, pos + 17, stop);
                }

                if (pos + 16 <= stop)
                    obj.setOvlyName(new String(buffer, pos + 9, 8, CodepageHelper.CHARSET_IBM500));

                sf = obj;
            }
            case BNG -> {
                BNG obj = AfplibFactory.INSTANCE.createBNG();
                charsets.push(charset);
                charset = CodepageHelper.CHARSET_IBM500;
                if (stop >= pos + 17) {
                    triplet(obj.getTriplets(), buffer, pos + 17, stop);
                }

                if (pos + 16 <= stop)
                    obj.setPGrpName(new String(buffer, pos + 9, 8, CodepageHelper.CHARSET_IBM500));

                sf = obj;
            }
            case BOC -> {
                BOC obj = AfplibFactory.INSTANCE.createBOC();
                charsets.push(charset);
                charset = CodepageHelper.CHARSET_IBM500;
                if (stop >= pos + 17) {
                    triplet(obj.getTriplets(), buffer, pos + 17, stop);
                }

                if (pos + 16 <= stop)
                    obj.setObjCName(new String(buffer, pos + 9, 8, CodepageHelper.CHARSET_IBM500));

                sf = obj;
            }
            case BOG -> {
                BOG obj = AfplibFactory.INSTANCE.createBOG();
                charsets.push(charset);
                charset = CodepageHelper.CHARSET_IBM500;
                if (stop >= pos + 17) {
                    triplet(obj.getTriplets(), buffer, pos + 17, stop);
                }

                if (stop >= pos + 16) {
                    obj.setOEGName(new String(buffer, pos + 9, 8, CodepageHelper.CHARSET_IBM500));
                }

                sf = obj;
            }
            case BPF -> {
                BPF obj = AfplibFactory.INSTANCE.createBPF();
                charsets.push(charset);
                charset = CodepageHelper.CHARSET_IBM500;
                if (stop >= pos + 17) {
                    triplet(obj.getTriplets(), buffer, pos + 17, stop);
                }

                if (stop >= pos + 16) {
                    obj.setPFName(new String(buffer, pos + 9, 8, CodepageHelper.CHARSET_IBM500));
                }

                sf = obj;
            }
            case BPG -> {
                BPG obj = AfplibFactory.INSTANCE.createBPG();
                charsets.push(charset);
                charset = CodepageHelper.CHARSET_IBM500;
                if (stop >= pos + 17) {
                    triplet(obj.getTriplets(), buffer, pos + 17, stop);
                }

                if (stop >= pos + 16) {
                    obj.setPageName(new String(buffer, pos + 9, 8, CodepageHelper.CHARSET_IBM500));
                }

                sf = obj;
            }
            case BPM -> {
                BPM obj = AfplibFactory.INSTANCE.createBPM();
                charsets.push(charset);
                charset = CodepageHelper.CHARSET_IBM500;
                if (pos + 16 <= stop)
                    obj.setPMName(new String(buffer, pos + 9, 8, CodepageHelper.CHARSET_IBM500));

                sf = obj;
            }
            case BPS -> {
                BPS obj = AfplibFactory.INSTANCE.createBPS();
                charsets.push(charset);
                charset = CodepageHelper.CHARSET_IBM500;
                if (stop >= pos + 17) {
                    triplet(obj.getTriplets(), buffer, pos + 17, stop);
                }

                if (pos + 16 <= stop)
                    obj.setPsegName(new String(buffer, pos + 9, 8, CodepageHelper.CHARSET_IBM500));

                sf = obj;
            }
            case BPT -> {
                BPT obj = AfplibFactory.INSTANCE.createBPT();
                charsets.push(charset);
                charset = CodepageHelper.CHARSET_IBM500;
                if (stop >= pos + 17) {
                    triplet(obj.getTriplets(), buffer, pos + 17, stop);
                }

                if (stop >= pos + 16) {
                    obj.setPTdoName(new String(buffer, pos + 9, 8, CodepageHelper.CHARSET_IBM500));
                }

                sf = obj;
            }
            case BRG -> {
                BRG obj = AfplibFactory.INSTANCE.createBRG();
                charsets.push(charset);
                charset = CodepageHelper.CHARSET_IBM500;
                if (stop >= pos + 17) {
                    triplet(obj.getTriplets(), buffer, pos + 17, stop);
                }

                if (stop >= pos + 16) {
                    obj.setRGrpName(new String(buffer, pos + 9, 8, CodepageHelper.CHARSET_IBM500));
                }

                sf = obj;
            }
            case BRS -> {
                BRS obj = AfplibFactory.INSTANCE.createBRS();
                charsets.push(charset);
                charset = CodepageHelper.CHARSET_IBM500;
                if (stop >= pos + 19) {
                    triplet(obj.getTriplets(), buffer, pos + 19, stop);
                }

                if (pos + 16 <= stop)
                    obj.setRSName(new String(buffer, pos + 9, 8, CodepageHelper.CHARSET_IBM500));

                sf = obj;
            }
            case BSG -> {
                BSG obj = AfplibFactory.INSTANCE.createBSG();
                charsets.push(charset);
                charset = CodepageHelper.CHARSET_IBM500;
                if (stop >= pos + 17) {
                    triplet(obj.getTriplets(), buffer, pos + 17, stop);
                }

                if (stop >= pos + 16) {
                    obj.setREGName(new String(buffer, pos + 9, 8, CodepageHelper.CHARSET_IBM500));
                }

                sf = obj;
            }
            case CAT -> {
                CAT obj = AfplibFactory.INSTANCE.createCAT();
                if (stop >= pos + 9) {
                    obj.setCATData(Arrays.copyOfRange(buffer, pos + 9, stop + 1));
                }

                sf = obj;
            }
            case CDD -> {
                CDD obj = AfplibFactory.INSTANCE.createCDD();
                if (stop >= pos + 21) {
                    triplet(obj.getTriplets(), buffer, pos + 21, stop);
                }

                if (pos + 9 <= stop) obj.setXocBase(Data.toUnsigned(buffer, pos + 9, pos + 9));
                if (pos + 10 <= stop) obj.setYocBase(Data.toUnsigned(buffer, pos + 10, pos + 10));
                if (pos + 12 <= stop) obj.setXocUnits(Data.toUnsigned(buffer, pos + 11, pos + 12));
                if (pos + 14 <= stop) obj.setYocUnits(Data.toUnsigned(buffer, pos + 13, pos + 14));
                if (pos + 17 <= stop) obj.setXocSize(Data.toUnsigned(buffer, pos + 15, pos + 17));
                if (pos + 20 <= stop) obj.setYocSize(Data.toUnsigned(buffer, pos + 18, pos + 20));

                sf = obj;
            }
            case CFC -> {
                CFC obj = AfplibFactory.INSTANCE.createCFC();
                if (stop >= pos + 11) {
                    triplet(obj.getTriplets(), buffer, pos + 11, stop);
                }

                if (pos + 9 <= stop) obj.setCFIRGLen(Data.toUnsigned(buffer, pos + 9, pos + 9));
                if (pos + 10 <= stop) obj.setRetired1(Data.toUnsigned(buffer, pos + 10, pos + 10));

                sf = obj;
            }
            case CFI -> {
                CFI obj = AfplibFactory.INSTANCE.createCFI();
                if (stop >= pos + 9) {
                    CFIRG(obj.getFixedLengthRG(), buffer, pos + 9, stop, CFI_GROUP_LENGTH);
                }

                sf = obj;
            }
            case CPC -> {
                CPC obj = AfplibFactory.INSTANCE.createCPC();
                if (pos + 16 <= stop)
                    obj.setDefCharID(new String(buffer, pos + 9, 8, CodepageHelper.CHARSET_IBM500));

                if (pos + 17 <= stop) obj.setPrtFlags(Data.toUnsigned(buffer, pos + 17, pos + 17));
                if (pos + 18 <= stop) obj.setCPIRGLen(Data.toUnsigned(buffer, pos + 18, pos + 18));
                cpiFormat = supportedCpiFormat(obj.getCPIRGLen());
                if (pos + 19 <= stop) obj.setVSCharSN(Data.toUnsigned(buffer, pos + 19, pos + 19));
                if (pos + 20 <= stop) obj.setVSChar(Data.toUnsigned(buffer, pos + 20, pos + 20));
                if (pos + 21 <= stop) obj.setVSFlags(Data.toUnsigned(buffer, pos + 21, pos + 21));
                if (cpiHasUnicodeMapping() && pos + 25 <= stop) {
                    obj.setDefaultUnicodeScalar(Data.toUnsigned(buffer, pos + 22, pos + 25));
                }

                sf = obj;
            }
            case CPD -> {
                CPD obj = AfplibFactory.INSTANCE.createCPD();
                if (pos + 40 <= stop)
                    obj.setCPDesc(new String(buffer, pos + 9, 32, CodepageHelper.CHARSET_IBM500));

                if (pos + 42 <= stop) obj.setGCGIDLen(Data.toUnsigned(buffer, pos + 41, pos + 42));
                if (pos + 46 <= stop) obj.setNumCdPts(Data.toUnsigned(buffer, pos + 43, pos + 46));
                if (pos + 48 <= stop) obj.setGCSGID(Data.toUnsigned(buffer, pos + 47, pos + 48));
                if (pos + 50 <= stop) obj.setCPGID(Data.toUnsigned(buffer, pos + 49, pos + 50));
                if (stop >= pos + 52) {
                    obj.setEncScheme(Data.toUnsigned(buffer, pos + 51, pos + 52));
                }

                sf = obj;
            }
            case CPI -> {
                CPI obj = AfplibFactory.INSTANCE.createCPI();
                if (stop >= pos + 9) {
                    CPIRG(obj.getRg(), buffer, pos + 9, stop);
                }

                sf = obj;
            }
            case CTC -> {
                CTC obj = AfplibFactory.INSTANCE.createCTC();
                if (pos + 18 <= stop)
                    obj.setConData(Arrays.copyOfRange(buffer, pos + 9, pos + 18 + 1));

                sf = obj;
            }
            case DXD -> {
                sf = AfplibFactory.INSTANCE.createDXD();
            }
            case EAG -> {
                EAG obj = AfplibFactory.INSTANCE.createEAG();
                if (!charsets.isEmpty()) charset = charsets.pop();
                else charset = CodepageHelper.CHARSET_IBM500;
                if (stop >= pos + 16) {
                    obj.setAEGName(new String(buffer, pos + 9, 8, CodepageHelper.CHARSET_IBM500));
                }

                sf = obj;
            }
            case EBC -> {
                EBC obj = AfplibFactory.INSTANCE.createEBC();
                if (!charsets.isEmpty()) charset = charsets.pop();
                else charset = CodepageHelper.CHARSET_IBM500;
                if (stop >= pos + 17) {
                    triplet(obj.getTriplets(), buffer, pos + 17, stop);
                }

                if (stop >= pos + 16) {
                    obj.setBCdoName(new String(buffer, pos + 9, 8, CodepageHelper.CHARSET_IBM500));
                }

                sf = obj;
            }
            case ECA -> {
                ECA obj = AfplibFactory.INSTANCE.createECA();
                if (!charsets.isEmpty()) charset = charsets.pop();
                else charset = CodepageHelper.CHARSET_IBM500;
                if (stop >= pos + 17) {
                    triplet(obj.getTriplets(), buffer, pos + 17, stop);
                }

                if (stop >= pos + 16) {
                    obj.setCATName(new String(buffer, pos + 9, 8, CodepageHelper.CHARSET_IBM500));
                }

                sf = obj;
            }
            case ECF -> {
                ECF obj = AfplibFactory.INSTANCE.createECF();
                if (!charsets.isEmpty()) charset = charsets.pop();
                else charset = CodepageHelper.CHARSET_IBM500;
                if (stop >= pos + 16) {
                    obj.setRSName(new String(buffer, pos + 9, 8, CodepageHelper.CHARSET_IBM500));
                }

                sf = obj;
            }
            case ECP -> {
                ECP obj = AfplibFactory.INSTANCE.createECP();
                if (!charsets.isEmpty()) charset = charsets.pop();
                else charset = CodepageHelper.CHARSET_IBM500;
                if (stop >= pos + 16) {
                    obj.setRSName(new String(buffer, pos + 9, 8, CodepageHelper.CHARSET_IBM500));
                }

                sf = obj;
            }
            case EDG -> {
                EDG obj = AfplibFactory.INSTANCE.createEDG();
                if (!charsets.isEmpty()) charset = charsets.pop();
                else charset = CodepageHelper.CHARSET_IBM500;
                if (stop >= pos + 16) {
                    obj.setDEGName(new String(buffer, pos + 9, 8, CodepageHelper.CHARSET_IBM500));
                }

                sf = obj;
            }
            case EDI -> {
                EDI obj = AfplibFactory.INSTANCE.createEDI();
                if (!charsets.isEmpty()) charset = charsets.pop();
                else charset = CodepageHelper.CHARSET_IBM500;
                if (stop >= pos + 17) {
                    triplet(obj.getTriplets(), buffer, pos + 17, stop);
                }

                if (stop >= pos + 16) {
                    obj.setIndxName(new String(buffer, pos + 9, 8, CodepageHelper.CHARSET_IBM500));
                }

                sf = obj;
            }
            case EDM -> {
                EDM obj = AfplibFactory.INSTANCE.createEDM();
                if (!charsets.isEmpty()) charset = charsets.pop();
                else charset = CodepageHelper.CHARSET_IBM500;
                if (pos + 16 <= stop)
                    obj.setDMName(new String(buffer, pos + 9, 8, CodepageHelper.CHARSET_IBM500));

                sf = obj;
            }
            case EDT -> {
                EDT obj = AfplibFactory.INSTANCE.createEDT();
                if (!charsets.isEmpty()) charset = charsets.pop();
                else charset = CodepageHelper.CHARSET_IBM500;
                if (stop >= pos + 17) {
                    triplet(obj.getTriplets(), buffer, pos + 17, stop);
                }

                if (stop >= pos + 16) {
                    obj.setDocName(new String(buffer, pos + 9, 8, CodepageHelper.CHARSET_IBM500));
                }

                sf = obj;
            }
            case EDX -> {
                EDX obj = AfplibFactory.INSTANCE.createEDX();
                if (!charsets.isEmpty()) charset = charsets.pop();
                else charset = CodepageHelper.CHARSET_IBM500;
                if (pos + 16 <= stop)
                    obj.setDMXName(new String(buffer, pos + 9, 8, CodepageHelper.CHARSET_IBM500));

                sf = obj;
            }
            case EFG -> {
                EFG obj = AfplibFactory.INSTANCE.createEFG();
                if (!charsets.isEmpty()) charset = charsets.pop();
                else charset = CodepageHelper.CHARSET_IBM500;
                if (stop >= pos + 16) {
                    obj.setFEGName(new String(buffer, pos + 9, 8, CodepageHelper.CHARSET_IBM500));
                }

                sf = obj;
            }
            case EFM -> {
                EFM obj = AfplibFactory.INSTANCE.createEFM();
                if (!charsets.isEmpty()) charset = charsets.pop();
                else charset = CodepageHelper.CHARSET_IBM500;
                if (stop >= pos + 16) {
                    obj.setFMName(new String(buffer, pos + 9, 8, CodepageHelper.CHARSET_IBM500));
                }

                sf = obj;
            }
            case EFN -> {
                EFN obj = AfplibFactory.INSTANCE.createEFN();
                if (!charsets.isEmpty()) charset = charsets.pop();
                else charset = CodepageHelper.CHARSET_IBM500;
                fniGroupLength = FNI_LONG_GROUP_LENGTH;
                if (stop >= pos + 16) {
                    obj.setRSName(new String(buffer, pos + 9, 8, CodepageHelper.CHARSET_IBM500));
                }

                sf = obj;
            }
            case EGR -> {
                EGR obj = AfplibFactory.INSTANCE.createEGR();
                if (!charsets.isEmpty()) charset = charsets.pop();
                else charset = CodepageHelper.CHARSET_IBM500;
                if (stop >= pos + 17) {
                    triplet(obj.getTriplets(), buffer, pos + 17, stop);
                }

                if (stop >= pos + 16) {
                    obj.setGdoName(new String(buffer, pos + 9, 8, CodepageHelper.CHARSET_IBM500));
                }

                sf = obj;
            }
            case EII -> {
                EII obj = AfplibFactory.INSTANCE.createEII();
                if (!charsets.isEmpty()) charset = charsets.pop();
                else charset = CodepageHelper.CHARSET_IBM500;
                if (stop >= pos + 16) {
                    obj.setImoName(new String(buffer, pos + 9, 8, CodepageHelper.CHARSET_IBM500));
                }

                sf = obj;
            }
            case EIM -> {
                EIM obj = AfplibFactory.INSTANCE.createEIM();
                if (!charsets.isEmpty()) charset = charsets.pop();
                else charset = CodepageHelper.CHARSET_IBM500;
                if (stop >= pos + 17) {
                    triplet(obj.getTriplets(), buffer, pos + 17, stop);
                }

                if (stop >= pos + 16) {
                    obj.setIdoName(new String(buffer, pos + 9, 8, CodepageHelper.CHARSET_IBM500));
                }

                sf = obj;
            }
            case EMM -> {
                EMM obj = AfplibFactory.INSTANCE.createEMM();
                if (!charsets.isEmpty()) charset = charsets.pop();
                else charset = CodepageHelper.CHARSET_IBM500;
                if (stop >= pos + 16) {
                    obj.setMMName(new String(buffer, pos + 9, 8, CodepageHelper.CHARSET_IBM500));
                }

                sf = obj;
            }
            case EMO -> {
                EMO obj = AfplibFactory.INSTANCE.createEMO();
                if (!charsets.isEmpty()) charset = charsets.pop();
                else charset = CodepageHelper.CHARSET_IBM500;
                if (stop >= pos + 17) {
                    triplet(obj.getTriplets(), buffer, pos + 17, stop);
                }

                if (stop >= pos + 16) {
                    obj.setOvlyName(new String(buffer, pos + 9, 8, CodepageHelper.CHARSET_IBM500));
                }

                sf = obj;
            }
            case ENG -> {
                ENG obj = AfplibFactory.INSTANCE.createENG();
                if (!charsets.isEmpty()) charset = charsets.pop();
                else charset = CodepageHelper.CHARSET_IBM500;
                if (stop >= pos + 17) {
                    triplet(obj.getTriplets(), buffer, pos + 17, stop);
                }

                if (stop >= pos + 16) {
                    obj.setPGrpName(new String(buffer, pos + 9, 8, CodepageHelper.CHARSET_IBM500));
                }

                sf = obj;
            }
            case EOC -> {
                EOC obj = AfplibFactory.INSTANCE.createEOC();
                if (!charsets.isEmpty()) charset = charsets.pop();
                else charset = CodepageHelper.CHARSET_IBM500;
                if (stop >= pos + 17) {
                    triplet(obj.getTriplets(), buffer, pos + 17, stop);
                }

                if (stop >= pos + 16) {
                    obj.setObjCName(new String(buffer, pos + 9, 8, CodepageHelper.CHARSET_IBM500));
                }

                sf = obj;
            }
            case EOG -> {
                EOG obj = AfplibFactory.INSTANCE.createEOG();
                if (!charsets.isEmpty()) charset = charsets.pop();
                else charset = CodepageHelper.CHARSET_IBM500;
                if (stop >= pos + 16) {
                    obj.setOEGName(new String(buffer, pos + 9, 8, CodepageHelper.CHARSET_IBM500));
                }

                sf = obj;
            }
            case EPF -> {
                EPF obj = AfplibFactory.INSTANCE.createEPF();
                if (!charsets.isEmpty()) charset = charsets.pop();
                else charset = CodepageHelper.CHARSET_IBM500;
                if (stop >= pos + 17) {
                    triplet(obj.getTriplets(), buffer, pos + 17, stop);
                }

                if (stop >= pos + 16) {
                    obj.setPFName(new String(buffer, pos + 9, 8, CodepageHelper.CHARSET_IBM500));
                }

                sf = obj;
            }
            case EPG -> {
                EPG obj = AfplibFactory.INSTANCE.createEPG();
                if (!charsets.isEmpty()) charset = charsets.pop();
                else charset = CodepageHelper.CHARSET_IBM500;
                if (stop >= pos + 17) {
                    triplet(obj.getTriplets(), buffer, pos + 17, stop);
                }

                if (stop >= pos + 16) {
                    obj.setPageName(new String(buffer, pos + 9, 8, CodepageHelper.CHARSET_IBM500));
                }

                sf = obj;
            }
            case EPM -> {
                EPM obj = AfplibFactory.INSTANCE.createEPM();
                if (!charsets.isEmpty()) charset = charsets.pop();
                else charset = CodepageHelper.CHARSET_IBM500;
                if (pos + 16 <= stop)
                    obj.setPMName(new String(buffer, pos + 9, 8, CodepageHelper.CHARSET_IBM500));

                sf = obj;
            }
            case EPS -> {
                EPS obj = AfplibFactory.INSTANCE.createEPS();
                if (!charsets.isEmpty()) charset = charsets.pop();
                else charset = CodepageHelper.CHARSET_IBM500;
                if (stop >= pos + 16) {
                    obj.setPsegName(new String(buffer, pos + 9, 8, CodepageHelper.CHARSET_IBM500));
                }

                sf = obj;
            }
            case EPT -> {
                EPT obj = AfplibFactory.INSTANCE.createEPT();
                if (!charsets.isEmpty()) charset = charsets.pop();
                else charset = CodepageHelper.CHARSET_IBM500;
                if (stop >= pos + 17) {
                    triplet(obj.getTriplets(), buffer, pos + 17, stop);
                }

                if (stop >= pos + 16) {
                    obj.setPTdoName(new String(buffer, pos + 9, 8, CodepageHelper.CHARSET_IBM500));
                }

                sf = obj;
            }
            case ERG -> {
                ERG obj = AfplibFactory.INSTANCE.createERG();
                if (!charsets.isEmpty()) charset = charsets.pop();
                else charset = CodepageHelper.CHARSET_IBM500;
                if (stop >= pos + 17) {
                    triplet(obj.getTriplets(), buffer, pos + 17, stop);
                }

                if (stop >= pos + 16) {
                    obj.setRGrpName(new String(buffer, pos + 9, 8, CodepageHelper.CHARSET_IBM500));
                }

                sf = obj;
            }
            case ERS -> {
                ERS obj = AfplibFactory.INSTANCE.createERS();
                if (!charsets.isEmpty()) charset = charsets.pop();
                else charset = CodepageHelper.CHARSET_IBM500;
                if (stop >= pos + 16) {
                    obj.setRSName(new String(buffer, pos + 9, 8, CodepageHelper.CHARSET_IBM500));
                }

                sf = obj;
            }
            case ESG -> {
                ESG obj = AfplibFactory.INSTANCE.createESG();
                if (!charsets.isEmpty()) charset = charsets.pop();
                else charset = CodepageHelper.CHARSET_IBM500;
                if (stop >= pos + 16) {
                    obj.setREGName(new String(buffer, pos + 9, 8, CodepageHelper.CHARSET_IBM500));
                }

                sf = obj;
            }
            case FNC -> {
                FNC obj = AfplibFactory.INSTANCE.createFNC();
                if (stop >= pos + 51) {
                    triplet(obj.getTriplets(), buffer, pos + 51, stop);
                }

                if (pos + 9 <= stop) obj.setRetired(Data.toUnsigned(buffer, pos + 9, pos + 9));
                if (pos + 10 <= stop) obj.setPatTech(Data.toUnsigned(buffer, pos + 10, pos + 10));
                if (pos + 11 <= stop)
                    obj.setReserved1(Arrays.copyOfRange(buffer, pos + 11, pos + 11 + 1));

                if (pos + 12 <= stop) obj.setFntFlags(Data.toUnsigned(buffer, pos + 12, pos + 12));
                if (pos + 13 <= stop) obj.setXUnitBase(Data.toUnsigned(buffer, pos + 13, pos + 13));
                if (pos + 14 <= stop) obj.setYUnitBase(Data.toUnsigned(buffer, pos + 14, pos + 14));
                if (pos + 16 <= stop) obj.setXftUnits(Data.toUnsigned(buffer, pos + 15, pos + 16));
                if (pos + 18 <= stop) obj.setYftUnits(Data.toUnsigned(buffer, pos + 17, pos + 18));
                if (pos + 20 <= stop) obj.setMaxBoxWd(Data.toUnsigned(buffer, pos + 19, pos + 20));
                if (pos + 22 <= stop) obj.setMaxBoxHt(Data.toUnsigned(buffer, pos + 21, pos + 22));
                if (pos + 23 <= stop) obj.setFNORGLen(Data.toUnsigned(buffer, pos + 23, pos + 23));
                if (pos + 24 <= stop) obj.setFNIRGLen(Data.toUnsigned(buffer, pos + 24, pos + 24));
                fniGroupLength = obj.getFNIRGLen() == null ? FNI_LONG_GROUP_LENGTH : obj.getFNIRGLen();
                if (pos + 25 <= stop) obj.setPatAlign(Data.toUnsigned(buffer, pos + 25, pos + 25));
                if (pos + 28 <= stop) obj.setRPatDCnt(Data.toUnsigned(buffer, pos + 26, pos + 28));
                if (pos + 29 <= stop) obj.setFNPRGLen(Data.toUnsigned(buffer, pos + 29, pos + 29));
                if (pos + 30 <= stop) obj.setFNMRGLen(Data.toUnsigned(buffer, pos + 30, pos + 30));
                if (stop >= pos + 31) {
                    obj.setResXUBase(Data.toUnsigned(buffer, pos + 31, pos + 31));
                }

                if (stop >= pos + 32) {
                    obj.setResYUBase(Data.toUnsigned(buffer, pos + 32, pos + 32));
                }

                if (stop >= pos + 34) {
                    obj.setXfrUnits(Data.toUnsigned(buffer, pos + 33, pos + 34));
                }

                if (stop >= pos + 36) {
                    obj.setYfrUnits(Data.toUnsigned(buffer, pos + 35, pos + 36));
                }

                if (stop >= pos + 40) {
                    obj.setOPatDCnt(Data.toUnsigned(buffer, pos + 37, pos + 40));
                }

                if (stop >= pos + 43) {
                    obj.setReserved2(Arrays.copyOfRange(buffer, pos + 41, pos + 43 + 1));
                }

                if (stop >= pos + 44) {
                    obj.setFNNRGLen(Data.toUnsigned(buffer, pos + 44, pos + 44));
                }

                if (stop >= pos + 48) {
                    obj.setFNNDCnt(Data.toUnsigned(buffer, pos + 45, pos + 48));
                }

                if (stop >= pos + 50) {
                    obj.setFNNMapCnt(Data.toUnsigned(buffer, pos + 49, pos + 50));
                }

                sf = obj;
            }
            case FND -> {
                FND obj = AfplibFactory.INSTANCE.createFND();
                if (stop >= pos + 89) {
                    triplet(obj.getTriplets(), buffer, pos + 89, stop);
                }

                if (pos + 40 <= stop)
                    obj.setTypeFcDesc(
                            new String(buffer, pos + 9, 32, CodepageHelper.CHARSET_IBM500));

                if (pos + 41 <= stop) obj.setFtWtClass(Data.toUnsigned(buffer, pos + 41, pos + 41));
                if (pos + 42 <= stop) obj.setFtWdClass(Data.toUnsigned(buffer, pos + 42, pos + 42));
                if (pos + 44 <= stop) obj.setMaxPtSize(Data.toUnsigned(buffer, pos + 43, pos + 44));
                if (pos + 46 <= stop) obj.setNomPtSize(Data.toUnsigned(buffer, pos + 45, pos + 46));
                if (pos + 48 <= stop) obj.setMinPtSize(Data.toUnsigned(buffer, pos + 47, pos + 48));
                if (pos + 50 <= stop) obj.setMaxHSize(Data.toUnsigned(buffer, pos + 49, pos + 50));
                if (pos + 52 <= stop) obj.setNomHSize(Data.toUnsigned(buffer, pos + 51, pos + 52));
                if (pos + 54 <= stop) obj.setMinHSize(Data.toUnsigned(buffer, pos + 53, pos + 54));
                if (pos + 55 <= stop) obj.setDsnGenCls(Data.toUnsigned(buffer, pos + 55, pos + 55));
                if (pos + 56 <= stop) obj.setDsnSubCls(Data.toUnsigned(buffer, pos + 56, pos + 56));
                if (pos + 57 <= stop) obj.setDsnSpcGrp(Data.toUnsigned(buffer, pos + 57, pos + 57));
                if (pos + 72 <= stop)
                    obj.setReserved1(Arrays.copyOfRange(buffer, pos + 58, pos + 72 + 1));

                if (pos + 74 <= stop) obj.setFtDsFlags(Data.toUnsigned(buffer, pos + 73, pos + 74));
                if (pos + 84 <= stop)
                    obj.setReserved2(Arrays.copyOfRange(buffer, pos + 75, pos + 84 + 1));

                if (pos + 86 <= stop) obj.setGCSID(Data.toUnsigned(buffer, pos + 85, pos + 86));
                if (pos + 88 <= stop) obj.setFGID(Data.toUnsigned(buffer, pos + 87, pos + 88));

                sf = obj;
            }
            case FNG -> {
                FNG obj = AfplibFactory.INSTANCE.createFNG();
                if (stop >= pos + 9) {
                    obj.setPatData(Arrays.copyOfRange(buffer, pos + 9, stop + 1));
                }

                sf = obj;
            }
            case FNI -> {
                FNI obj = AfplibFactory.INSTANCE.createFNI();
                if (stop >= pos + 9) {
                    FNIRG(obj.getRg(), buffer, pos + 9, stop, fniGroupLength);
                }

                sf = obj;
            }
            case FNN -> {
                FNN obj = AfplibFactory.INSTANCE.createFNN();
                if (stop >= pos + 9) {
                    obj.setFNNData(Arrays.copyOfRange(buffer, pos + 9, stop + 1));
                }

                sf = obj;
            }
            case FNM -> {
                FNM obj = AfplibFactory.INSTANCE.createFNM();
                if (stop >= pos + 9) {
                    FNMRG(obj.getRg(), buffer, pos + 9, stop, 8);
                }

                sf = obj;
            }
            case FNO -> {
                FNO obj = AfplibFactory.INSTANCE.createFNO();
                if (stop >= pos + 9) {
                    FNORG(obj.getRg(), buffer, pos + 9, stop, FNO_GROUP_LENGTH);
                }

                sf = obj;
            }
            case FNP -> {
                FNP obj = AfplibFactory.INSTANCE.createFNP();
                if (stop >= pos + 9) {
                    FNPRG(obj.getRg(), buffer, pos + 9, stop, FNP_GROUP_LENGTH);
                }

                sf = obj;
            }
            case GAD -> {
                GAD obj = AfplibFactory.INSTANCE.createGAD();
                if (stop >= pos + 9) {
                    obj.setGOCAdat(Arrays.copyOfRange(buffer, pos + 9, stop + 1));
                }

                sf = obj;
            }
            case GDD -> {
                GDD obj = AfplibFactory.INSTANCE.createGDD();
                if (stop >= pos + 9) {
                    obj.setGOCAdes(Arrays.copyOfRange(buffer, pos + 9, stop + 1));
                }

                sf = obj;
            }
            case ICP -> {
                ICP obj = AfplibFactory.INSTANCE.createICP();
                if (pos + 10 <= stop) obj.setXCOset(Data.toUnsigned(buffer, pos + 9, pos + 10));
                if (pos + 12 <= stop) obj.setYCOset(Data.toUnsigned(buffer, pos + 11, pos + 12));
                if (pos + 14 <= stop) obj.setXCSize(Data.toUnsigned(buffer, pos + 13, pos + 14));
                if (pos + 16 <= stop) obj.setYCSize(Data.toUnsigned(buffer, pos + 15, pos + 16));
                if (pos + 18 <= stop) obj.setXFilSize(Data.toUnsigned(buffer, pos + 17, pos + 18));
                if (pos + 20 <= stop) obj.setYFilSize(Data.toUnsigned(buffer, pos + 19, pos + 20));

                sf = obj;
            }
            case IDD -> {
                IDD obj = AfplibFactory.INSTANCE.createIDD();
                if (stop >= pos + 18) {
                    sdf(obj.getSDFS(), buffer, pos + 18, stop);
                }

                if (pos + 9 <= stop) obj.setUNITBASE(Data.toUnsigned(buffer, pos + 9, pos + 9));
                if (pos + 11 <= stop) obj.setXRESOL(Data.toUnsigned(buffer, pos + 10, pos + 11));
                if (pos + 13 <= stop) obj.setYRESOL(Data.toUnsigned(buffer, pos + 12, pos + 13));
                if (pos + 15 <= stop) obj.setXSIZE(Data.toUnsigned(buffer, pos + 14, pos + 15));
                if (pos + 17 <= stop) obj.setYSIZE(Data.toUnsigned(buffer, pos + 16, pos + 17));

                sf = obj;
            }
            case IEL -> {
                IEL obj = AfplibFactory.INSTANCE.createIEL();
                if (stop >= pos + 9) {
                    triplet(obj.getTriplets(), buffer, pos + 9, stop);
                }

                sf = obj;
            }
            case IID -> {
                IID obj = AfplibFactory.INSTANCE.createIID();
                if (pos + 20 <= stop)
                    obj.setConData1(Arrays.copyOfRange(buffer, pos + 9, pos + 20 + 1));

                if (pos + 21 <= stop) obj.setXBase(Data.toUnsigned(buffer, pos + 21, pos + 21));
                if (pos + 22 <= stop) obj.setYBase(Data.toUnsigned(buffer, pos + 22, pos + 22));
                if (pos + 24 <= stop) obj.setXUnits(Data.toUnsigned(buffer, pos + 23, pos + 24));
                if (pos + 26 <= stop) obj.setYUnits(Data.toUnsigned(buffer, pos + 25, pos + 26));
                if (pos + 28 <= stop) obj.setXSize(Data.toUnsigned(buffer, pos + 27, pos + 28));
                if (pos + 30 <= stop) obj.setYSize(Data.toUnsigned(buffer, pos + 29, pos + 30));
                if (pos + 36 <= stop)
                    obj.setConData2(Arrays.copyOfRange(buffer, pos + 31, pos + 36 + 1));

                if (pos + 38 <= stop) obj.setXCSizeD(Data.toUnsigned(buffer, pos + 37, pos + 38));
                if (pos + 40 <= stop) obj.setYCSizeD(Data.toUnsigned(buffer, pos + 39, pos + 40));
                if (pos + 42 <= stop)
                    obj.setConData3(Arrays.copyOfRange(buffer, pos + 41, pos + 42 + 1));

                if (pos + 44 <= stop) obj.setColor(Data.toUnsigned(buffer, pos + 43, pos + 44));

                sf = obj;
            }
            case IMM -> {
                IMM obj = AfplibFactory.INSTANCE.createIMM();
                if (stop >= pos + 17) {
                    triplet(obj.getTriplets(), buffer, pos + 17, stop);
                }

                if (pos + 16 <= stop)
                    obj.setMMPName(new String(buffer, pos + 9, 8, CodepageHelper.CHARSET_IBM500));

                sf = obj;
            }
            case IOB -> {
                IOB obj = AfplibFactory.INSTANCE.createIOB();
                if (stop >= pos + 36) {
                    triplet(obj.getTriplets(), buffer, pos + 36, stop);
                }

                if (pos + 16 <= stop)
                    obj.setObjName(new String(buffer, pos + 9, 8, CodepageHelper.CHARSET_IBM500));

                if (pos + 18 <= stop) obj.setObjType(Data.toUnsigned(buffer, pos + 18, pos + 18));
                if (pos + 21 <= stop) obj.setXoaOset(Data.toSigned(buffer, pos + 19, pos + 21));
                if (pos + 24 <= stop) obj.setYoaOset(Data.toSigned(buffer, pos + 22, pos + 24));
                if (pos + 26 <= stop) obj.setXoaOrent(Data.toUnsigned(buffer, pos + 25, pos + 26));
                if (pos + 28 <= stop) obj.setYoaOrent(Data.toUnsigned(buffer, pos + 27, pos + 28));
                if (pos + 31 <= stop) obj.setXocaOset(Data.toSigned(buffer, pos + 29, pos + 31));
                if (pos + 34 <= stop) obj.setYocaOset(Data.toSigned(buffer, pos + 32, pos + 34));
                if (pos + 35 <= stop) obj.setRefCSys(Data.toUnsigned(buffer, pos + 35, pos + 35));

                sf = obj;
            }
            case IOC -> {
                IOC obj = AfplibFactory.INSTANCE.createIOC();
                if (pos + 11 <= stop) obj.setXoaOset(Data.toUnsigned(buffer, pos + 9, pos + 11));
                if (pos + 14 <= stop) obj.setYoaOset(Data.toUnsigned(buffer, pos + 12, pos + 14));
                if (pos + 16 <= stop) obj.setXoaOrent(Data.toUnsigned(buffer, pos + 15, pos + 16));
                if (pos + 18 <= stop) obj.setYoaOrent(Data.toUnsigned(buffer, pos + 17, pos + 18));
                if (pos + 26 <= stop)
                    obj.setConData1(Arrays.copyOfRange(buffer, pos + 19, pos + 26 + 1));

                if (pos + 28 <= stop) obj.setXMap(Data.toUnsigned(buffer, pos + 27, pos + 28));
                if (pos + 30 <= stop) obj.setYMap(Data.toUnsigned(buffer, pos + 29, pos + 30));
                if (pos + 32 <= stop)
                    obj.setConData2(Arrays.copyOfRange(buffer, pos + 31, pos + 32 + 1));

                sf = obj;
            }
            case IPD -> {
                IPD obj = AfplibFactory.INSTANCE.createIPD();
                if (stop >= pos + 9) {
                    obj.setIOCAdat(Arrays.copyOfRange(buffer, pos + 9, stop + 1));
                }

                sf = obj;
            }
            case IPG -> {
                IPG obj = AfplibFactory.INSTANCE.createIPG();
                if (stop >= pos + 26) {
                    triplet(obj.getTriplets(), buffer, pos + 26, stop);
                }

                if (pos + 16 <= stop)
                    obj.setPgName(new String(buffer, pos + 9, 8, CodepageHelper.CHARSET_IBM500));

                if (pos + 25 <= stop) obj.setIPgFlgs(Data.toUnsigned(buffer, pos + 25, pos + 25));

                sf = obj;
            }
            case IPO -> {
                IPO obj = AfplibFactory.INSTANCE.createIPO();
                if (stop >= pos + 25) {
                    triplet(obj.getTriplets(), buffer, pos + 25, stop);
                }

                if (pos + 16 <= stop)
                    obj.setOvlyName(new String(buffer, pos + 9, 8, CodepageHelper.CHARSET_IBM500));

                if (pos + 19 <= stop) obj.setXolOset(Data.toSigned(buffer, pos + 17, pos + 19));
                if (pos + 22 <= stop) obj.setYolOset(Data.toSigned(buffer, pos + 20, pos + 22));
                if (stop >= pos + 24) {
                    obj.setOvlyOrent(Data.toUnsigned(buffer, pos + 23, pos + 24));
                }

                sf = obj;
            }
            case IPS -> {
                IPS obj = AfplibFactory.INSTANCE.createIPS();
                if (stop >= pos + 23) {
                    triplet(obj.getTriplets(), buffer, pos + 23, stop);
                }

                if (pos + 16 <= stop)
                    obj.setPsegName(new String(buffer, pos + 9, 8, CodepageHelper.CHARSET_IBM500));

                if (pos + 19 <= stop) obj.setXpsOset(Data.toSigned(buffer, pos + 17, pos + 19));
                if (pos + 22 <= stop) obj.setYpsOset(Data.toSigned(buffer, pos + 20, pos + 22));

                sf = obj;
            }
            case IRD -> {
                IRD obj = AfplibFactory.INSTANCE.createIRD();
                if (stop >= pos + 9) obj.setIMdata(Arrays.copyOfRange(buffer, pos + 9, stop + 1));

                sf = obj;
            }
            case LLE -> {
                LLE obj = AfplibFactory.INSTANCE.createLLE();
                if (stop >= pos + 11) {
                    LLERG(obj.getRG(), buffer, pos + 11, stop, 0, 2);
                }

                if (pos + 9 <= stop) obj.setLnkType(Data.toUnsigned(buffer, pos + 9, pos + 9));

                sf = obj;
            }
            case LNC -> {
                LNC obj = AfplibFactory.INSTANCE.createLNC();
                if (pos + 10 <= stop) obj.setNumDSC(Data.toUnsigned(buffer, pos + 9, pos + 10));

                sf = obj;
            }
            case LND -> {
                LND obj = AfplibFactory.INSTANCE.createLND();
                if (stop >= pos + 49) {
                    triplet(obj.getTriplets(), buffer, pos + 49, stop);
                }

                if (pos + 10 <= stop) obj.setLNDFlgs(Data.toUnsigned(buffer, pos + 9, pos + 10));
                if (pos + 12 <= stop) obj.setIPos(Data.toUnsigned(buffer, pos + 11, pos + 12));
                if (pos + 14 <= stop) obj.setBPos(Data.toUnsigned(buffer, pos + 13, pos + 14));
                if (pos + 18 <= stop) obj.setTxtOrent(Data.toUnsigned(buffer, pos + 15, pos + 18));
                if (pos + 19 <= stop) obj.setFntLID(Data.toUnsigned(buffer, pos + 19, pos + 19));
                if (pos + 20 <= stop) obj.setChnlCde(Data.toUnsigned(buffer, pos + 20, pos + 20));
                if (pos + 22 <= stop) obj.setNLNDskp(Data.toUnsigned(buffer, pos + 21, pos + 22));
                if (pos + 24 <= stop) obj.setNLNDsp(Data.toUnsigned(buffer, pos + 23, pos + 24));
                if (pos + 26 <= stop) obj.setNLNDreu(Data.toUnsigned(buffer, pos + 25, pos + 26));
                if (pos + 34 <= stop)
                    obj.setSupName(new String(buffer, pos + 27, 8, CodepageHelper.CHARSET_IBM500));

                if (pos + 35 <= stop) obj.setSOLid(Data.toUnsigned(buffer, pos + 35, pos + 35));
                if (pos + 39 <= stop) obj.setDataStrt(Data.toUnsigned(buffer, pos + 36, pos + 39));
                if (pos + 41 <= stop) obj.setDataLgth(Data.toUnsigned(buffer, pos + 40, pos + 41));
                if (pos + 43 <= stop) obj.setTxtColor(Data.toUnsigned(buffer, pos + 42, pos + 43));
                if (pos + 45 <= stop) obj.setNLNDccp(Data.toUnsigned(buffer, pos + 44, pos + 45));
                if (pos + 46 <= stop) obj.setSubpgID(Data.toUnsigned(buffer, pos + 46, pos + 46));
                if (pos + 48 <= stop) obj.setCCPID(Data.toUnsigned(buffer, pos + 47, pos + 48));

                sf = obj;
            }
            case MBC -> {
                MBC obj = AfplibFactory.INSTANCE.createMBC();
                if (stop >= pos + 9) {
                    MBCRG(obj.getRG(), buffer, pos + 9, stop, 0, 2);
                }

                sf = obj;
            }
            case MCA -> {
                MCA obj = AfplibFactory.INSTANCE.createMCA();
                if (stop >= pos + 9) {
                    MCARG(obj.getRG(), buffer, pos + 9, stop, 0, 2);
                }

                sf = obj;
            }
            case MCC -> {
                MCC obj = AfplibFactory.INSTANCE.createMCC();
                if (stop >= pos + 9) {
                    MCCRG(obj.getRg(), buffer, pos + 9, stop, 6);
                }

                sf = obj;
            }
            case MCD -> {
                MCD obj = AfplibFactory.INSTANCE.createMCD();
                if (stop >= pos + 9) {
                    MCDRG(obj.getRG(), buffer, pos + 9, stop, 0, 2);
                }

                sf = obj;
            }
            case MCF -> {
                MCF obj = AfplibFactory.INSTANCE.createMCF();
                if (stop >= pos + 9) {
                    MCFRG(obj.getRG(), buffer, pos + 9, stop, 0, 2);
                }

                sf = obj;
            }
            case MCF1 -> {
                MCF1 obj = AfplibFactory.INSTANCE.createMCF1();
                if (stop >= pos + 13) {
                    int length = Data.toUnsigned(buffer, pos + 13 - 4, pos + 13 - 4 - 1 + 1);
                    MCF1RG(obj.getRG(), buffer, pos + 13, stop, length);
                }

                if (pos + 9 <= stop) obj.setRGLength(Data.toUnsigned(buffer, pos + 9, pos + 9));

                sf = obj;
            }
            case MDD -> {
                MDD obj = AfplibFactory.INSTANCE.createMDD();
                if (stop >= pos + 22) {
                    triplet(obj.getTriplets(), buffer, pos + 22, stop);
                }

                if (pos + 9 <= stop) obj.setXmBase(Data.toUnsigned(buffer, pos + 9, pos + 9));
                if (pos + 10 <= stop) obj.setYmBase(Data.toUnsigned(buffer, pos + 10, pos + 10));
                if (pos + 12 <= stop) obj.setXmUnits(Data.toUnsigned(buffer, pos + 11, pos + 12));
                if (pos + 14 <= stop) obj.setYmUnits(Data.toUnsigned(buffer, pos + 13, pos + 14));
                if (pos + 17 <= stop) obj.setXmSize(Data.toUnsigned(buffer, pos + 15, pos + 17));
                if (pos + 20 <= stop) obj.setYmSize(Data.toUnsigned(buffer, pos + 18, pos + 20));
                if (pos + 21 <= stop) obj.setMDDFlgs(Data.toUnsigned(buffer, pos + 21, pos + 21));

                sf = obj;
            }
            case MDR -> {
                MDR obj = AfplibFactory.INSTANCE.createMDR();
                if (stop >= pos + 9) {
                    MDRRG(obj.getRG(), buffer, pos + 9, stop, 0, 2);
                }

                sf = obj;
            }
            case MFC -> {
                MFC obj = AfplibFactory.INSTANCE.createMFC();
                if (stop >= pos + 13) {
                    triplet(obj.getTriplets(), buffer, pos + 13, stop);
                }

                if (pos + 9 <= stop) obj.setMFCFlgs(Data.toUnsigned(buffer, pos + 9, pos + 9));
                if (pos + 11 <= stop) obj.setMedColl(Data.toUnsigned(buffer, pos + 11, pos + 11));
                if (pos + 12 <= stop) obj.setMFCScpe(Data.toUnsigned(buffer, pos + 12, pos + 12));

                sf = obj;
            }
            case MGO -> {
                MGO obj = AfplibFactory.INSTANCE.createMGO();
                if (stop >= pos + 9) {
                    MGORG(obj.getRG(), buffer, pos + 9, stop, 0, 2);
                }

                sf = obj;
            }
            case MIO -> {
                MIO obj = AfplibFactory.INSTANCE.createMIO();
                if (stop >= pos + 9) {
                    MIORG(obj.getRG(), buffer, pos + 9, stop, 0, 2);
                }

                sf = obj;
            }
            case MMC -> {
                MMC obj = AfplibFactory.INSTANCE.createMMC();
                if (stop >= pos + 11) {
                    MMCRG(obj.getRg(), buffer, pos + 11, stop, 2);
                }

                if (pos + 9 <= stop) obj.setMMCid(Data.toUnsigned(buffer, pos + 9, pos + 9));
                if (pos + 10 <= stop)
                    obj.setPARAMETER1(Data.toUnsigned(buffer, pos + 10, pos + 10));

                sf = obj;
            }
            case MMD -> {
                MMD obj = AfplibFactory.INSTANCE.createMMD();
                if (stop >= pos + 9) {
                    MMDRG(obj.getRG(), buffer, pos + 9, stop, 0, 2);
                }

                sf = obj;
            }
            case MMO -> {
                MMO obj = AfplibFactory.INSTANCE.createMMO();
                if (stop >= pos + 13) {
                    MMORG(obj.getRg(), buffer, pos + 13, stop, 12);
                }

                if (pos + 9 <= stop) obj.setRGLength(Data.toUnsigned(buffer, pos + 9, pos + 9));

                sf = obj;
            }
            case MMT -> {
                MMT obj = AfplibFactory.INSTANCE.createMMT();
                if (stop >= pos + 9) {
                    MMTRG(obj.getRG(), buffer, pos + 9, stop, 0, 2);
                }

                sf = obj;
            }
            case MPG -> {
                MPG obj = AfplibFactory.INSTANCE.createMPG();
                if (stop >= pos + 9) {
                    MPGRG(obj.getRG(), buffer, pos + 9, stop, 0, 2);
                }

                sf = obj;
            }
            case MPO -> {
                MPO obj = AfplibFactory.INSTANCE.createMPO();
                if (stop >= pos + 9) {
                    MPORG(obj.getRG(), buffer, pos + 9, stop, 0, 2);
                }

                sf = obj;
            }
            case MPS -> {
                MPS obj = AfplibFactory.INSTANCE.createMPS();
                if (stop >= pos + 13) {
                    int length = Data.toUnsigned(buffer, pos + 13 - 4, pos + 13 - 4 - 1 + 1);
                    MPSRG(obj.getFixedLengthRG(), buffer, pos + 13, stop, length);
                }

                if (pos + 9 <= stop) obj.setRGLength(Data.toUnsigned(buffer, pos + 9, pos + 9));
                if (pos + 12 <= stop)
                    obj.setReserved(Arrays.copyOfRange(buffer, pos + 10, pos + 12 + 1));

                sf = obj;
            }
            case MSU -> {
                MSU obj = AfplibFactory.INSTANCE.createMSU();
                if (stop >= pos + 9) {
                    MSURG(obj.getRg(), buffer, pos + 9, stop, 10);
                }

                sf = obj;
            }
            case NOP -> {
                NOP obj = AfplibFactory.INSTANCE.createNOP();
                if (stop >= pos + 9) {
                    obj.setUndfData(Arrays.copyOfRange(buffer, pos + 9, stop + 1));
                }

                sf = obj;
            }
            case OBD -> {
                OBD obj = AfplibFactory.INSTANCE.createOBD();
                if (stop >= pos + 9) {
                    triplet(obj.getTriplets(), buffer, pos + 9, stop);
                }

                sf = obj;
            }
            case OBP -> {
                OBP obj = AfplibFactory.INSTANCE.createOBP();
                if (pos + 9 <= stop) obj.setOAPosID(Data.toUnsigned(buffer, pos + 9, pos + 9));
                if (pos + 10 <= stop) obj.setRGLength(Data.toUnsigned(buffer, pos + 10, pos + 10));
                if (pos + 13 <= stop) obj.setXoaOset(Data.toSigned(buffer, pos + 11, pos + 13));
                if (pos + 16 <= stop) obj.setYoaOset(Data.toSigned(buffer, pos + 14, pos + 16));
                if (pos + 18 <= stop) obj.setXoaOrent(Data.toUnsigned(buffer, pos + 17, pos + 18));
                if (pos + 20 <= stop) obj.setYoaOrent(Data.toUnsigned(buffer, pos + 19, pos + 20));
                if (pos + 24 <= stop) obj.setXocaOset(Data.toSigned(buffer, pos + 22, pos + 24));
                if (pos + 27 <= stop) obj.setYocaOset(Data.toSigned(buffer, pos + 25, pos + 27));
                if (pos + 29 <= stop) obj.setXocaOrent(Data.toUnsigned(buffer, pos + 28, pos + 29));
                if (pos + 31 <= stop) obj.setYocaOrent(Data.toUnsigned(buffer, pos + 30, pos + 31));
                if (pos + 32 <= stop) obj.setRefCSys(Data.toUnsigned(buffer, pos + 32, pos + 32));

                sf = obj;
            }
            case OCD -> {
                OCD obj = AfplibFactory.INSTANCE.createOCD();
                if (stop >= pos + 9) {
                    obj.setObjCdat(Arrays.copyOfRange(buffer, pos + 9, stop + 1));
                }

                sf = obj;
            }
            case PEC -> {
                PEC obj = AfplibFactory.INSTANCE.createPEC();
                if (stop >= pos + 11) {
                    triplet(obj.getTriplets(), buffer, pos + 11, stop);
                }

                sf = obj;
            }
            case PFC -> {
                PFC obj = AfplibFactory.INSTANCE.createPFC();
                if (stop >= pos + 13) {
                    triplet(obj.getTriplets(), buffer, pos + 13, stop);
                }

                if (pos + 10 <= stop) obj.setPFCFlgs(Data.toUnsigned(buffer, pos + 10, pos + 10));

                sf = obj;
            }
            case PGD -> {
                PGD obj = AfplibFactory.INSTANCE.createPGD();
                if (stop >= pos + 24) {
                    triplet(obj.getTriplets(), buffer, pos + 24, stop);
                }

                if (pos + 9 <= stop) obj.setXpgBase(Data.toUnsigned(buffer, pos + 9, pos + 9));
                if (pos + 10 <= stop) obj.setYpgBase(Data.toUnsigned(buffer, pos + 10, pos + 10));
                if (pos + 12 <= stop) obj.setXpgUnits(Data.toUnsigned(buffer, pos + 11, pos + 12));
                if (pos + 14 <= stop) obj.setYpgUnits(Data.toUnsigned(buffer, pos + 13, pos + 14));
                if (pos + 17 <= stop) obj.setXpgSize(Data.toUnsigned(buffer, pos + 15, pos + 17));
                if (pos + 20 <= stop) obj.setYpgSize(Data.toUnsigned(buffer, pos + 18, pos + 20));
                if (pos + 23 <= stop) obj.setReserved(Data.toUnsigned(buffer, pos + 21, pos + 23));

                sf = obj;
            }
            case PGP -> {
                PGP obj = AfplibFactory.INSTANCE.createPGP();
                if (stop >= pos + 10) {
                    PGPRG(obj.getRG(), buffer, pos + 10, stop, 0, 1);
                }

                if (pos + 9 <= stop) obj.setConstant(Data.toUnsigned(buffer, pos + 9, pos + 9));

                sf = obj;
            }
            case PGP1 -> {
                PGP1 obj = AfplibFactory.INSTANCE.createPGP1();
                if (pos + 11 <= stop) obj.setXOset(Data.toUnsigned(buffer, pos + 9, pos + 11));
                if (pos + 14 <= stop) obj.setYOset(Data.toUnsigned(buffer, pos + 12, pos + 14));

                sf = obj;
            }
            case PMC -> {
                PMC obj = AfplibFactory.INSTANCE.createPMC();
                if (stop >= pos + 11) {
                    triplet(obj.getTriplets(), buffer, pos + 11, stop);
                }

                if (pos + 9 <= stop) obj.setPMCid(Data.toUnsigned(buffer, pos + 9, pos + 9));

                sf = obj;
            }
            case PPO -> {
                PPO obj = AfplibFactory.INSTANCE.createPPO();
                if (stop >= pos + 9) {
                    PPORG(obj.getRG(), buffer, pos + 9, stop, 0, 2);
                }

                sf = obj;
            }
            case PTD -> {
                PTD obj = AfplibFactory.INSTANCE.createPTD();
                if (stop >= pos + 23) {
                    cs(obj.getCS(), buffer, pos + 23, stop);
                }

                if (pos + 9 <= stop) obj.setXPBASE(Data.toUnsigned(buffer, pos + 9, pos + 9));
                if (pos + 10 <= stop) obj.setYPBASE(Data.toUnsigned(buffer, pos + 10, pos + 10));
                if (pos + 12 <= stop) obj.setXPUNITVL(Data.toUnsigned(buffer, pos + 11, pos + 12));
                if (pos + 14 <= stop) obj.setYPUNITVL(Data.toUnsigned(buffer, pos + 13, pos + 14));
                if (pos + 17 <= stop) obj.setXPEXTENT(Data.toUnsigned(buffer, pos + 15, pos + 17));
                if (pos + 20 <= stop) obj.setYPEXTENT(Data.toUnsigned(buffer, pos + 18, pos + 20));
                if (stop >= pos + 22) {
                    obj.setRESERVED(Data.toUnsigned(buffer, pos + 21, pos + 22));
                }

                sf = obj;
            }
            case PTD1 -> {
                PTD1 obj = AfplibFactory.INSTANCE.createPTD1();
                if (pos + 9 <= stop) obj.setXPBASE(Data.toUnsigned(buffer, pos + 9, pos + 9));
                if (pos + 10 <= stop) obj.setYPBASE(Data.toUnsigned(buffer, pos + 10, pos + 10));
                if (pos + 12 <= stop) obj.setXPUNITVL(Data.toUnsigned(buffer, pos + 11, pos + 12));
                if (pos + 14 <= stop) obj.setYPUNITVL(Data.toUnsigned(buffer, pos + 13, pos + 14));
                if (pos + 16 <= stop) obj.setXPEXTENT(Data.toUnsigned(buffer, pos + 15, pos + 16));
                if (pos + 18 <= stop) obj.setYPEXTENT(Data.toUnsigned(buffer, pos + 17, pos + 18));
                if (stop >= pos + 20) {
                    obj.setRESERVED(Data.toUnsigned(buffer, pos + 19, pos + 20));
                }

                sf = obj;
            }
            case PTX -> {
                PTX obj = AfplibFactory.INSTANCE.createPTX();
                if (stop >= pos + 9) {
                    cs(obj.getCS(), buffer, pos + 9, stop);
                }

                sf = obj;
            }
            case TLE -> {
                TLE obj = AfplibFactory.INSTANCE.createTLE();
                if (stop >= pos + 9) {
                    triplet(obj.getTriplets(), buffer, pos + 9, stop);
                }

                sf = obj;
            }
            case FGD -> {
                FGD obj = AfplibFactory.INSTANCE.createFGD();
                if (pos + 12 <= stop)
                    obj.setConData(Arrays.copyOfRange(buffer, pos + 9, pos + 12 + 1));

                sf = obj;
            }
            case null -> {
                sf = BaseFactory.INSTANCE.createUNKNSF();
                byte[] data = new byte[stop - pos + 1 + 2];
                System.arraycopy(buffer, pos, data, 0, stop - pos + 1 + 2);
                sf.setRawData(data);
            }
        }
        sf.setId(id);
        return sf;
    }

    void triplet(List<Triplet> triplets, byte[] buffer, int start, int bufstop) {
        int pos = start;
        int number = 0;
        while (pos + 1 <= bufstop) {
            int length = buffer[pos] & 0xff;
            if (length == 0) break;
            int id = buffer[pos + 1] & 0xff;
            int stop = pos + length - 1;
            if (stop > bufstop) break;
            switch (id) {
                case 128 -> {
                    AttributeQualifier obj = AfplibFactory.INSTANCE.createAttributeQualifier();
                    obj.setTripletId(id);
                    obj.setTripletNumber(number++);
                    obj.setTripletLength(length);
                    obj.setFileOffset(pos);
                    if (pos + 5 <= stop) obj.setSeqNum(Data.toUnsigned(buffer, pos + 2, pos + 5));
                    if (pos + 9 <= stop) obj.setLevNum(Data.toUnsigned(buffer, pos + 6, pos + 9));

                    triplets.add(obj);
                }

                case 54 -> {
                    AttributeValue obj = AfplibFactory.INSTANCE.createAttributeValue();
                    obj.setTripletId(id);
                    obj.setTripletNumber(number++);
                    obj.setTripletLength(length);
                    obj.setFileOffset(pos);
                    if (pos + 3 <= stop)
                        obj.setReserved0(Data.toUnsigned(buffer, pos + 2, pos + 3));

                    if (stop >= pos + 4)
                        obj.setAttVal(new String(buffer, pos + 4, stop - pos - 4 + 1, charset));

                    triplets.add(obj);
                }

                case 1 -> {
                    CGCSGID obj = AfplibFactory.INSTANCE.createCGCSGID();
                    obj.setTripletId(id);
                    obj.setTripletNumber(number++);
                    obj.setTripletLength(length);
                    obj.setFileOffset(pos);
                    if (pos + 3 <= stop) obj.setGCSGID(Data.toUnsigned(buffer, pos + 2, pos + 3));
                    if (pos + 5 <= stop) obj.setCPGID(Data.toUnsigned(buffer, pos + 4, pos + 5));

                    triplets.add(obj);
                    charset = CodepageHelper.getCharset(obj.getCPGID(), obj.getGCSGID());
                }

                case 99 -> {
                    CRCResourceManagement obj =
                            AfplibFactory.INSTANCE.createCRCResourceManagement();
                    obj.setTripletId(id);
                    obj.setTripletNumber(number++);
                    obj.setTripletLength(length);
                    obj.setFileOffset(pos);
                    if (pos + 2 <= stop) obj.setFmtQual(Data.toUnsigned(buffer, pos + 2, pos + 2));
                    if (pos + 5 <= stop) obj.setRMValue(Data.toUnsigned(buffer, pos + 3, pos + 5));
                    if (pos + 5 <= stop)
                        obj.setResClassFlg(Data.toUnsigned(buffer, pos + 5, pos + 5));

                    triplets.add(obj);
                }

                case 38 -> {
                    CharacterRotation obj = AfplibFactory.INSTANCE.createCharacterRotation();
                    obj.setTripletId(id);
                    obj.setTripletNumber(number++);
                    obj.setTripletLength(length);
                    obj.setFileOffset(pos);
                    if (pos + 3 <= stop) obj.setCharRot(Data.toUnsigned(buffer, pos + 2, pos + 3));

                    triplets.add(obj);
                }

                case 78 -> {
                    ColorSpecification obj = AfplibFactory.INSTANCE.createColorSpecification();
                    obj.setTripletId(id);
                    obj.setTripletNumber(number++);
                    obj.setTripletLength(length);
                    obj.setFileOffset(pos);
                    if (pos + 3 <= stop) obj.setColSpce(Data.toUnsigned(buffer, pos + 3, pos + 3));
                    if (pos + 8 <= stop) obj.setColSize1(Data.toUnsigned(buffer, pos + 8, pos + 8));
                    if (pos + 9 <= stop) obj.setColSize2(Data.toUnsigned(buffer, pos + 9, pos + 9));
                    if (pos + 10 <= stop)
                        obj.setColSize3(Data.toUnsigned(buffer, pos + 10, pos + 10));

                    if (pos + 11 <= stop)
                        obj.setColSize4(Data.toUnsigned(buffer, pos + 11, pos + 11));

                    if (stop >= pos + 12)
                        obj.setColor(Arrays.copyOfRange(buffer, pos + 12, stop + 1));

                    triplets.add(obj);
                }

                case 101 -> {
                    Comment obj = AfplibFactory.INSTANCE.createComment();
                    obj.setTripletId(id);
                    obj.setTripletNumber(number++);
                    obj.setTripletLength(length);
                    obj.setFileOffset(pos);
                    if (stop >= pos + 2)
                        obj.setComment(new String(buffer, pos + 2, stop - pos - 2 + 1, charset));

                    triplets.add(obj);
                }

                case 139 -> {
                    DataObjectFontDescriptor obj =
                            AfplibFactory.INSTANCE.createDataObjectFontDescriptor();
                    obj.setTripletId(id);
                    obj.setTripletNumber(number++);
                    obj.setTripletLength(length);
                    obj.setFileOffset(pos);
                    if (pos + 2 <= stop) obj.setDOFtFlgs(Data.toUnsigned(buffer, pos + 2, pos + 2));
                    if (pos + 3 <= stop) obj.setFontTech(Data.toUnsigned(buffer, pos + 3, pos + 3));
                    if (pos + 5 <= stop) obj.setVFS(Data.toUnsigned(buffer, pos + 4, pos + 5));
                    if (pos + 7 <= stop) obj.setHFS(Data.toUnsigned(buffer, pos + 6, pos + 7));
                    if (pos + 9 <= stop) obj.setCharRot(Data.toUnsigned(buffer, pos + 8, pos + 9));
                    if (pos + 11 <= stop)
                        obj.setEncEnv(Data.toUnsigned(buffer, pos + 10, pos + 11));

                    if (pos + 13 <= stop) obj.setEncID(Data.toUnsigned(buffer, pos + 12, pos + 13));
                    if (pos + 15 <= stop)
                        obj.setReserved(Arrays.copyOfRange(buffer, pos + 14, pos + 15 + 1));

                    triplets.add(obj);
                }

                case 67 -> {
                    DescriptorPosition obj = AfplibFactory.INSTANCE.createDescriptorPosition();
                    obj.setTripletId(id);
                    obj.setTripletNumber(number++);
                    obj.setTripletLength(length);
                    obj.setFileOffset(pos);
                    if (pos + 2 <= stop) obj.setDesPosID(Data.toUnsigned(buffer, pos + 2, pos + 2));

                    triplets.add(obj);
                }

                case 80 -> {
                    EncodingSchemeID obj = AfplibFactory.INSTANCE.createEncodingSchemeID();
                    obj.setTripletId(id);
                    obj.setTripletNumber(number++);
                    obj.setTripletLength(length);
                    obj.setFileOffset(pos);
                    if (pos + 3 <= stop) obj.setESidCP(Data.toUnsigned(buffer, pos + 2, pos + 3));
                    if (stop >= pos + 5) {
                        obj.setESidUD(Data.toUnsigned(buffer, pos + 4, pos + 5));
                    }

                    triplets.add(obj);
                }

                case 132 -> {
                    FontResolution obj = AfplibFactory.INSTANCE.createFontResolution();
                    obj.setTripletId(id);
                    obj.setTripletNumber(number++);
                    obj.setTripletLength(length);
                    obj.setFileOffset(pos);
                    if (pos + 2 <= stop) obj.setMetTech(Data.toUnsigned(buffer, pos + 2, pos + 2));
                    if (pos + 3 <= stop) obj.setRPuBase(Data.toUnsigned(buffer, pos + 3, pos + 3));
                    if (pos + 5 <= stop) obj.setRPUnits(Data.toUnsigned(buffer, pos + 4, pos + 5));

                    triplets.add(obj);
                }

                case 2 -> {
                    FullyQualifiedName obj = AfplibFactory.INSTANCE.createFullyQualifiedName();
                    obj.setTripletId(id);
                    obj.setTripletNumber(number++);
                    obj.setTripletLength(length);
                    obj.setFileOffset(pos);
                    if (pos + 2 <= stop) obj.setFQNType(Data.toUnsigned(buffer, pos + 2, pos + 2));
                    if (pos + 3 <= stop)
                        obj.setFQNFormat(Data.toUnsigned(buffer, pos + 3, pos + 3));

                    if (stop >= pos + 4)
                        obj.setFQName(new String(buffer, pos + 4, stop - pos - 4 + 1, charset));

                    triplets.add(obj);
                    if (obj.getFQNType() == FullyQualifiedNameFQNType.CONST_DATA_OBJECT_INTERNAL_RESOURCE_REFERENCE_VALUE
                            && stop >= pos + 4) {
                        Integer lid = Data.toUnsigned(buffer, pos + 4, pos + 4);
                        obj.setFQName(lid.toString());
                    }
                }

                case 98 -> {
                    LocalDateAndTimeStamp obj =
                            AfplibFactory.INSTANCE.createLocalDateAndTimeStamp();
                    obj.setTripletId(id);
                    obj.setTripletNumber(number++);
                    obj.setTripletLength(length);
                    obj.setFileOffset(pos);
                    if (pos + 2 <= stop)
                        obj.setStampType(Data.toUnsigned(buffer, pos + 2, pos + 2));

                    if (pos + 3 <= stop) obj.setTHunYear(Data.toUnsigned(buffer, pos + 3, pos + 3));
                    if (pos + 5 <= stop) obj.setTenYear(Data.toUnsigned(buffer, pos + 4, pos + 5));
                    if (pos + 8 <= stop) obj.setDay(Data.toUnsigned(buffer, pos + 6, pos + 8));
                    if (pos + 10 <= stop) obj.setHour(Data.toUnsigned(buffer, pos + 9, pos + 10));
                    if (pos + 12 <= stop)
                        obj.setMinute(Data.toUnsigned(buffer, pos + 11, pos + 12));

                    if (pos + 14 <= stop)
                        obj.setSecond(Data.toUnsigned(buffer, pos + 13, pos + 14));

                    if (pos + 16 <= stop)
                        obj.setHundSec(Data.toUnsigned(buffer, pos + 15, pos + 16));

                    triplets.add(obj);
                }

                case 114 -> {
                    UniversalDateAndTimeStamp obj =
                            AfplibFactory.INSTANCE.createUniversalDateAndTimeStamp();
                    obj.setTripletId(id);
                    obj.setTripletNumber(number++);
                    obj.setTripletLength(length);
                    obj.setFileOffset(pos);
                    if (pos + 2 <= stop) obj.setReserved(Data.toUnsigned(buffer, pos + 2, pos + 2));
                    if (pos + 4 <= stop) obj.setYearAD(Data.toUnsigned(buffer, pos + 3, pos + 4));
                    if (pos + 5 <= stop) obj.setMonth(Data.toUnsigned(buffer, pos + 5, pos + 5));
                    if (pos + 6 <= stop) obj.setDay(Data.toUnsigned(buffer, pos + 6, pos + 6));
                    if (pos + 7 <= stop) obj.setHour(Data.toUnsigned(buffer, pos + 7, pos + 7));
                    if (pos + 8 <= stop) obj.setMinute(Data.toUnsigned(buffer, pos + 8, pos + 8));
                    if (pos + 9 <= stop) obj.setSecond(Data.toUnsigned(buffer, pos + 9, pos + 9));
                    if (pos + 10 <= stop)
                        obj.setTimeZone(Data.toUnsigned(buffer, pos + 10, pos + 10));

                    if (pos + 11 <= stop)
                        obj.setUTCDiffH(Data.toUnsigned(buffer, pos + 11, pos + 11));

                    if (pos + 12 <= stop)
                        obj.setUTCDiffM(Data.toUnsigned(buffer, pos + 12, pos + 12));

                    triplets.add(obj);
                }

                case 4 -> {
                    MappingOption obj = AfplibFactory.INSTANCE.createMappingOption();
                    obj.setTripletId(id);
                    obj.setTripletNumber(number++);
                    obj.setTripletLength(length);
                    obj.setFileOffset(pos);
                    if (pos + 2 <= stop) obj.setMapValue(Data.toUnsigned(buffer, pos + 2, pos + 2));

                    triplets.add(obj);
                }

                case 69 -> {
                    MediaEjectControl obj = AfplibFactory.INSTANCE.createMediaEjectControl();
                    obj.setTripletId(id);
                    obj.setTripletNumber(number++);
                    obj.setTripletLength(length);
                    obj.setFileOffset(pos);
                    if (pos + 2 <= stop) obj.setReserved(Data.toUnsigned(buffer, pos + 2, pos + 2));
                    if (pos + 3 <= stop) obj.setEjCtrl(Data.toUnsigned(buffer, pos + 3, pos + 3));

                    triplets.add(obj);
                }

                case 86 -> {
                    MediumMapPageNumber obj = AfplibFactory.INSTANCE.createMediumMapPageNumber();
                    obj.setTripletId(id);
                    obj.setTripletNumber(number++);
                    obj.setTripletLength(length);
                    obj.setFileOffset(pos);
                    if (pos + 5 <= stop) obj.setPageNum(Data.toUnsigned(buffer, pos + 2, pos + 5));

                    triplets.add(obj);
                }

                case 104 -> {
                    MediumOrientation obj = AfplibFactory.INSTANCE.createMediumOrientation();
                    obj.setTripletId(id);
                    obj.setTripletNumber(number++);
                    obj.setTripletLength(length);
                    obj.setFileOffset(pos);
                    if (pos + 2 <= stop)
                        obj.setMedOrient(Data.toUnsigned(buffer, pos + 2, pos + 2));

                    triplets.add(obj);
                }

                case 75 -> {
                    MeasurementUnits obj = AfplibFactory.INSTANCE.createMeasurementUnits();
                    obj.setTripletId(id);
                    obj.setTripletNumber(number++);
                    obj.setTripletLength(length);
                    obj.setFileOffset(pos);
                    if (pos + 2 <= stop) obj.setXoaBase(Data.toUnsigned(buffer, pos + 2, pos + 2));
                    if (pos + 3 <= stop) obj.setYoaBase(Data.toUnsigned(buffer, pos + 3, pos + 3));
                    if (pos + 5 <= stop) obj.setXoaUnits(Data.toUnsigned(buffer, pos + 4, pos + 5));
                    if (pos + 7 <= stop) obj.setYoaUnits(Data.toUnsigned(buffer, pos + 6, pos + 7));

                    triplets.add(obj);
                }

                case 24 -> {
                    MODCAInterchangeSet obj = AfplibFactory.INSTANCE.createMODCAInterchangeSet();
                    obj.setTripletId(id);
                    obj.setTripletNumber(number++);
                    obj.setTripletLength(length);
                    obj.setFileOffset(pos);
                    if (pos + 2 <= stop) obj.setIStype(Data.toUnsigned(buffer, pos + 2, pos + 2));
                    if (pos + 4 <= stop) obj.setISid(Data.toUnsigned(buffer, pos + 3, pos + 4));

                    triplets.add(obj);
                }

                case 76 -> {
                    ObjectAreaSize obj = AfplibFactory.INSTANCE.createObjectAreaSize();
                    obj.setTripletId(id);
                    obj.setTripletNumber(number++);
                    obj.setTripletLength(length);
                    obj.setFileOffset(pos);
                    if (pos + 2 <= stop) obj.setSizeType(Data.toUnsigned(buffer, pos + 2, pos + 2));
                    if (pos + 5 <= stop) obj.setXoaSize(Data.toUnsigned(buffer, pos + 3, pos + 5));
                    if (pos + 8 <= stop) obj.setYoaSize(Data.toUnsigned(buffer, pos + 6, pos + 8));

                    triplets.add(obj);
                }

                case 16 -> {
                    ObjectClassification obj = AfplibFactory.INSTANCE.createObjectClassification();
                    obj.setTripletId(id);
                    obj.setTripletNumber(number++);
                    obj.setTripletLength(length);
                    obj.setFileOffset(pos);
                    if (pos + 3 <= stop) obj.setObjClass(Data.toUnsigned(buffer, pos + 3, pos + 3));
                    if (pos + 7 <= stop)
                        obj.setStrucFlgs(Data.toUnsigned(buffer, pos + 6, pos + 7));

                    if (pos + 23 <= stop)
                        obj.setRegObjId(Arrays.copyOfRange(buffer, pos + 8, pos + 23 + 1));

                    if (stop >= pos + 55) {
                        obj.setObjTpName(new String(buffer, pos + 24, 32, charset));
                    }

                    if (stop >= pos + 63) {
                        obj.setObjLev(new String(buffer, pos + 56, 8, charset));
                    }

                    if (stop >= pos + 95) {
                        obj.setCompName(new String(buffer, pos + 64, 32, charset));
                    }

                    triplets.add(obj);
                }

                case -33 -> {
                    ObjectFunctionSetSpecification obj =
                            AfplibFactory.INSTANCE.createObjectFunctionSetSpecification();
                    obj.setTripletId(id);
                    obj.setTripletNumber(number++);
                    obj.setTripletLength(length);
                    obj.setFileOffset(pos);
                    if (pos + 2 <= stop) obj.setObjType(Data.toUnsigned(buffer, pos + 2, pos + 2));
                    if (pos + 3 <= stop) obj.setArchVrsn(Data.toUnsigned(buffer, pos + 3, pos + 3));
                    if (pos + 5 <= stop) obj.setDCAFnSet(Data.toUnsigned(buffer, pos + 4, pos + 5));
                    if (pos + 7 <= stop) obj.setOCAFnSet(Data.toUnsigned(buffer, pos + 6, pos + 7));

                    triplets.add(obj);
                }

                case 90 -> {
                    ObjectOffset obj = AfplibFactory.INSTANCE.createObjectOffset();
                    obj.setTripletId(id);
                    obj.setTripletNumber(number++);
                    obj.setTripletLength(length);
                    obj.setFileOffset(pos);
                    if (pos + 2 <= stop) obj.setObjTpe(Data.toUnsigned(buffer, pos + 2, pos + 2));
                    if (pos + 7 <= stop) obj.setObjOset(Data.toUnsigned(buffer, pos + 4, pos + 7));
                    if (stop >= pos + 11) {
                        obj.setObjOstHi(Data.toUnsigned(buffer, pos + 8, pos + 11));
                    }

                    triplets.add(obj);
                }

                case 33 -> {
                    ResourceObjectType obj = AfplibFactory.INSTANCE.createResourceObjectType();
                    obj.setTripletId(id);
                    obj.setTripletNumber(number++);
                    obj.setTripletLength(length);
                    obj.setFileOffset(pos);
                    if (pos + 2 <= stop) obj.setObjType(Data.toUnsigned(buffer, pos + 2, pos + 2));
                    if (pos + 9 <= stop)
                        obj.setConData(Arrays.copyOfRange(buffer, pos + 3, pos + 9 + 1));

                    triplets.add(obj);
                }

                case 129 -> {
                    PagePositionInformation obj =
                            AfplibFactory.INSTANCE.createPagePositionInformation();
                    obj.setTripletId(id);
                    obj.setTripletNumber(number++);
                    obj.setTripletLength(length);
                    obj.setFileOffset(pos);
                    if (pos + 2 <= stop) obj.setPGPRG(Data.toUnsigned(buffer, pos + 2, pos + 2));

                    triplets.add(obj);
                }

                case 131 -> {
                    PresentationControl obj = AfplibFactory.INSTANCE.createPresentationControl();
                    obj.setTripletId(id);
                    obj.setTripletNumber(number++);
                    obj.setTripletLength(length);
                    obj.setFileOffset(pos);
                    if (pos + 2 <= stop) obj.setPRSFlg(Data.toUnsigned(buffer, pos + 2, pos + 2));

                    triplets.add(obj);
                }

                case 112 -> {
                    PresentationSpaceResetMixing obj =
                            AfplibFactory.INSTANCE.createPresentationSpaceResetMixing();
                    obj.setTripletId(id);
                    obj.setTripletNumber(number++);
                    obj.setTripletLength(length);
                    obj.setFileOffset(pos);
                    if (pos + 2 <= stop) obj.setBgMxFlag(Data.toUnsigned(buffer, pos + 2, pos + 2));

                    triplets.add(obj);
                }

                case 113 -> {
                    PresentationSpaceMixingRules obj =
                            AfplibFactory.INSTANCE.createPresentationSpaceMixingRules();
                    obj.setTripletId(id);
                    obj.setTripletNumber(number++);
                    obj.setTripletLength(length);
                    obj.setFileOffset(pos);
                    triplets.add(obj);
                }

                case 36 -> {
                    ResourceLocalIdentifier obj =
                            AfplibFactory.INSTANCE.createResourceLocalIdentifier();
                    obj.setTripletId(id);
                    obj.setTripletNumber(number++);
                    obj.setTripletLength(length);
                    obj.setFileOffset(pos);
                    if (pos + 2 <= stop) obj.setResType(Data.toUnsigned(buffer, pos + 2, pos + 2));
                    if (pos + 3 <= stop) obj.setResLID(Data.toUnsigned(buffer, pos + 3, pos + 3));

                    triplets.add(obj);
                }

                case 37 -> {
                    ResourceSectionNumber obj =
                            AfplibFactory.INSTANCE.createResourceSectionNumber();
                    obj.setTripletId(id);
                    obj.setTripletNumber(number++);
                    obj.setTripletLength(length);
                    obj.setFileOffset(pos);
                    if (pos + 2 <= stop) obj.setResSNum(Data.toUnsigned(buffer, pos + 2, pos + 2));

                    triplets.add(obj);
                }

                case 29 -> {
                    TextOrientation obj = AfplibFactory.INSTANCE.createTextOrientation();
                    obj.setTripletId(id);
                    obj.setTripletNumber(number++);
                    obj.setTripletLength(length);
                    obj.setFileOffset(pos);
                    if (pos + 3 <= stop) obj.setIAxis(Data.toUnsigned(buffer, pos + 2, pos + 3));
                    if (pos + 5 <= stop) obj.setBAxis(Data.toUnsigned(buffer, pos + 4, pos + 5));

                    triplets.add(obj);
                }

                case 93 -> {
                    FontHorizontalScaleFactor obj =
                            AfplibFactory.INSTANCE.createFontHorizontalScaleFactor();
                    obj.setTripletId(id);
                    obj.setTripletNumber(number++);
                    obj.setTripletLength(length);
                    obj.setFileOffset(pos);
                    if (pos + 3 <= stop) obj.setHscale(Data.toUnsigned(buffer, pos + 2, pos + 3));

                    triplets.add(obj);
                }

                case 31 -> {
                    FontDescriptorSpecification obj =
                            AfplibFactory.INSTANCE.createFontDescriptorSpecification();
                    obj.setTripletId(id);
                    obj.setTripletNumber(number++);
                    obj.setTripletLength(length);
                    obj.setFileOffset(pos);
                    if (pos + 2 <= stop)
                        obj.setFtWtClass(Data.toUnsigned(buffer, pos + 2, pos + 2));

                    if (pos + 3 <= stop)
                        obj.setFtWdClass(Data.toUnsigned(buffer, pos + 3, pos + 3));

                    if (pos + 5 <= stop) obj.setFtHeight(Data.toUnsigned(buffer, pos + 4, pos + 5));
                    if (pos + 7 <= stop) obj.setFtWidth(Data.toUnsigned(buffer, pos + 6, pos + 7));
                    if (pos + 8 <= stop)
                        obj.setFtDsFlags(Data.toUnsigned(buffer, pos + 8, pos + 8));

                    if (stop >= pos + 19) {
                        obj.setFtUsFlags(Data.toUnsigned(buffer, pos + 19, pos + 19));
                    }

                    triplets.add(obj);
                }

                case 116 -> {
                    TonerSaver obj = AfplibFactory.INSTANCE.createTonerSaver();
                    obj.setTripletId(id);
                    obj.setTripletNumber(number++);
                    obj.setTripletLength(length);
                    obj.setFileOffset(pos);
                    if (pos + 3 <= stop) obj.setTSvCtrl(Data.toUnsigned(buffer, pos + 3, pos + 3));

                    triplets.add(obj);
                }

                case 117 -> {
                    ColorFidelity obj = AfplibFactory.INSTANCE.createColorFidelity();
                    obj.setTripletId(id);
                    obj.setTripletNumber(number++);
                    obj.setTripletLength(length);
                    obj.setFileOffset(pos);
                    if (pos + 2 <= stop) obj.setStpCoEx(Data.toUnsigned(buffer, pos + 2, pos + 2));
                    if (pos + 4 <= stop) obj.setRepCoEx(Data.toUnsigned(buffer, pos + 4, pos + 4));
                    if (pos + 6 <= stop) obj.setColSub(Data.toUnsigned(buffer, pos + 6, pos + 6));

                    triplets.add(obj);
                }

                case 120 -> {
                    FontFidelity obj = AfplibFactory.INSTANCE.createFontFidelity();
                    obj.setTripletId(id);
                    obj.setTripletNumber(number++);
                    obj.setTripletLength(length);
                    obj.setFileOffset(pos);
                    if (pos + 2 <= stop) obj.setStpFntEx(Data.toUnsigned(buffer, pos + 2, pos + 2));

                    triplets.add(obj);
                }

                case 134 -> {
                    TextFidelity obj = AfplibFactory.INSTANCE.createTextFidelity();
                    obj.setTripletId(id);
                    obj.setTripletNumber(number++);
                    obj.setTripletLength(length);
                    obj.setFileOffset(pos);
                    if (pos + 2 <= stop) obj.setStpTxtEx(Data.toUnsigned(buffer, pos + 2, pos + 2));
                    if (pos + 4 <= stop) obj.setRepTxtEx(Data.toUnsigned(buffer, pos + 4, pos + 4));

                    triplets.add(obj);
                }

                case 135 -> {
                    MediaFidelity obj = AfplibFactory.INSTANCE.createMediaFidelity();
                    obj.setTripletId(id);
                    obj.setTripletNumber(number++);
                    obj.setTripletLength(length);
                    obj.setFileOffset(pos);
                    if (pos + 2 <= stop) obj.setStpMedEx(Data.toUnsigned(buffer, pos + 2, pos + 2));
                    if (pos + 6 <= stop)
                        obj.setReserved(Arrays.copyOfRange(buffer, pos + 3, pos + 6 + 1));

                    triplets.add(obj);
                }

                case 136 -> {
                    FinishingFidelity obj = AfplibFactory.INSTANCE.createFinishingFidelity();
                    obj.setTripletId(id);
                    obj.setTripletNumber(number++);
                    obj.setTripletLength(length);
                    obj.setFileOffset(pos);
                    if (pos + 2 <= stop) obj.setStpFinEx(Data.toUnsigned(buffer, pos + 2, pos + 2));
                    if (pos + 4 <= stop) obj.setRepFinEx(Data.toUnsigned(buffer, pos + 4, pos + 4));

                    triplets.add(obj);
                }

                case 150 -> {
                    CMRFidelity obj = AfplibFactory.INSTANCE.createCMRFidelity();
                    obj.setTripletId(id);
                    obj.setTripletNumber(number++);
                    obj.setTripletLength(length);
                    obj.setFileOffset(pos);
                    if (pos + 2 <= stop) obj.setStpCMREx(Data.toUnsigned(buffer, pos + 2, pos + 2));
                    if (pos + 4 <= stop) obj.setRepCMREx(Data.toUnsigned(buffer, pos + 4, pos + 4));

                    triplets.add(obj);
                }

                case 87 -> {
                    ObjectByteExtent obj = AfplibFactory.INSTANCE.createObjectByteExtent();
                    obj.setTripletId(id);
                    obj.setTripletNumber(number++);
                    obj.setTripletLength(length);
                    obj.setFileOffset(pos);
                    if (pos + 5 <= stop) obj.setByteExt(Data.toUnsigned(buffer, pos + 2, pos + 5));
                    if (stop >= pos + 9) {
                        obj.setByteExtHi(Data.toUnsigned(buffer, pos + 6, pos + 9));
                    }

                    triplets.add(obj);
                }

                case 45 -> {
                    ObjectByteOffset obj = AfplibFactory.INSTANCE.createObjectByteOffset();
                    obj.setTripletId(id);
                    obj.setTripletNumber(number++);
                    obj.setTripletLength(length);
                    obj.setFileOffset(pos);
                    if (pos + 5 <= stop) obj.setDirByOff(Data.toUnsigned(buffer, pos + 2, pos + 5));
                    if (stop >= pos + 9) {
                        obj.setDirByHi(Data.toUnsigned(buffer, pos + 6, pos + 9));
                    }

                    triplets.add(obj);
                }

                case 89 -> {
                    ObjectStructuredFieldExtent obj =
                            AfplibFactory.INSTANCE.createObjectStructuredFieldExtent();
                    obj.setTripletId(id);
                    obj.setTripletNumber(number++);
                    obj.setTripletLength(length);
                    obj.setFileOffset(pos);
                    if (pos + 5 <= stop) obj.setSFExt(Data.toUnsigned(buffer, pos + 2, pos + 5));
                    if (stop >= pos + 9) {
                        obj.setSFExtHi(Data.toUnsigned(buffer, pos + 6, pos + 9));
                    }

                    triplets.add(obj);
                }

                case 88 -> {
                    ObjectStructuredFieldOffset obj =
                            AfplibFactory.INSTANCE.createObjectStructuredFieldOffset();
                    obj.setTripletId(id);
                    obj.setTripletNumber(number++);
                    obj.setTripletLength(length);
                    obj.setFileOffset(pos);
                    if (pos + 5 <= stop) obj.setSFOff(Data.toUnsigned(buffer, pos + 2, pos + 5));
                    if (stop >= pos + 9) {
                        obj.setSFOffHi(Data.toUnsigned(buffer, pos + 6, pos + 9));
                    }

                    triplets.add(obj);
                }

                case 94 -> {
                    ObjectCount obj = AfplibFactory.INSTANCE.createObjectCount();
                    obj.setTripletId(id);
                    obj.setTripletNumber(number++);
                    obj.setTripletLength(length);
                    obj.setFileOffset(pos);
                    if (pos + 2 <= stop) obj.setSubObj(Data.toUnsigned(buffer, pos + 2, pos + 2));
                    if (pos + 7 <= stop) obj.setSObjNum(Data.toUnsigned(buffer, pos + 4, pos + 7));
                    if (stop >= pos + 11) {
                        obj.setSobjNmHi(Data.toUnsigned(buffer, pos + 8, pos + 11));
                    }

                    triplets.add(obj);
                }

                case 100 -> {
                    ObjectOriginIdentifier obj =
                            AfplibFactory.INSTANCE.createObjectOriginIdentifier();
                    obj.setTripletId(id);
                    obj.setTripletNumber(number++);
                    obj.setTripletLength(length);
                    obj.setFileOffset(pos);
                    if (pos + 2 <= stop) obj.setSystem(Data.toUnsigned(buffer, pos + 2, pos + 2));
                    if (pos + 10 <= stop)
                        obj.setSysID(Arrays.copyOfRange(buffer, pos + 3, pos + 10 + 1));

                    if (pos + 16 <= stop)
                        obj.setMedID(Arrays.copyOfRange(buffer, pos + 11, pos + 16 + 1));

                    if (pos + 60 <= stop)
                        obj.setDSID(Arrays.copyOfRange(buffer, pos + 17, pos + 60 + 1));

                    triplets.add(obj);
                }

                case 39 -> {
                    LineDataObjectPositionMigration obj =
                            AfplibFactory.INSTANCE.createLineDataObjectPositionMigration();
                    obj.setTripletId(id);
                    obj.setTripletNumber(number++);
                    obj.setTripletLength(length);
                    obj.setFileOffset(pos);
                    if (pos + 2 <= stop)
                        obj.setTempOrient(Data.toUnsigned(buffer, pos + 2, pos + 2));

                    triplets.add(obj);
                }

                case 145 -> {
                    ColorManagementResourceDescriptor obj =
                            AfplibFactory.INSTANCE.createColorManagementResourceDescriptor();
                    obj.setTripletId(id);
                    obj.setTripletNumber(number++);
                    obj.setTripletLength(length);
                    obj.setFileOffset(pos);
                    if (pos + 3 <= stop) obj.setProcMode(Data.toUnsigned(buffer, pos + 3, pos + 3));
                    if (pos + 4 <= stop) obj.setCMRScpe(Data.toUnsigned(buffer, pos + 4, pos + 4));

                    triplets.add(obj);
                }

                case 154 -> {
                    ImageResolution obj = AfplibFactory.INSTANCE.createImageResolution();
                    obj.setTripletId(id);
                    obj.setTripletNumber(number++);
                    obj.setTripletLength(length);
                    obj.setFileOffset(pos);
                    if (pos + 4 <= stop) obj.setXBase(Data.toUnsigned(buffer, pos + 4, pos + 4));
                    if (pos + 5 <= stop) obj.setYBase(Data.toUnsigned(buffer, pos + 5, pos + 5));
                    if (pos + 7 <= stop) obj.setXResol(Data.toUnsigned(buffer, pos + 6, pos + 7));
                    if (pos + 9 <= stop) obj.setYResol(Data.toUnsigned(buffer, pos + 8, pos + 9));

                    triplets.add(obj);
                }

                case 156 -> {
                    ObjectContainerPresentationSpaceSize obj =
                            AfplibFactory.INSTANCE.createObjectContainerPresentationSpaceSize();
                    obj.setTripletId(id);
                    obj.setTripletNumber(number++);
                    obj.setTripletLength(length);
                    obj.setFileOffset(pos);
                    if (pos + 4 <= stop) obj.setPDFSize(Data.toUnsigned(buffer, pos + 4, pos + 4));

                    triplets.add(obj);
                }

                case 34 -> {
                    ExtendedResourceLocalIdentifier obj =
                            AfplibFactory.INSTANCE.createExtendedResourceLocalIdentifier();
                    obj.setTripletId(id);
                    obj.setTripletNumber(number++);
                    obj.setTripletLength(length);
                    obj.setFileOffset(pos);
                    if (pos + 2 <= stop) obj.setResType(Data.toUnsigned(buffer, pos + 2, pos + 2));
                    if (pos + 6 <= stop) obj.setResLID(Data.toUnsigned(buffer, pos + 3, pos + 6));

                    triplets.add(obj);
                }

                case 121 -> {
                    MetricAdjustment obj = AfplibFactory.INSTANCE.createMetricAdjustment();
                    obj.setTripletId(id);
                    obj.setTripletNumber(number++);
                    obj.setTripletLength(length);
                    obj.setFileOffset(pos);
                    if (pos + 2 <= stop) obj.setUnitBase(Data.toUnsigned(buffer, pos + 2, pos + 2));
                    if (pos + 4 <= stop) obj.setXUPUB(Data.toUnsigned(buffer, pos + 3, pos + 4));
                    if (pos + 6 <= stop) obj.setYUPUB(Data.toUnsigned(buffer, pos + 5, pos + 6));
                    if (pos + 8 <= stop)
                        obj.setHUniformIncrement(Data.toSigned(buffer, pos + 7, pos + 8));

                    if (pos + 10 <= stop)
                        obj.setVUniformIncrement(Data.toSigned(buffer, pos + 9, pos + 10));

                    if (pos + 12 <= stop)
                        obj.setHBaselineIncrement(Data.toSigned(buffer, pos + 11, pos + 12));

                    if (pos + 14 <= stop)
                        obj.setVBaselineIncrement(Data.toSigned(buffer, pos + 13, pos + 14));

                    triplets.add(obj);
                }

                case 109 -> {
                    ExtensionFont obj = AfplibFactory.INSTANCE.createExtensionFont();
                    obj.setTripletId(id);
                    obj.setTripletNumber(number++);
                    obj.setTripletLength(length);
                    obj.setFileOffset(pos);
                    if (pos + 3 <= stop) obj.setGCSGID(Data.toUnsigned(buffer, pos + 2, pos + 3));

                    triplets.add(obj);
                }

                case 149 -> {
                    RenderingIntent obj = AfplibFactory.INSTANCE.createRenderingIntent();
                    obj.setTripletId(id);
                    obj.setTripletNumber(number++);
                    obj.setTripletLength(length);
                    obj.setFileOffset(pos);
                    if (pos + 3 <= stop) obj.setReserved(Data.toUnsigned(buffer, pos + 2, pos + 3));
                    if (pos + 4 <= stop) obj.setIOCARI(Data.toUnsigned(buffer, pos + 4, pos + 4));
                    if (pos + 5 <= stop) obj.setOCRI(Data.toUnsigned(buffer, pos + 5, pos + 5));
                    if (pos + 6 <= stop) obj.setPTOCRI(Data.toUnsigned(buffer, pos + 6, pos + 6));
                    if (pos + 7 <= stop) obj.setGOCARI(Data.toUnsigned(buffer, pos + 7, pos + 7));
                    if (pos + 9 <= stop)
                        obj.setReserved2(Data.toUnsigned(buffer, pos + 8, pos + 9));

                    triplets.add(obj);
                }

                case 32 -> {
                    FontCodedGraphicCharacterSetGlobalIdentifier obj =
                            AfplibFactory.INSTANCE
                                    .createFontCodedGraphicCharacterSetGlobalIdentifier();
                    obj.setTripletId(id);
                    obj.setTripletNumber(number++);
                    obj.setTripletLength(length);
                    obj.setFileOffset(pos);
                    if (pos + 3 <= stop) obj.setGCSGID(Data.toUnsigned(buffer, pos + 2, pos + 3));
                    if (pos + 5 <= stop) obj.setCPGID(Data.toUnsigned(buffer, pos + 4, pos + 5));

                    triplets.add(obj);
                }

                case 140 -> {
                    LocaleSelector obj = AfplibFactory.INSTANCE.createLocaleSelector();
                    obj.setTripletId(id);
                    obj.setTripletNumber(number++);
                    obj.setTripletLength(length);
                    obj.setFileOffset(pos);
                    if (pos + 3 <= stop) obj.setLocFlgs(Data.toUnsigned(buffer, pos + 3, pos + 3));
                    if (pos + 11 <= stop) obj.setLangCode(new String(buffer, pos + 4, 8, charset));
                    if (pos + 19 <= stop) obj.setScrptCde(new String(buffer, pos + 12, 8, charset));
                    if (pos + 27 <= stop) obj.setRegCde(new String(buffer, pos + 20, 8, charset));
                    if (pos + 35 <= stop)
                        obj.setReserved(Arrays.copyOfRange(buffer, pos + 28, pos + 35 + 1));

                    if (stop >= pos + 36) {
                        obj.setVarCde(new String(buffer, pos + 36, stop - pos - 36 + 1, charset));
                    }

                    triplets.add(obj);
                }

                case 133 -> {
                    FinishingOperation obj = AfplibFactory.INSTANCE.createFinishingOperation();
                    obj.setTripletId(id);
                    obj.setTripletNumber(number++);
                    obj.setTripletLength(length);
                    obj.setFileOffset(pos);
                    if (pos + 2 <= stop) obj.setFOpType(Data.toUnsigned(buffer, pos + 2, pos + 2));
                    if (pos + 5 <= stop) obj.setRefEdge(Data.toUnsigned(buffer, pos + 5, pos + 5));
                    if (pos + 6 <= stop) obj.setFOpCnt(Data.toUnsigned(buffer, pos + 6, pos + 6));
                    if (pos + 8 <= stop) obj.setAxOffst(Data.toUnsigned(buffer, pos + 7, pos + 8));
                    if (stop >= pos + 9) {
                        obj.setOpPos(Arrays.copyOfRange(buffer, pos + 9, stop + 1));
                    }

                    triplets.add(obj);
                }

                case 142 -> {
                    UP3iFinishingOperation obj =
                            AfplibFactory.INSTANCE.createUP3iFinishingOperation();
                    obj.setTripletId(id);
                    obj.setTripletNumber(number++);
                    obj.setTripletLength(length);
                    obj.setFileOffset(pos);
                    if (pos + 2 <= stop) obj.setSeqnum(Data.toUnsigned(buffer, pos + 2, pos + 2));
                    if (stop >= pos + 4)
                        obj.setUP3iDat(Arrays.copyOfRange(buffer, pos + 4, stop + 1));

                    triplets.add(obj);
                }

                case 151 -> {
                    DeviceAppearance obj = AfplibFactory.INSTANCE.createDeviceAppearance();
                    obj.setTripletId(id);
                    obj.setTripletNumber(number++);
                    obj.setTripletLength(length);
                    obj.setFileOffset(pos);
                    if (pos + 4 <= stop) obj.setDevApp(Data.toUnsigned(buffer, pos + 3, pos + 4));
                    if (pos + 6 <= stop)
                        obj.setReserved(Arrays.copyOfRange(buffer, pos + 5, pos + 6 + 1));

                    triplets.add(obj);
                }

                case 108 -> {
                    ResourceObjectInclude obj =
                            AfplibFactory.INSTANCE.createResourceObjectInclude();
                    obj.setTripletId(id);
                    obj.setTripletNumber(number++);
                    obj.setTripletLength(length);
                    obj.setFileOffset(pos);
                    if (pos + 2 <= stop) obj.setObjType(Data.toUnsigned(buffer, pos + 2, pos + 2));
                    if (pos + 10 <= stop) obj.setObjName(new String(buffer, pos + 3, 8, charset));
                    if (pos + 13 <= stop)
                        obj.setXobjOset(Data.toSigned(buffer, pos + 11, pos + 13));

                    if (pos + 16 <= stop)
                        obj.setYobjOset(Data.toSigned(buffer, pos + 14, pos + 16));

                    if (stop >= pos + 18) {
                        obj.setObOrent(Data.toUnsigned(buffer, pos + 17, pos + 18));
                    }

                    triplets.add(obj);
                }

                case 70 -> {
                    PageOverlayConditionalProcessing obj =
                            AfplibFactory.INSTANCE.createPageOverlayConditionalProcessing();
                    obj.setTripletId(id);
                    obj.setTripletNumber(number++);
                    obj.setTripletLength(length);
                    obj.setFileOffset(pos);
                    if (pos + 2 <= stop) obj.setPgOvType(Data.toUnsigned(buffer, pos + 2, pos + 2));
                    if (stop >= pos + 3) {
                        obj.setLevel(Data.toUnsigned(buffer, pos + 3, pos + 3));
                    }

                    triplets.add(obj);
                }

                case 71 -> {
                    ResourceUsageAttribute obj =
                            AfplibFactory.INSTANCE.createResourceUsageAttribute();
                    obj.setTripletId(id);
                    obj.setTripletNumber(number++);
                    obj.setTripletLength(length);
                    obj.setFileOffset(pos);
                    if (pos + 2 <= stop)
                        obj.setFrequency(Data.toUnsigned(buffer, pos + 2, pos + 2));

                    triplets.add(obj);
                }
            }
            pos += length;
        }
    }

    void sdf(List<Triplet> triplets, byte[] buffer, int start, int bufstop) {
        int pos = start;
        int lengthSize, lengthOffset, idSize, lengthAddition;
        int number = 0;
        while (pos + 1 <= bufstop) {
            if (0xfe == Integer.valueOf(Data.toHex(buffer, pos, 1), 16)) {
                lengthSize = 2;
                lengthOffset = 2;
                idSize = 2;
                lengthAddition = 4;
            } else {
                lengthSize = 1;
                lengthOffset = 1;
                idSize = 1;
                lengthAddition = 2;
            }
            int id = Integer.valueOf(Data.toHex(buffer, pos, idSize), 16);
            int length =
                    Data.toUnsigned(
                            buffer, pos + lengthOffset, pos + lengthOffset - 1 + lengthSize);
            length += lengthAddition;
            int stop = pos + length - 1;
            if (stop > bufstop) break;
            switch (id) {
                case 112 -> {
                    BeginSegment obj = AfplibFactory.INSTANCE.createBeginSegment();
                    obj.setTripletId(id);
                    obj.setTripletNumber(number++);
                    obj.setTripletLength(length);
                    obj.setFileOffset(pos);
                    if (stop >= pos + 5) {
                        obj.setSEGNAME(Data.toUnsigned(buffer, pos + 2, pos + 5));
                    }

                    triplets.add(obj);
                }

                case 113 -> {
                    EndSegment obj = AfplibFactory.INSTANCE.createEndSegment();
                    obj.setTripletId(id);
                    obj.setTripletNumber(number++);
                    obj.setTripletLength(length);
                    obj.setFileOffset(pos);
                    triplets.add(obj);
                }

                case 140 -> {
                    BeginTile obj = AfplibFactory.INSTANCE.createBeginTile();
                    obj.setTripletId(id);
                    obj.setTripletNumber(number++);
                    obj.setTripletLength(length);
                    obj.setFileOffset(pos);
                    triplets.add(obj);
                }

                case 141 -> {
                    EndTile obj = AfplibFactory.INSTANCE.createEndTile();
                    obj.setTripletId(id);
                    obj.setTripletNumber(number++);
                    obj.setTripletLength(length);
                    obj.setFileOffset(pos);
                    triplets.add(obj);
                }

                case 142 -> {
                    BeginTransparencyMask obj =
                            AfplibFactory.INSTANCE.createBeginTransparencyMask();
                    obj.setTripletId(id);
                    obj.setTripletNumber(number++);
                    obj.setTripletLength(length);
                    obj.setFileOffset(pos);
                    triplets.add(obj);
                }

                case 143 -> {
                    EndTransparencyMask obj = AfplibFactory.INSTANCE.createEndTransparencyMask();
                    obj.setTripletId(id);
                    obj.setTripletNumber(number++);
                    obj.setTripletLength(length);
                    obj.setFileOffset(pos);
                    triplets.add(obj);
                }

                case 145 -> {
                    BeginImage obj = AfplibFactory.INSTANCE.createBeginImage();
                    obj.setTripletId(id);
                    obj.setTripletNumber(number++);
                    obj.setTripletLength(length);
                    obj.setFileOffset(pos);
                    if (pos + 2 <= stop) obj.setOBJTYPE(Data.toUnsigned(buffer, pos + 2, pos + 2));

                    triplets.add(obj);
                }

                case 147 -> {
                    EndImage obj = AfplibFactory.INSTANCE.createEndImage();
                    obj.setTripletId(id);
                    obj.setTripletNumber(number++);
                    obj.setTripletLength(length);
                    obj.setFileOffset(pos);
                    triplets.add(obj);
                }

                case 148 -> {
                    ImageSize obj = AfplibFactory.INSTANCE.createImageSize();
                    obj.setTripletId(id);
                    obj.setTripletNumber(number++);
                    obj.setTripletLength(length);
                    obj.setFileOffset(pos);
                    if (pos + 2 <= stop) obj.setUNITBASE(Data.toUnsigned(buffer, pos + 2, pos + 2));
                    if (pos + 4 <= stop) obj.setHRESOL(Data.toUnsigned(buffer, pos + 3, pos + 4));
                    if (pos + 6 <= stop) obj.setVRESOL(Data.toUnsigned(buffer, pos + 5, pos + 6));
                    if (pos + 8 <= stop) obj.setHSIZE(Data.toUnsigned(buffer, pos + 7, pos + 8));
                    if (pos + 10 <= stop) obj.setVSIZE(Data.toUnsigned(buffer, pos + 9, pos + 10));

                    triplets.add(obj);
                }

                case 149 -> {
                    ImageEncoding obj = AfplibFactory.INSTANCE.createImageEncoding();
                    obj.setTripletId(id);
                    obj.setTripletNumber(number++);
                    obj.setTripletLength(length);
                    obj.setFileOffset(pos);
                    if (pos + 2 <= stop) obj.setCOMPRID(Data.toUnsigned(buffer, pos + 2, pos + 2));
                    if (pos + 3 <= stop) obj.setRECID(Data.toUnsigned(buffer, pos + 3, pos + 3));
                    if (stop >= pos + 4) {
                        obj.setBITORDR(Data.toUnsigned(buffer, pos + 4, pos + 4));
                    }

                    triplets.add(obj);
                }

                case 150 -> {
                    IDESize obj = AfplibFactory.INSTANCE.createIDESize();
                    obj.setTripletId(id);
                    obj.setTripletNumber(number++);
                    obj.setTripletLength(length);
                    obj.setFileOffset(pos);
                    if (pos + 2 <= stop) obj.setIDESZ(Data.toUnsigned(buffer, pos + 2, pos + 2));

                    triplets.add(obj);
                }

                case 151 -> {
                    ImageLUTID obj = AfplibFactory.INSTANCE.createImageLUTID();
                    obj.setTripletId(id);
                    obj.setTripletNumber(number++);
                    obj.setTripletLength(length);
                    obj.setFileOffset(pos);
                    if (pos + 2 <= stop) obj.setLUTID(Data.toUnsigned(buffer, pos + 2, pos + 2));

                    triplets.add(obj);
                }

                case 152 -> {
                    BandImage obj = AfplibFactory.INSTANCE.createBandImage();
                    obj.setTripletId(id);
                    obj.setTripletNumber(number++);
                    obj.setTripletLength(length);
                    obj.setFileOffset(pos);
                    if (stop >= pos + 3) {
                        BandImageRG(obj.getRg(), buffer, pos + 3, stop, 1);
                    }

                    if (pos + 2 <= stop) obj.setBCOUNT(Data.toUnsigned(buffer, pos + 2, pos + 2));

                    triplets.add(obj);
                }

                case 155 -> {
                    IDEStructure obj = AfplibFactory.INSTANCE.createIDEStructure();
                    obj.setTripletId(id);
                    obj.setTripletNumber(number++);
                    obj.setTripletLength(length);
                    obj.setFileOffset(pos);
                    if (pos + 2 <= stop) obj.setFLAGS(Data.toUnsigned(buffer, pos + 2, pos + 2));
                    if (pos + 3 <= stop) obj.setFORMAT(Data.toUnsigned(buffer, pos + 3, pos + 3));
                    if (pos + 7 <= stop) obj.setSIZE1(Data.toUnsigned(buffer, pos + 7, pos + 7));
                    if (stop >= pos + 8) {
                        obj.setSIZE2(Data.toUnsigned(buffer, pos + 8, pos + 8));
                    }

                    if (stop >= pos + 9) {
                        obj.setSIZE3(Data.toUnsigned(buffer, pos + 9, pos + 9));
                    }

                    if (stop >= pos + 10) {
                        obj.setSIZE4(Data.toUnsigned(buffer, pos + 10, pos + 10));
                    }

                    triplets.add(obj);
                }

                case 159 -> {
                    ExternalAlgorithm obj = AfplibFactory.INSTANCE.createExternalAlgorithm();
                    obj.setTripletId(id);
                    obj.setTripletNumber(number++);
                    obj.setTripletLength(length);
                    obj.setFileOffset(pos);
                    if (stop >= pos + 4) {
                        ExternalAlgorithmRG(obj.getRg(), buffer, pos + 4, stop, 3);
                    }

                    if (pos + 2 <= stop) obj.setALGTYPE(Data.toUnsigned(buffer, pos + 2, pos + 2));

                    triplets.add(obj);
                }

                case 181 -> {
                    TilePosition obj = AfplibFactory.INSTANCE.createTilePosition();
                    obj.setTripletId(id);
                    obj.setTripletNumber(number++);
                    obj.setTripletLength(length);
                    obj.setFileOffset(pos);
                    if (pos + 5 <= stop) obj.setXOFFSET(Data.toUnsigned(buffer, pos + 2, pos + 5));
                    if (pos + 9 <= stop) obj.setYOFFSET(Data.toUnsigned(buffer, pos + 6, pos + 9));

                    triplets.add(obj);
                }

                case 182 -> {
                    TileSize obj = AfplibFactory.INSTANCE.createTileSize();
                    obj.setTripletId(id);
                    obj.setTripletNumber(number++);
                    obj.setTripletLength(length);
                    obj.setFileOffset(pos);
                    if (pos + 5 <= stop) obj.setTHSIZE(Data.toUnsigned(buffer, pos + 2, pos + 5));
                    if (pos + 9 <= stop) obj.setTVSIZE(Data.toUnsigned(buffer, pos + 6, pos + 9));
                    if (stop >= pos + 10) {
                        obj.setRELRES(Data.toUnsigned(buffer, pos + 10, pos + 10));
                    }

                    triplets.add(obj);
                }

                case 183 -> {
                    TileSetColor obj = AfplibFactory.INSTANCE.createTileSetColor();
                    obj.setTripletId(id);
                    obj.setTripletNumber(number++);
                    obj.setTripletLength(length);
                    obj.setFileOffset(pos);
                    if (pos + 2 <= stop) obj.setCSPACE(Data.toUnsigned(buffer, pos + 2, pos + 2));
                    if (pos + 5 <= stop) obj.setRESERVED(Data.toUnsigned(buffer, pos + 3, pos + 5));
                    if (pos + 6 <= stop) obj.setSIZE1(Data.toUnsigned(buffer, pos + 6, pos + 6));
                    if (pos + 7 <= stop) obj.setSIZE2(Data.toUnsigned(buffer, pos + 7, pos + 7));
                    if (pos + 8 <= stop) obj.setSIZE3(Data.toUnsigned(buffer, pos + 8, pos + 8));
                    if (pos + 9 <= stop) obj.setSIZE4(Data.toUnsigned(buffer, pos + 9, pos + 9));
                    if (pos + 11 <= stop) obj.setCVAL1(Data.toUnsigned(buffer, pos + 10, pos + 11));
                    if (pos + 13 <= stop) obj.setCVAL2(Data.toUnsigned(buffer, pos + 12, pos + 13));
                    if (pos + 15 <= stop) obj.setCVAL3(Data.toUnsigned(buffer, pos + 14, pos + 15));
                    if (pos + 17 <= stop) obj.setCVAL4(Data.toUnsigned(buffer, pos + 16, pos + 17));

                    triplets.add(obj);
                }

                case 246 -> {
                    SetBiLevelImageColor obj = AfplibFactory.INSTANCE.createSetBiLevelImageColor();
                    obj.setTripletId(id);
                    obj.setTripletNumber(number++);
                    obj.setTripletLength(length);
                    obj.setFileOffset(pos);
                    if (pos + 2 <= stop) obj.setAREA(Data.toUnsigned(buffer, pos + 2, pos + 2));
                    if (stop >= pos + 3)
                        obj.setReserved(Arrays.copyOfRange(buffer, pos + 3, stop + 1));

                    if (pos + 5 <= stop) obj.setNAMECOLR(Data.toUnsigned(buffer, pos + 4, pos + 5));

                    triplets.add(obj);
                }

                case 247 -> {
                    IOCAFunctionSetIdentification obj =
                            AfplibFactory.INSTANCE.createIOCAFunctionSetIdentification();
                    obj.setTripletId(id);
                    obj.setTripletNumber(number++);
                    obj.setTripletLength(length);
                    obj.setFileOffset(pos);
                    if (pos + 2 <= stop) obj.setCATEGORY(Data.toUnsigned(buffer, pos + 2, pos + 2));
                    if (pos + 3 <= stop) obj.setFCNSET(Data.toUnsigned(buffer, pos + 3, pos + 3));

                    triplets.add(obj);
                }

                case 65170 -> {
                    ImageData obj = AfplibFactory.INSTANCE.createImageData();
                    obj.setTripletId(id);
                    obj.setTripletNumber(number++);
                    obj.setTripletLength(length);
                    obj.setFileOffset(pos);
                    if (stop >= pos + 4) obj.setDATA(Arrays.copyOfRange(buffer, pos + 4, stop + 1));

                    triplets.add(obj);
                }

                case 65180 -> {
                    BandImageData obj = AfplibFactory.INSTANCE.createBandImageData();
                    obj.setTripletId(id);
                    obj.setTripletNumber(number++);
                    obj.setTripletLength(length);
                    obj.setFileOffset(pos);
                    if (pos + 4 <= stop) obj.setBANDNUM(Data.toUnsigned(buffer, pos + 4, pos + 4));
                    if (pos + 6 <= stop) obj.setRESERVED(Data.toUnsigned(buffer, pos + 5, pos + 6));
                    if (stop >= pos + 7) {
                        obj.setDATA(Arrays.copyOfRange(buffer, pos + 7, stop + 1));
                    }

                    triplets.add(obj);
                }

                case 65208 -> {
                    IncludeTile obj = AfplibFactory.INSTANCE.createIncludeTile();
                    obj.setTripletId(id);
                    obj.setTripletNumber(number++);
                    obj.setTripletLength(length);
                    obj.setFileOffset(pos);
                    if (pos + 7 <= stop) obj.setTIRID(Data.toUnsigned(buffer, pos + 4, pos + 7));

                    triplets.add(obj);
                }

                case 65230 -> {
                    ImageSubsampling obj = AfplibFactory.INSTANCE.createImageSubsampling();
                    obj.setTripletId(id);
                    obj.setTripletNumber(number++);
                    obj.setTripletLength(length);
                    obj.setFileOffset(pos);
                    if (stop >= pos + 4) {
                        sdf(obj.getSdfs(), buffer, pos + 4, stop);
                    }

                    triplets.add(obj);
                }

                case 1 -> {
                    SamplingRatios obj = AfplibFactory.INSTANCE.createSamplingRatios();
                    obj.setTripletId(id);
                    obj.setTripletNumber(number++);
                    obj.setTripletLength(length);
                    obj.setFileOffset(pos);
                    if (stop >= pos + 2) {
                        SamplingRatiosRG(obj.getRg(), buffer, pos + 2, stop, 2);
                    }

                    triplets.add(obj);
                }

                case 65211 -> {
                    TileTOC obj = AfplibFactory.INSTANCE.createTileTOC();
                    obj.setTripletId(id);
                    obj.setTripletNumber(number++);
                    obj.setTripletLength(length);
                    obj.setFileOffset(pos);
                    if (stop >= pos + 6) {
                        TileTOCRG(obj.getRg(), buffer, pos + 6, stop, 26);
                    }

                    if (pos + 5 <= stop) obj.setReserved(Data.toUnsigned(buffer, pos + 4, pos + 5));

                    triplets.add(obj);
                }
            }
            pos += length;
        }
    }

    void cmd(List<Triplet> triplets, byte[] buffer, int start, int bufstop) {
        int pos = start;
        int number = 0;
        while (pos <= bufstop) {
            int id = Data.toUnsigned(buffer, pos, pos);
            int length;
            if (0x0 == id) {
                length = 1;
            } else if ((id & 0x88) == 0x08) {
                length = 2;
            } else if (id == 0xfe) {
                // unsupported
                break;
            } else {
                if (pos == bufstop) break;
                length = Data.toUnsigned(buffer, pos + 1, pos + 1) + 2;
            }
            int stop = pos + length - 1;
            if (stop > bufstop) break;
            switch (id) {
                case 112 -> {
                    BeginSegmentCommand obj = AfplibFactory.INSTANCE.createBeginSegmentCommand();
                    obj.setTripletId(id);
                    obj.setTripletNumber(number++);
                    obj.setTripletLength(length);
                    obj.setFileOffset(pos);
                    if (pos + 1 <= stop) obj.setLENGTH(Data.toUnsigned(buffer, pos + 1, pos + 1));
                    if (pos + 5 <= stop) obj.setNAME(Data.toUnsigned(buffer, pos + 2, pos + 5));
                    if (pos + 6 <= stop) obj.setFLAG1(Data.toUnsigned(buffer, pos + 6, pos + 6));
                    if (pos + 7 <= stop) obj.setFLAG2(Data.toUnsigned(buffer, pos + 7, pos + 7));
                    if (pos + 9 <= stop) obj.setSEGL(Data.toUnsigned(buffer, pos + 8, pos + 9));
                    if (pos + 13 <= stop) obj.setPSNAME(new String(buffer, pos + 10, 4, charset));

                    triplets.add(obj);
                }

                case 113 -> {
                    EndSegmentCommand obj = AfplibFactory.INSTANCE.createEndSegmentCommand();
                    obj.setTripletId(id);
                    obj.setTripletNumber(number++);
                    obj.setTripletLength(length);
                    obj.setFileOffset(pos);
                    triplets.add(obj);
                }

                case 104 -> {
                    GBAR obj = AfplibFactory.INSTANCE.createGBAR();
                    obj.setTripletId(id);
                    obj.setTripletNumber(number++);
                    obj.setTripletLength(length);
                    obj.setFileOffset(pos);
                    if (pos + 1 <= stop) obj.setFLAGS(Data.toUnsigned(buffer, pos + 1, pos + 1));

                    triplets.add(obj);
                }

                case 209 -> {
                    GBIMG obj = AfplibFactory.INSTANCE.createGBIMG();
                    obj.setTripletId(id);
                    obj.setTripletNumber(number++);
                    obj.setTripletLength(length);
                    obj.setFileOffset(pos);
                    if (pos + 3 <= stop) obj.setXPOS(Data.toSigned(buffer, pos + 2, pos + 3));
                    if (pos + 5 <= stop) obj.setYPOS(Data.toSigned(buffer, pos + 4, pos + 5));
                    if (pos + 6 <= stop) obj.setFORMAT(Data.toUnsigned(buffer, pos + 6, pos + 6));
                    if (pos + 7 <= stop) obj.setRES(Data.toUnsigned(buffer, pos + 7, pos + 7));
                    if (pos + 9 <= stop) obj.setWIDTH(Data.toUnsigned(buffer, pos + 8, pos + 9));
                    if (pos + 11 <= stop)
                        obj.setHEIGHT(Data.toUnsigned(buffer, pos + 10, pos + 11));

                    triplets.add(obj);
                }

                case 145 -> {
                    GCBIMG obj = AfplibFactory.INSTANCE.createGCBIMG();
                    obj.setTripletId(id);
                    obj.setTripletNumber(number++);
                    obj.setTripletLength(length);
                    obj.setFileOffset(pos);
                    if (pos + 2 <= stop) obj.setFORMAT(Data.toUnsigned(buffer, pos + 2, pos + 2));
                    if (pos + 3 <= stop) obj.setRES(Data.toUnsigned(buffer, pos + 3, pos + 3));
                    if (pos + 5 <= stop) obj.setWIDTH(Data.toUnsigned(buffer, pos + 4, pos + 5));
                    if (pos + 7 <= stop) obj.setHEIGHT(Data.toUnsigned(buffer, pos + 6, pos + 7));

                    triplets.add(obj);
                }

                case 192 -> {
                    GBOX obj = AfplibFactory.INSTANCE.createGBOX();
                    obj.setTripletId(id);
                    obj.setTripletNumber(number++);
                    obj.setTripletLength(length);
                    obj.setFileOffset(pos);
                    if (pos + 3 <= stop) obj.setRES(Data.toUnsigned(buffer, pos + 2, pos + 3));
                    if (pos + 5 <= stop) obj.setXPOS0(Data.toSigned(buffer, pos + 4, pos + 5));
                    if (pos + 7 <= stop) obj.setYPOS0(Data.toSigned(buffer, pos + 6, pos + 7));
                    if (pos + 9 <= stop) obj.setXPOS1(Data.toSigned(buffer, pos + 8, pos + 9));
                    if (pos + 11 <= stop) obj.setYPOS1(Data.toSigned(buffer, pos + 10, pos + 11));
                    if (stop >= pos + 13) {
                        obj.setHAXIS(Data.toUnsigned(buffer, pos + 12, pos + 13));
                    }

                    if (stop >= pos + 15) {
                        obj.setVAXIS(Data.toUnsigned(buffer, pos + 14, pos + 15));
                    }

                    triplets.add(obj);
                }

                case 128 -> {
                    GCBOX obj = AfplibFactory.INSTANCE.createGCBOX();
                    obj.setTripletId(id);
                    obj.setTripletNumber(number++);
                    obj.setTripletLength(length);
                    obj.setFileOffset(pos);
                    if (pos + 3 <= stop) obj.setRES(Data.toUnsigned(buffer, pos + 2, pos + 3));
                    if (pos + 5 <= stop) obj.setXPOS1(Data.toSigned(buffer, pos + 4, pos + 5));
                    if (pos + 7 <= stop) obj.setYPOS1(Data.toSigned(buffer, pos + 6, pos + 7));
                    if (stop >= pos + 9) {
                        obj.setHAXIS(Data.toUnsigned(buffer, pos + 8, pos + 9));
                    }

                    if (stop >= pos + 11) {
                        obj.setVAXIS(Data.toUnsigned(buffer, pos + 10, pos + 11));
                    }

                    triplets.add(obj);
                }

                case 195 -> {
                    GCHST obj = AfplibFactory.INSTANCE.createGCHST();
                    obj.setTripletId(id);
                    obj.setTripletNumber(number++);
                    obj.setTripletLength(length);
                    obj.setFileOffset(pos);
                    if (pos + 3 <= stop) obj.setXPOS(Data.toSigned(buffer, pos + 2, pos + 3));
                    if (pos + 5 <= stop) obj.setYPOS(Data.toSigned(buffer, pos + 4, pos + 5));
                    if (stop >= pos + 6)
                        obj.setCP(new String(buffer, pos + 6, stop - pos - 6 + 1, charset));

                    triplets.add(obj);
                }

                case 131 -> {
                    GCCHST obj = AfplibFactory.INSTANCE.createGCCHST();
                    obj.setTripletId(id);
                    obj.setTripletNumber(number++);
                    obj.setTripletLength(length);
                    obj.setFileOffset(pos);
                    if (stop >= pos + 2)
                        obj.setCP(new String(buffer, pos + 2, stop - pos - 2 + 1, charset));

                    triplets.add(obj);
                }

                case 1 -> {
                    GCOMT obj = AfplibFactory.INSTANCE.createGCOMT();
                    obj.setTripletId(id);
                    obj.setTripletNumber(number++);
                    obj.setTripletLength(length);
                    obj.setFileOffset(pos);
                    if (stop >= pos + 2) {
                        obj.setDATA(Arrays.copyOfRange(buffer, pos + 2, stop + 1));
                    }

                    triplets.add(obj);
                }

                case 96 -> {
                    GEAR obj = AfplibFactory.INSTANCE.createGEAR();
                    obj.setTripletId(id);
                    obj.setTripletNumber(number++);
                    obj.setTripletLength(length);
                    obj.setFileOffset(pos);
                    if (stop >= pos + 2) {
                        obj.setDATA(Arrays.copyOfRange(buffer, pos + 2, stop + 1));
                    }

                    triplets.add(obj);
                }

                case 147 -> {
                    GEIMG obj = AfplibFactory.INSTANCE.createGEIMG();
                    obj.setTripletId(id);
                    obj.setTripletNumber(number++);
                    obj.setTripletLength(length);
                    obj.setFileOffset(pos);
                    if (stop >= pos + 2) {
                        obj.setDATA(Arrays.copyOfRange(buffer, pos + 2, stop + 1));
                    }

                    triplets.add(obj);
                }

                case 62 -> {
                    GEPROL obj = AfplibFactory.INSTANCE.createGEPROL();
                    obj.setTripletId(id);
                    obj.setTripletNumber(number++);
                    obj.setTripletLength(length);
                    obj.setFileOffset(pos);
                    if (pos + 1 <= stop) obj.setRES(Data.toUnsigned(buffer, pos + 1, pos + 1));

                    triplets.add(obj);
                }

                case 197 -> {
                    GFLT obj = AfplibFactory.INSTANCE.createGFLT();
                    obj.setTripletId(id);
                    obj.setTripletNumber(number++);
                    obj.setTripletLength(length);
                    obj.setFileOffset(pos);
                    if (stop >= pos + 2) {
                        GFLTRG(obj.getRg(), buffer, pos + 2, stop, 4);
                    }

                    triplets.add(obj);
                }

                case 133 -> {
                    GCFLT obj = AfplibFactory.INSTANCE.createGCFLT();
                    obj.setTripletId(id);
                    obj.setTripletNumber(number++);
                    obj.setTripletLength(length);
                    obj.setFileOffset(pos);
                    if (stop >= pos + 2) {
                        GCFLTRG(obj.getRg(), buffer, pos + 2, stop, 4);
                    }

                    triplets.add(obj);
                }

                case 199 -> {
                    GFARC obj = AfplibFactory.INSTANCE.createGFARC();
                    obj.setTripletId(id);
                    obj.setTripletNumber(number++);
                    obj.setTripletLength(length);
                    obj.setFileOffset(pos);
                    if (pos + 3 <= stop) obj.setXPOS(Data.toSigned(buffer, pos + 2, pos + 3));
                    if (pos + 5 <= stop) obj.setYPOS(Data.toSigned(buffer, pos + 4, pos + 5));
                    if (pos + 6 <= stop) obj.setMH(Data.toUnsigned(buffer, pos + 6, pos + 6));
                    if (pos + 7 <= stop) obj.setMFR(Data.toUnsigned(buffer, pos + 7, pos + 7));

                    triplets.add(obj);
                }

                case 135 -> {
                    GCFARC obj = AfplibFactory.INSTANCE.createGCFARC();
                    obj.setTripletId(id);
                    obj.setTripletNumber(number++);
                    obj.setTripletLength(length);
                    obj.setFileOffset(pos);
                    if (pos + 2 <= stop) obj.setMH(Data.toUnsigned(buffer, pos + 2, pos + 2));
                    if (pos + 3 <= stop) obj.setMFR(Data.toUnsigned(buffer, pos + 3, pos + 3));

                    triplets.add(obj);
                }

                case 146 -> {
                    GIMD obj = AfplibFactory.INSTANCE.createGIMD();
                    obj.setTripletId(id);
                    obj.setTripletNumber(number++);
                    obj.setTripletLength(length);
                    obj.setFileOffset(pos);
                    if (stop >= pos + 2) obj.setDATA(Arrays.copyOfRange(buffer, pos + 2, stop + 1));

                    triplets.add(obj);
                }

                case 193 -> {
                    GLINE obj = AfplibFactory.INSTANCE.createGLINE();
                    obj.setTripletId(id);
                    obj.setTripletNumber(number++);
                    obj.setTripletLength(length);
                    obj.setFileOffset(pos);
                    if (stop >= pos + 2) {
                        GLINERG(obj.getRg(), buffer, pos + 2, stop, 4);
                    }

                    triplets.add(obj);
                }

                case 129 -> {
                    GCLINE obj = AfplibFactory.INSTANCE.createGCLINE();
                    obj.setTripletId(id);
                    obj.setTripletNumber(number++);
                    obj.setTripletLength(length);
                    obj.setFileOffset(pos);
                    if (stop >= pos + 2) {
                        GCLINERG(obj.getRg(), buffer, pos + 2, stop, 4);
                    }

                    triplets.add(obj);
                }

                case 194 -> {
                    GMRK obj = AfplibFactory.INSTANCE.createGMRK();
                    obj.setTripletId(id);
                    obj.setTripletNumber(number++);
                    obj.setTripletLength(length);
                    obj.setFileOffset(pos);
                    if (stop >= pos + 2) {
                        GMRKRG(obj.getRg(), buffer, pos + 2, stop, 4);
                    }

                    triplets.add(obj);
                }

                case 130 -> {
                    GCMRK obj = AfplibFactory.INSTANCE.createGCMRK();
                    obj.setTripletId(id);
                    obj.setTripletNumber(number++);
                    obj.setTripletLength(length);
                    obj.setFileOffset(pos);
                    if (stop >= pos + 2) {
                        GCMRKRG(obj.getRg(), buffer, pos + 2, stop, 4);
                    }

                    triplets.add(obj);
                }

                case 0 -> {
                    GNOP1 obj = AfplibFactory.INSTANCE.createGNOP1();
                    obj.setTripletId(id);
                    obj.setTripletNumber(number++);
                    obj.setTripletLength(length);
                    obj.setFileOffset(pos);
                    triplets.add(obj);
                }

                case 227 -> {
                    GPARC obj = AfplibFactory.INSTANCE.createGPARC();
                    obj.setTripletId(id);
                    obj.setTripletNumber(number++);
                    obj.setTripletLength(length);
                    obj.setFileOffset(pos);
                    if (pos + 3 <= stop) obj.setXPOS(Data.toSigned(buffer, pos + 2, pos + 3));
                    if (pos + 5 <= stop) obj.setYPOS(Data.toSigned(buffer, pos + 4, pos + 5));
                    if (pos + 7 <= stop) obj.setXCENT(Data.toSigned(buffer, pos + 6, pos + 7));
                    if (pos + 9 <= stop) obj.setYCENT(Data.toSigned(buffer, pos + 8, pos + 9));
                    if (pos + 10 <= stop) obj.setMH(Data.toUnsigned(buffer, pos + 10, pos + 10));
                    if (pos + 11 <= stop) obj.setMFR(Data.toUnsigned(buffer, pos + 11, pos + 11));
                    if (pos + 15 <= stop) obj.setSTART(Data.toSigned(buffer, pos + 12, pos + 15));
                    if (pos + 19 <= stop) obj.setSWEEP(Data.toSigned(buffer, pos + 16, pos + 19));

                    triplets.add(obj);
                }

                case 163 -> {
                    GCPARC obj = AfplibFactory.INSTANCE.createGCPARC();
                    obj.setTripletId(id);
                    obj.setTripletNumber(number++);
                    obj.setTripletLength(length);
                    obj.setFileOffset(pos);
                    if (pos + 3 <= stop) obj.setXCENT(Data.toSigned(buffer, pos + 2, pos + 3));
                    if (pos + 5 <= stop) obj.setYCENT(Data.toSigned(buffer, pos + 4, pos + 5));
                    if (pos + 6 <= stop) obj.setMH(Data.toUnsigned(buffer, pos + 6, pos + 6));
                    if (pos + 7 <= stop) obj.setMFR(Data.toUnsigned(buffer, pos + 7, pos + 7));
                    if (pos + 11 <= stop) obj.setSTART(Data.toSigned(buffer, pos + 8, pos + 11));
                    if (pos + 15 <= stop) obj.setSWEEP(Data.toSigned(buffer, pos + 12, pos + 15));

                    triplets.add(obj);
                }

                case 225 -> {
                    GRLINE obj = AfplibFactory.INSTANCE.createGRLINE();
                    obj.setTripletId(id);
                    obj.setTripletNumber(number++);
                    obj.setTripletLength(length);
                    obj.setFileOffset(pos);
                    if (stop >= pos + 6) {
                        GRLINERG(obj.getRg(), buffer, pos + 6, stop, 2);
                    }

                    if (pos + 3 <= stop) obj.setXPOS(Data.toSigned(buffer, pos + 2, pos + 3));
                    if (pos + 5 <= stop) obj.setYPOS(Data.toSigned(buffer, pos + 4, pos + 5));

                    triplets.add(obj);
                }

                case 161 -> {
                    GCRLINE obj = AfplibFactory.INSTANCE.createGCRLINE();
                    obj.setTripletId(id);
                    obj.setTripletNumber(number++);
                    obj.setTripletLength(length);
                    obj.setFileOffset(pos);
                    if (stop >= pos + 2) {
                        GCRLINERG(obj.getRg(), buffer, pos + 2, stop, 2);
                    }

                    triplets.add(obj);
                }

                case 4 -> {
                    GSGCH obj = AfplibFactory.INSTANCE.createGSGCH();
                    obj.setTripletId(id);
                    obj.setTripletNumber(number++);
                    obj.setTripletLength(length);
                    obj.setFileOffset(pos);
                    triplets.add(obj);
                }

                case 34 -> {
                    GSAP obj = AfplibFactory.INSTANCE.createGSAP();
                    obj.setTripletId(id);
                    obj.setTripletNumber(number++);
                    obj.setTripletLength(length);
                    obj.setFileOffset(pos);
                    if (pos + 3 <= stop) obj.setP(Data.toSigned(buffer, pos + 2, pos + 3));
                    if (pos + 5 <= stop) obj.setQ(Data.toSigned(buffer, pos + 4, pos + 5));
                    if (pos + 7 <= stop) obj.setR(Data.toSigned(buffer, pos + 6, pos + 7));
                    if (pos + 9 <= stop) obj.setS(Data.toSigned(buffer, pos + 8, pos + 9));

                    triplets.add(obj);
                }

                case 13 -> {
                    GSBMX obj = AfplibFactory.INSTANCE.createGSBMX();
                    obj.setTripletId(id);
                    obj.setTripletNumber(number++);
                    obj.setTripletLength(length);
                    obj.setFileOffset(pos);
                    if (pos + 1 <= stop) obj.setMODE(Data.toUnsigned(buffer, pos + 1, pos + 1));

                    triplets.add(obj);
                }

                case 52 -> {
                    GSCA obj = AfplibFactory.INSTANCE.createGSCA();
                    obj.setTripletId(id);
                    obj.setTripletNumber(number++);
                    obj.setTripletLength(length);
                    obj.setFileOffset(pos);
                    if (pos + 3 <= stop) obj.setXPOS(Data.toSigned(buffer, pos + 2, pos + 3));
                    if (pos + 5 <= stop) obj.setYPOS(Data.toSigned(buffer, pos + 4, pos + 5));

                    triplets.add(obj);
                }

                case 51 -> {
                    GSCC obj = AfplibFactory.INSTANCE.createGSCC();
                    obj.setTripletId(id);
                    obj.setTripletNumber(number++);
                    obj.setTripletLength(length);
                    obj.setFileOffset(pos);
                    if (pos + 3 <= stop) obj.setCELLWI(Data.toSigned(buffer, pos + 2, pos + 3));
                    if (pos + 5 <= stop) obj.setCELLHI(Data.toSigned(buffer, pos + 4, pos + 5));
                    if (stop >= pos + 7) {
                        obj.setCELLWFR(Data.toUnsigned(buffer, pos + 6, pos + 7));
                    }

                    if (stop >= pos + 9) {
                        obj.setCELLHFR(Data.toUnsigned(buffer, pos + 8, pos + 9));
                    }

                    triplets.add(obj);
                }

                case 58 -> {
                    GSCD obj = AfplibFactory.INSTANCE.createGSCD();
                    obj.setTripletId(id);
                    obj.setTripletNumber(number++);
                    obj.setTripletLength(length);
                    obj.setFileOffset(pos);
                    if (pos + 1 <= stop)
                        obj.setDIRECTION(Data.toUnsigned(buffer, pos + 1, pos + 1));

                    triplets.add(obj);
                }

                case 57 -> {
                    GSCR obj = AfplibFactory.INSTANCE.createGSCR();
                    obj.setTripletId(id);
                    obj.setTripletNumber(number++);
                    obj.setTripletLength(length);
                    obj.setFileOffset(pos);
                    if (pos + 1 <= stop) obj.setPREC(Data.toUnsigned(buffer, pos + 1, pos + 1));

                    triplets.add(obj);
                }

                case 56 -> {
                    GSCS obj = AfplibFactory.INSTANCE.createGSCS();
                    obj.setTripletId(id);
                    obj.setTripletNumber(number++);
                    obj.setTripletLength(length);
                    obj.setFileOffset(pos);
                    if (pos + 1 <= stop) obj.setLCID(Data.toUnsigned(buffer, pos + 1, pos + 1));

                    triplets.add(obj);
                }

                case 53 -> {
                    GSCH obj = AfplibFactory.INSTANCE.createGSCH();
                    obj.setTripletId(id);
                    obj.setTripletNumber(number++);
                    obj.setTripletLength(length);
                    obj.setFileOffset(pos);
                    if (pos + 3 <= stop) obj.setHX(Data.toSigned(buffer, pos + 2, pos + 3));
                    if (pos + 5 <= stop) obj.setHY(Data.toSigned(buffer, pos + 4, pos + 5));

                    triplets.add(obj);
                }

                case 10 -> {
                    GSCOL obj = AfplibFactory.INSTANCE.createGSCOL();
                    obj.setTripletId(id);
                    obj.setTripletNumber(number++);
                    obj.setTripletLength(length);
                    obj.setFileOffset(pos);
                    if (pos + 1 <= stop) obj.setCOL(Data.toUnsigned(buffer, pos + 1, pos + 1));

                    triplets.add(obj);
                }

                case 33 -> {
                    GSCP obj = AfplibFactory.INSTANCE.createGSCP();
                    obj.setTripletId(id);
                    obj.setTripletNumber(number++);
                    obj.setTripletLength(length);
                    obj.setFileOffset(pos);
                    if (pos + 3 <= stop) obj.setXPOS(Data.toSigned(buffer, pos + 2, pos + 3));
                    if (pos + 5 <= stop) obj.setYPOS(Data.toSigned(buffer, pos + 4, pos + 5));

                    triplets.add(obj);
                }

                case 38 -> {
                    GSECOL obj = AfplibFactory.INSTANCE.createGSECOL();
                    obj.setTripletId(id);
                    obj.setTripletNumber(number++);
                    obj.setTripletLength(length);
                    obj.setFileOffset(pos);
                    if (pos + 3 <= stop) obj.setCOLOR(Data.toUnsigned(buffer, pos + 2, pos + 3));

                    triplets.add(obj);
                }

                case 17 -> {
                    GSFLW obj = AfplibFactory.INSTANCE.createGSFLW();
                    obj.setTripletId(id);
                    obj.setTripletNumber(number++);
                    obj.setTripletLength(length);
                    obj.setFileOffset(pos);
                    if (pos + 2 <= stop) obj.setMH(Data.toUnsigned(buffer, pos + 2, pos + 2));
                    if (pos + 3 <= stop) obj.setMFR(Data.toUnsigned(buffer, pos + 3, pos + 3));

                    triplets.add(obj);
                }

                case 24 -> {
                    GSLT obj = AfplibFactory.INSTANCE.createGSLT();
                    obj.setTripletId(id);
                    obj.setTripletNumber(number++);
                    obj.setTripletLength(length);
                    obj.setFileOffset(pos);
                    if (pos + 1 <= stop) obj.setLINETYPE(Data.toUnsigned(buffer, pos + 1, pos + 1));

                    triplets.add(obj);
                }

                case 25 -> {
                    GSLW obj = AfplibFactory.INSTANCE.createGSLW();
                    obj.setTripletId(id);
                    obj.setTripletNumber(number++);
                    obj.setTripletLength(length);
                    obj.setFileOffset(pos);
                    if (pos + 1 <= stop) obj.setMH(Data.toUnsigned(buffer, pos + 1, pos + 1));

                    triplets.add(obj);
                }

                case 55 -> {
                    GSMC obj = AfplibFactory.INSTANCE.createGSMC();
                    obj.setTripletId(id);
                    obj.setTripletNumber(number++);
                    obj.setTripletLength(length);
                    obj.setFileOffset(pos);
                    if (pos + 3 <= stop) obj.setCELLWI(Data.toSigned(buffer, pos + 2, pos + 3));
                    if (pos + 5 <= stop) obj.setCELLHI(Data.toSigned(buffer, pos + 4, pos + 5));

                    triplets.add(obj);
                }

                case 59 -> {
                    GSMP obj = AfplibFactory.INSTANCE.createGSMP();
                    obj.setTripletId(id);
                    obj.setTripletNumber(number++);
                    obj.setTripletLength(length);
                    obj.setFileOffset(pos);
                    if (pos + 1 <= stop) obj.setPREC(Data.toUnsigned(buffer, pos + 1, pos + 1));

                    triplets.add(obj);
                }

                case 60 -> {
                    GSMS obj = AfplibFactory.INSTANCE.createGSMS();
                    obj.setTripletId(id);
                    obj.setTripletNumber(number++);
                    obj.setTripletLength(length);
                    obj.setFileOffset(pos);
                    if (pos + 1 <= stop) obj.setLCID(Data.toUnsigned(buffer, pos + 1, pos + 1));

                    triplets.add(obj);
                }

                case 41 -> {
                    GSMT obj = AfplibFactory.INSTANCE.createGSMT();
                    obj.setTripletId(id);
                    obj.setTripletNumber(number++);
                    obj.setTripletLength(length);
                    obj.setFileOffset(pos);
                    if (pos + 1 <= stop) obj.setMCPT(Data.toUnsigned(buffer, pos + 1, pos + 1));

                    triplets.add(obj);
                }

                case 12 -> {
                    GSMX obj = AfplibFactory.INSTANCE.createGSMX();
                    obj.setTripletId(id);
                    obj.setTripletNumber(number++);
                    obj.setTripletLength(length);
                    obj.setFileOffset(pos);
                    if (pos + 1 <= stop) obj.setMODE(Data.toUnsigned(buffer, pos + 1, pos + 1));

                    triplets.add(obj);
                }

                case 8 -> {
                    GSPS obj = AfplibFactory.INSTANCE.createGSPS();
                    obj.setTripletId(id);
                    obj.setTripletNumber(number++);
                    obj.setTripletLength(length);
                    obj.setFileOffset(pos);
                    if (pos + 1 <= stop) obj.setLCID(Data.toUnsigned(buffer, pos + 1, pos + 1));

                    triplets.add(obj);
                }

                case 40 -> {
                    GSPT obj = AfplibFactory.INSTANCE.createGSPT();
                    obj.setTripletId(id);
                    obj.setTripletNumber(number++);
                    obj.setTripletLength(length);
                    obj.setFileOffset(pos);
                    if (pos + 1 <= stop) obj.setPATT(Data.toUnsigned(buffer, pos + 1, pos + 1));

                    triplets.add(obj);
                }

                case 178 -> {
                    GSPCOL obj = AfplibFactory.INSTANCE.createGSPCOL();
                    obj.setTripletId(id);
                    obj.setTripletNumber(number++);
                    obj.setTripletLength(length);
                    obj.setFileOffset(pos);
                    if (pos + 2 <= stop) obj.setRES1(Data.toUnsigned(buffer, pos + 2, pos + 2));
                    if (pos + 3 <= stop) obj.setCOLSPCE(Data.toUnsigned(buffer, pos + 3, pos + 3));
                    if (pos + 7 <= stop) obj.setRES2(Data.toUnsigned(buffer, pos + 4, pos + 7));
                    if (pos + 8 <= stop) obj.setCOLSIZE1(Data.toUnsigned(buffer, pos + 8, pos + 8));
                    if (pos + 9 <= stop) obj.setCOLSIZE2(Data.toUnsigned(buffer, pos + 9, pos + 9));
                    if (pos + 10 <= stop)
                        obj.setCOLSIZE3(Data.toUnsigned(buffer, pos + 10, pos + 10));

                    if (pos + 11 <= stop)
                        obj.setCOLSIZE4(Data.toUnsigned(buffer, pos + 11, pos + 11));

                    if (stop >= pos + 12)
                        obj.setCOLVALUE(Arrays.copyOfRange(buffer, pos + 12, stop + 1));

                    triplets.add(obj);
                }

                case 26 -> {
                    GSLE obj = AfplibFactory.INSTANCE.createGSLE();
                    obj.setTripletId(id);
                    obj.setTripletNumber(number++);
                    obj.setTripletLength(length);
                    obj.setFileOffset(pos);
                    if (pos + 1 <= stop) obj.setLINEEND(Data.toUnsigned(buffer, pos + 1, pos + 1));

                    triplets.add(obj);
                }

                case 27 -> {
                    GSLJ obj = AfplibFactory.INSTANCE.createGSLJ();
                    obj.setTripletId(id);
                    obj.setTripletNumber(number++);
                    obj.setTripletLength(length);
                    obj.setFileOffset(pos);
                    if (pos + 1 <= stop) obj.setLINEJOIN(Data.toUnsigned(buffer, pos + 1, pos + 1));

                    triplets.add(obj);
                }

                case 229 -> {
                    GCBEZ obj = AfplibFactory.INSTANCE.createGCBEZ();
                    obj.setTripletId(id);
                    obj.setTripletNumber(number++);
                    obj.setTripletLength(length);
                    obj.setFileOffset(pos);
                    if (stop >= pos + 2) {
                        GCBEZRG(obj.getRg(), buffer, pos + 2, stop, 4);
                    }

                    triplets.add(obj);
                }

                case 165 -> {
                    GCCBEZ obj = AfplibFactory.INSTANCE.createGCCBEZ();
                    obj.setTripletId(id);
                    obj.setTripletNumber(number++);
                    obj.setTripletLength(length);
                    obj.setFileOffset(pos);
                    if (stop >= pos + 2) {
                        GCCBEZRG(obj.getRg(), buffer, pos + 2, stop, 4);
                    }

                    triplets.add(obj);
                }

                case 246 -> {
                    WindowSpecification obj = AfplibFactory.INSTANCE.createWindowSpecification();
                    obj.setTripletId(id);
                    obj.setTripletNumber(number++);
                    obj.setTripletLength(length);
                    obj.setFileOffset(pos);
                    if (pos + 2 <= stop) obj.setFLAGS(Data.toUnsigned(buffer, pos + 2, pos + 2));
                    if (pos + 3 <= stop) obj.setRES3(Data.toUnsigned(buffer, pos + 3, pos + 3));
                    if (pos + 4 <= stop) obj.setCFORMAT(Data.toUnsigned(buffer, pos + 4, pos + 4));
                    if (pos + 5 <= stop) obj.setUBASE(Data.toUnsigned(buffer, pos + 5, pos + 5));
                    if (pos + 7 <= stop) obj.setXRESOL(Data.toUnsigned(buffer, pos + 6, pos + 7));
                    if (pos + 9 <= stop) obj.setYRESOL(Data.toUnsigned(buffer, pos + 8, pos + 9));
                    if (pos + 11 <= stop)
                        obj.setIMGXYRES(Data.toUnsigned(buffer, pos + 10, pos + 11));

                    if (pos + 13 <= stop) obj.setXLWIND(Data.toSigned(buffer, pos + 12, pos + 13));
                    if (pos + 15 <= stop) obj.setXRWIND(Data.toSigned(buffer, pos + 14, pos + 15));
                    if (pos + 17 <= stop) obj.setYBWIND(Data.toSigned(buffer, pos + 16, pos + 17));
                    if (pos + 19 <= stop) obj.setYTWIND(Data.toSigned(buffer, pos + 18, pos + 19));

                    triplets.add(obj);
                }

                case 247 -> {
                    DrawingOrderSubset obj = AfplibFactory.INSTANCE.createDrawingOrderSubset();
                    obj.setTripletId(id);
                    obj.setTripletNumber(number++);
                    obj.setTripletLength(length);
                    obj.setFileOffset(pos);
                    triplets.add(obj);
                }
            }
            pos += length;
        }
    }

    void GFLTRG(List<GFLTRG> objs, byte[] buffer, int start, int bufstop, int length) {
        if (length == 0) return;
        int pos = start;
        while (pos + length - 1 <= bufstop) {
            int stop = pos + length - 1;
            objs.add(_GFLTRG(buffer, pos, stop));
            pos += length;
        }
    }

    void GCFLTRG(List<GCFLTRG> objs, byte[] buffer, int start, int bufstop, int length) {
        if (length == 0) return;
        int pos = start;
        while (pos + length - 1 <= bufstop) {
            int stop = pos + length - 1;
            objs.add(_GCFLTRG(buffer, pos, stop));
            pos += length;
        }
    }

    void GLINERG(List<GLINERG> objs, byte[] buffer, int start, int bufstop, int length) {
        if (length == 0) return;
        int pos = start;
        while (pos + length - 1 <= bufstop) {
            int stop = pos + length - 1;
            objs.add(_GLINERG(buffer, pos, stop));
            pos += length;
        }
    }

    void GCLINERG(List<GCLINERG> objs, byte[] buffer, int start, int bufstop, int length) {
        if (length == 0) return;
        int pos = start;
        while (pos + length - 1 <= bufstop) {
            int stop = pos + length - 1;
            objs.add(_GCLINERG(buffer, pos, stop));
            pos += length;
        }
    }

    void GMRKRG(List<GMRKRG> objs, byte[] buffer, int start, int bufstop, int length) {
        if (length == 0) return;
        int pos = start;
        while (pos + length - 1 <= bufstop) {
            int stop = pos + length - 1;
            objs.add(_GMRKRG(buffer, pos, stop));
            pos += length;
        }
    }

    void GCMRKRG(List<GCMRKRG> objs, byte[] buffer, int start, int bufstop, int length) {
        if (length == 0) return;
        int pos = start;
        while (pos + length - 1 <= bufstop) {
            int stop = pos + length - 1;
            objs.add(_GCMRKRG(buffer, pos, stop));
            pos += length;
        }
    }

    void GRLINERG(List<GRLINERG> objs, byte[] buffer, int start, int bufstop, int length) {
        if (length == 0) return;
        int pos = start;
        while (pos + length - 1 <= bufstop) {
            int stop = pos + length - 1;
            objs.add(_GRLINERG(buffer, pos, stop));
            pos += length;
        }
    }

    void GCRLINERG(List<GCRLINERG> objs, byte[] buffer, int start, int bufstop, int length) {
        if (length == 0) return;
        int pos = start;
        while (pos + length - 1 <= bufstop) {
            int stop = pos + length - 1;
            objs.add(_GCRLINERG(buffer, pos, stop));
            pos += length;
        }
    }

    void GCBEZRG(List<GCBEZRG> objs, byte[] buffer, int start, int bufstop, int length) {
        if (length == 0) return;
        int pos = start;
        while (pos + length - 1 <= bufstop) {
            int stop = pos + length - 1;
            objs.add(_GCBEZRG(buffer, pos, stop));
            pos += length;
        }
    }

    void GCCBEZRG(List<GCCBEZRG> objs, byte[] buffer, int start, int bufstop, int length) {
        if (length == 0) return;
        int pos = start;
        while (pos + length - 1 <= bufstop) {
            int stop = pos + length - 1;
            objs.add(_GCCBEZRG(buffer, pos, stop));
            pos += length;
        }
    }

    GFLTRG _GFLTRG(byte[] buffer, int pos, int stop) {
        GFLTRG obj = AfplibFactory.INSTANCE.createGFLTRG();
        if (pos + 1 <= stop) obj.setXPOS(Data.toSigned(buffer, pos, pos + 1));
        if (pos + 3 <= stop) obj.setYPOS(Data.toSigned(buffer, pos + 2, pos + 3));

        return obj;
    }

    GCFLTRG _GCFLTRG(byte[] buffer, int pos, int stop) {
        GCFLTRG obj = AfplibFactory.INSTANCE.createGCFLTRG();
        if (pos + 1 <= stop) obj.setXPOS(Data.toSigned(buffer, pos, pos + 1));
        if (pos + 3 <= stop) obj.setYPOS(Data.toSigned(buffer, pos + 2, pos + 3));

        return obj;
    }

    GLINERG _GLINERG(byte[] buffer, int pos, int stop) {
        GLINERG obj = AfplibFactory.INSTANCE.createGLINERG();
        if (pos + 1 <= stop) obj.setXPOS(Data.toSigned(buffer, pos, pos + 1));
        if (pos + 3 <= stop) obj.setYPOS(Data.toSigned(buffer, pos + 2, pos + 3));

        return obj;
    }

    GCLINERG _GCLINERG(byte[] buffer, int pos, int stop) {
        GCLINERG obj = AfplibFactory.INSTANCE.createGCLINERG();
        if (pos + 1 <= stop) obj.setXPOS(Data.toSigned(buffer, pos, pos + 1));
        if (pos + 3 <= stop) obj.setYPOS(Data.toSigned(buffer, pos + 2, pos + 3));

        return obj;
    }

    GMRKRG _GMRKRG(byte[] buffer, int pos, int stop) {
        GMRKRG obj = AfplibFactory.INSTANCE.createGMRKRG();
        if (pos + 1 <= stop) obj.setXPOS(Data.toSigned(buffer, pos, pos + 1));
        if (pos + 3 <= stop) obj.setYPOS(Data.toSigned(buffer, pos + 2, pos + 3));

        return obj;
    }

    GCMRKRG _GCMRKRG(byte[] buffer, int pos, int stop) {
        GCMRKRG obj = AfplibFactory.INSTANCE.createGCMRKRG();
        if (pos + 1 <= stop) obj.setXPOS(Data.toSigned(buffer, pos, pos + 1));
        if (pos + 3 <= stop) obj.setYPOS(Data.toSigned(buffer, pos + 2, pos + 3));

        return obj;
    }

    GRLINERG _GRLINERG(byte[] buffer, int pos, int stop) {
        GRLINERG obj = AfplibFactory.INSTANCE.createGRLINERG();
        if (pos <= stop) obj.setXOSSF(Data.toSigned(buffer, pos, pos));
        if (pos + 1 <= stop) obj.setYOFFS(Data.toSigned(buffer, pos + 1, pos + 1));

        return obj;
    }

    GCRLINERG _GCRLINERG(byte[] buffer, int pos, int stop) {
        GCRLINERG obj = AfplibFactory.INSTANCE.createGCRLINERG();
        if (pos <= stop) obj.setXOSSF(Data.toSigned(buffer, pos, pos));
        if (pos + 1 <= stop) obj.setYOFFS(Data.toSigned(buffer, pos + 1, pos + 1));

        return obj;
    }

    GCBEZRG _GCBEZRG(byte[] buffer, int pos, int stop) {
        GCBEZRG obj = AfplibFactory.INSTANCE.createGCBEZRG();
        if (pos + 1 <= stop) obj.setXPOS(Data.toSigned(buffer, pos, pos + 1));
        if (pos + 3 <= stop) obj.setYPOS(Data.toSigned(buffer, pos + 2, pos + 3));

        return obj;
    }

    GCCBEZRG _GCCBEZRG(byte[] buffer, int pos, int stop) {
        GCCBEZRG obj = AfplibFactory.INSTANCE.createGCCBEZRG();
        if (pos + 1 <= stop) obj.setXPOS(Data.toSigned(buffer, pos, pos + 1));
        if (pos + 3 <= stop) obj.setYPOS(Data.toSigned(buffer, pos + 2, pos + 3));

        return obj;
    }

    @Nullable Triplet cs(byte[] buffer, int pos, int stop, int id) {
        switch (id) {
            case 210 -> {
                AMB obj = AfplibFactory.INSTANCE.createAMB();
                if (pos + 2 <= stop) obj.setDSPLCMNT(Data.toSigned(buffer, pos + 1, pos + 2));

                return obj;
            }

            case 198 -> {
                AMI obj = AfplibFactory.INSTANCE.createAMI();
                if (pos + 2 <= stop) obj.setDSPLCMNT(Data.toSigned(buffer, pos + 1, pos + 2));

                return obj;
            }

            case 216 -> {
                return AfplibFactory.INSTANCE.createBLN();
            }

            case 242 -> {
                BSU obj = AfplibFactory.INSTANCE.createBSU();
                if (pos + 1 <= stop) obj.setLID(Data.toUnsigned(buffer, pos + 1, pos + 1));

                return obj;
            }

            case 230 -> {
                DBR obj = AfplibFactory.INSTANCE.createDBR();
                if (pos + 2 <= stop) obj.setRLENGTH(Data.toSigned(buffer, pos + 1, pos + 2));
                if (stop >= pos + 4) {
                    obj.setRWIDTH(Data.toSigned(buffer, pos + 3, pos + 4));
                }

                if (stop >= pos + 5) {
                    obj.setRWIDTHFRACTION(Data.toSigned(buffer, pos + 5, pos + 5));
                }

                return obj;
            }

            case 228 -> {
                DIR obj = AfplibFactory.INSTANCE.createDIR();
                if (pos + 2 <= stop) obj.setRLENGTH(Data.toSigned(buffer, pos + 1, pos + 2));
                if (stop >= pos + 4) {
                    obj.setRWIDTH(Data.toSigned(buffer, pos + 3, pos + 4));
                }

                if (stop >= pos + 5) {
                    obj.setRWIDTHFRACTION(Data.toSigned(buffer, pos + 5, pos + 5));
                }

                return obj;
            }

            case 244 -> {
                ESU obj = AfplibFactory.INSTANCE.createESU();
                if (pos + 1 <= stop) obj.setLID(Data.toUnsigned(buffer, pos + 1, pos + 1));

                return obj;
            }

            case 248 -> {
                NOPCS obj = AfplibFactory.INSTANCE.createNOPCS();
                if (stop >= pos + 1) {
                    obj.setIGNDATA(Arrays.copyOfRange(buffer, pos + 1, stop + 1));
                }

                return obj;
            }

            case 114 -> {
                OVS obj = AfplibFactory.INSTANCE.createOVS();
                if (pos + 1 <= stop) obj.setBYPSIDEN(Data.toUnsigned(buffer, pos + 1, pos + 1));
                if (pos + 3 <= stop) obj.setOVERCHAR(Data.toUnsigned(buffer, pos + 2, pos + 3));

                return obj;
            }

            case 212 -> {
                RMB obj = AfplibFactory.INSTANCE.createRMB();
                if (pos + 2 <= stop) obj.setINCRMENT(Data.toSigned(buffer, pos + 1, pos + 2));

                return obj;
            }

            case 200 -> {
                RMI obj = AfplibFactory.INSTANCE.createRMI();
                if (pos + 2 <= stop) obj.setINCRMENT(Data.toSigned(buffer, pos + 1, pos + 2));

                return obj;
            }

            case 238 -> {
                RPS obj = AfplibFactory.INSTANCE.createRPS();
                if (pos + 2 <= stop) obj.setRLENGTH(Data.toUnsigned(buffer, pos + 1, pos + 2));
                if (stop >= pos + 3) {
                    obj.setRPTDATA(new String(buffer, pos + 3, stop - pos - 3 + 1, charset));
                }

                return obj;
            }

            case 208 -> {
                SBI obj = AfplibFactory.INSTANCE.createSBI();
                if (pos + 2 <= stop) obj.setINCRMENT(Data.toSigned(buffer, pos + 1, pos + 2));

                return obj;
            }

            case 240 -> {
                SCFL obj = AfplibFactory.INSTANCE.createSCFL();
                if (pos + 1 <= stop) obj.setLID(Data.toUnsigned(buffer, pos + 1, pos + 1));

                return obj;
            }

            case 128 -> {
                SEC obj = AfplibFactory.INSTANCE.createSEC();
                if (pos + 1 <= stop) obj.setRESERVED(Data.toUnsigned(buffer, pos + 1, pos + 1));
                if (pos + 2 <= stop) obj.setCOLSPCE(Data.toUnsigned(buffer, pos + 2, pos + 2));
                if (pos + 7 <= stop) obj.setCOLSIZE1(Data.toUnsigned(buffer, pos + 7, pos + 7));
                if (pos + 8 <= stop) obj.setCOLSIZE2(Data.toUnsigned(buffer, pos + 8, pos + 8));
                if (pos + 9 <= stop) obj.setCOLSIZE3(Data.toUnsigned(buffer, pos + 9, pos + 9));
                if (pos + 10 <= stop) obj.setCOLSIZE4(Data.toUnsigned(buffer, pos + 10, pos + 10));
                if (stop >= pos + 11) {
                    obj.setCOLVALUE(Arrays.copyOfRange(buffer, pos + 11, stop + 1));
                }

                return obj;
            }

            case 194 -> {
                SIA obj = AfplibFactory.INSTANCE.createSIA();
                if (pos + 2 <= stop) obj.setADJSTMNT(Data.toSigned(buffer, pos + 1, pos + 2));
                if (stop >= pos + 3) {
                    obj.setDIRCTION(Data.toUnsigned(buffer, pos + 3, pos + 3));
                }

                return obj;
            }

            case 192 -> {
                SIM obj = AfplibFactory.INSTANCE.createSIM();
                if (pos + 2 <= stop) obj.setDSPLCMNT(Data.toSigned(buffer, pos + 1, pos + 2));

                return obj;
            }

            case 116 -> {
                STC obj = AfplibFactory.INSTANCE.createSTC();
                if (pos + 2 <= stop) obj.setFRGCOLOR(Data.toUnsigned(buffer, pos + 1, pos + 2));
                if (stop >= pos + 3) {
                    obj.setPRECSION(Data.toUnsigned(buffer, pos + 3, pos + 3));
                }

                return obj;
            }

            case 246 -> {
                STO obj = AfplibFactory.INSTANCE.createSTO();
                if (pos + 2 <= stop) obj.setIORNTION(Data.toUnsigned(buffer, pos + 1, pos + 2));
                if (pos + 4 <= stop) obj.setBORNTION(Data.toUnsigned(buffer, pos + 3, pos + 4));

                return obj;
            }

            case 196 -> {
                SVI obj = AfplibFactory.INSTANCE.createSVI();
                if (pos + 2 <= stop) obj.setINCRMENT(Data.toSigned(buffer, pos + 1, pos + 2));

                return obj;
            }

            case 120 -> {
                TBM obj = AfplibFactory.INSTANCE.createTBM();
                if (pos + 1 <= stop) obj.setDIRCTION(Data.toUnsigned(buffer, pos + 1, pos + 1));
                if (stop >= pos + 2) {
                    obj.setPRECSION(Data.toUnsigned(buffer, pos + 2, pos + 2));
                }

                if (stop >= pos + 4) {
                    obj.setINCRMENT(Data.toSigned(buffer, pos + 3, pos + 4));
                }

                return obj;
            }

            case 218 -> {
                TRN obj = AfplibFactory.INSTANCE.createTRN();
                if (stop >= pos + 1) obj.setTRNDATA(Arrays.copyOfRange(buffer, pos + 1, stop + 1));

                return obj;
            }

            case 118 -> {
                USC obj = AfplibFactory.INSTANCE.createUSC();
                if (pos + 1 <= stop) obj.setBYPSIDEN(Data.toUnsigned(buffer, pos + 1, pos + 1));

                return obj;
            }
        }
        return null;
    }

    void CFIRG(List<CFIRG> objs, byte[] buffer, int start, int bufstop, int length) {
        if (length == 0) return;
        int pos = start;
        while (pos + length - 1 <= bufstop) {
            int stop = pos + length - 1;
            objs.add(_CFIRG(buffer, pos, stop));
            pos += length;
        }
    }

    int binary_CFIRG(byte[] buffer, int bstart, List<CFIRG> triplets) {
        int start = bstart;
        for (CFIRG obj : triplets) {
            int length = _CFIRG(obj, buffer, start);
            start += length;
        }

        return start - bstart;
    }

    private static int supportedCpiFormat(Integer format) {
        if (format != null) {
            switch (format) {
                case CPCCPIRGLen.CONST_SINGLE_BYTE_VALUE,
                     CPCCPIRGLen.CONST_DOUBLE_BYTE_VALUE,
                     CPCCPIRGLen.CONST_SINGLE_BYTE_WITH_UNICODE_SCALAR_VALUE,
                     CPCCPIRGLen.CONST_DOUBLE_BYTE_WITH_UNICODE_SCALAR_VALUE -> {
                    return format;
                }
                default -> {
                    // Use the single-byte layout for an unrecognized format.
                }
            }
        }
        return CPCCPIRGLen.CONST_SINGLE_BYTE_VALUE;
    }

    private int cpiCodePointBytes() {
        return cpiFormat == CPCCPIRGLen.CONST_DOUBLE_BYTE_VALUE
                || cpiFormat == CPCCPIRGLen.CONST_DOUBLE_BYTE_WITH_UNICODE_SCALAR_VALUE ? 2 : 1;
    }

    private boolean cpiHasUnicodeMapping() {
        return cpiFormat == CPCCPIRGLen.CONST_SINGLE_BYTE_WITH_UNICODE_SCALAR_VALUE
                || cpiFormat == CPCCPIRGLen.CONST_DOUBLE_BYTE_WITH_UNICODE_SCALAR_VALUE;
    }

    void CPIRG(List<CPIRG> objs, byte[] buffer, int start, int bufstop) {
        int codePointEnd = 9 + cpiCodePointBytes();
        while (start + codePointEnd - 1 <= bufstop) {
            int end = start + codePointEnd;
            int count = 0;
            if (cpiHasUnicodeMapping()) {
                if (end > bufstop) break;
                count = Data.toUnsignedByte(buffer[end]);
                if (end + count * Integer.BYTES > bufstop) break;
            }

            CPIRG obj = AfplibFactory.INSTANCE.createCPIRG();
            obj.setGCGID(new String(buffer, start, 8, CodepageHelper.CHARSET_IBM500));
            obj.setPrtFlags(Data.toUnsignedByte(buffer[start + 8]));
            obj.setCodePoint(Data.toUnsigned(buffer, start + 9, end - 1));
            if (cpiHasUnicodeMapping()) {
                obj.setCount(count);
                int mappingStart = end + 1;
                end = mappingStart + count * Integer.BYTES;
                obj.setUnicodeScalars(Arrays.copyOfRange(buffer, mappingStart, end));
            }
            objs.add(obj);
            start = end;
        }
    }

    int binary_CPIRG(byte[] buffer, int bstart, List<CPIRG> triplets) {
        int start = bstart;
        for (CPIRG obj : triplets) {
            int length = _CPIRG(obj, buffer, start);
            start += length;
        }

        return start - bstart;
    }

    void FNIRG(List<FNIRG> objs, byte[] buffer, int start, int bufstop, int length) {
        if (length == 0) return;
        int pos = start;
        while (pos + length - 1 <= bufstop) {
            int stop = pos + length - 1;
            objs.add(_FNIRG(buffer, pos, stop));
            pos += length;
        }
    }

    private static int outputFniGroupLength(FNC control) {
        return Integer.valueOf(FNI_SHORT_GROUP_LENGTH).equals(control.getFNIRGLen())
                && !Integer.valueOf(FNCPatTech.CONST_LASER_MATRIX_NBIT_WIDE_VALUE).equals(control.getPatTech())
                ? FNI_SHORT_GROUP_LENGTH : FNI_LONG_GROUP_LENGTH;
    }

    int binary_FNIRG(byte[] buffer, int bstart, List<FNIRG> triplets) {
        int start = bstart;
        for (FNIRG obj : triplets) {
            _FNIRG(obj, buffer, start);
            start += fniGroupLength;
        }

        return start - bstart;
    }

    void FNMRG(List<FNMRG> objs, byte[] buffer, int start, int bufstop, int length) {
        if (length == 0) return;
        int pos = start;
        while (pos + length - 1 <= bufstop) {
            int stop = pos + length - 1;
            objs.add(_FNMRG(buffer, pos, stop));
            pos += length;
        }
    }

    int binary_FNMRG(byte[] buffer, int bstart, List<FNMRG> triplets) {
        int start = bstart;
        for (FNMRG obj : triplets) {
            int length = _FNMRG(obj, buffer, start);
            start += length;
        }

        return start - bstart;
    }

    void FNORG(List<FNORG> objs, byte[] buffer, int start, int bufstop, int length) {
        if (length == 0) return;
        int pos = start;
        while (pos + length - 1 <= bufstop) {
            int stop = pos + length - 1;
            objs.add(_FNORG(buffer, pos, stop));
            pos += length;
        }
    }

    int binary_FNORG(byte[] buffer, int bstart, List<FNORG> triplets) {
        int start = bstart;
        for (FNORG obj : triplets) {
            int length = _FNORG(obj, buffer, start);
            start += length;
        }

        return start - bstart;
    }

    void FNPRG(List<FNPRG> objs, byte[] buffer, int start, int bufstop, int length) {
        if (length == 0) return;
        int pos = start;
        while (pos + length - 1 <= bufstop) {
            int stop = pos + length - 1;
            objs.add(_FNPRG(buffer, pos, stop));
            pos += length;
        }
    }

    int binary_FNPRG(byte[] buffer, int bstart, List<FNPRG> triplets) {
        int start = bstart;
        for (FNPRG obj : triplets) {
            int length = _FNPRG(obj, buffer, start);
            start += length;
        }

        return start - bstart;
    }

    void LLERG(
            List<LLERG> objs,
            byte[] buffer,
            int start,
            int bufstop,
            int lengthOffset,
            int lengthSize) {
        int pos = start;
        while (pos <= bufstop) {
            int length =
                    Data.toUnsigned(
                            buffer, pos + lengthOffset, pos + lengthOffset - 1 + lengthSize);
            if (length == 0) break;
            int stop = pos + length - 1;
            if (stop > bufstop) break;
            objs.add(_LLERG(buffer, pos, stop));
            pos += length;
        }
    }

    int binary_LLERG(byte[] buffer, int bstart, List<LLERG> triplets) {
        int start = bstart;
        for (LLERG obj : triplets) {
            int length = _LLERG(obj, buffer, start);
            start += length;
        }

        return start - bstart;
    }

    void MBCRG(
            List<MBCRG> objs,
            byte[] buffer,
            int start,
            int bufstop,
            int lengthOffset,
            int lengthSize) {
        int pos = start;
        while (pos <= bufstop) {
            int length =
                    Data.toUnsigned(
                            buffer, pos + lengthOffset, pos + lengthOffset - 1 + lengthSize);
            if (length == 0) break;
            int stop = pos + length - 1;
            if (stop > bufstop) break;
            objs.add(_MBCRG(buffer, pos, stop));
            pos += length;
        }
    }

    int binary_MBCRG(byte[] buffer, int bstart, List<MBCRG> triplets) {
        int start = bstart;
        for (MBCRG obj : triplets) {
            int length = _MBCRG(obj, buffer, start);
            start += length;
        }

        return start - bstart;
    }

    void MCARG(
            List<MCARG> objs,
            byte[] buffer,
            int start,
            int bufstop,
            int lengthOffset,
            int lengthSize) {
        int pos = start;
        while (pos <= bufstop) {
            int length =
                    Data.toUnsigned(
                            buffer, pos + lengthOffset, pos + lengthOffset - 1 + lengthSize);
            if (length == 0) break;
            int stop = pos + length - 1;
            if (stop > bufstop) break;
            objs.add(_MCARG(buffer, pos, stop));
            pos += length;
        }
    }

    int binary_MCARG(byte[] buffer, int bstart, List<MCARG> triplets) {
        int start = bstart;
        for (MCARG obj : triplets) {
            int length = _MCARG(obj, buffer, start);
            start += length;
        }

        return start - bstart;
    }

    void MCCRG(List<MCCRG> objs, byte[] buffer, int start, int bufstop, int length) {
        if (length == 0) return;
        int pos = start;
        while (pos + length - 1 <= bufstop) {
            int stop = pos + length - 1;
            objs.add(_MCCRG(buffer, pos, stop));
            pos += length;
        }
    }

    int binary_MCCRG(byte[] buffer, int bstart, List<MCCRG> triplets) {
        int start = bstart;
        for (MCCRG obj : triplets) {
            int length = _MCCRG(obj, buffer, start);
            start += length;
        }

        return start - bstart;
    }

    void MCDRG(
            List<MCDRG> objs,
            byte[] buffer,
            int start,
            int bufstop,
            int lengthOffset,
            int lengthSize) {
        int pos = start;
        while (pos <= bufstop) {
            int length =
                    Data.toUnsigned(
                            buffer, pos + lengthOffset, pos + lengthOffset - 1 + lengthSize);
            if (length == 0) break;
            int stop = pos + length - 1;
            if (stop > bufstop) break;
            objs.add(_MCDRG(buffer, pos, stop));
            pos += length;
        }
    }

    int binary_MCDRG(byte[] buffer, int bstart, List<MCDRG> triplets) {
        int start = bstart;
        for (MCDRG obj : triplets) {
            int length = _MCDRG(obj, buffer, start);
            start += length;
        }

        return start - bstart;
    }

    void MCFRG(
            List<MCFRG> objs,
            byte[] buffer,
            int start,
            int bufstop,
            int lengthOffset,
            int lengthSize) {
        int pos = start;
        while (pos <= bufstop) {
            int length =
                    Data.toUnsigned(
                            buffer, pos + lengthOffset, pos + lengthOffset - 1 + lengthSize);
            if (length == 0) break;
            int stop = pos + length - 1;
            if (stop > bufstop) break;
            objs.add(_MCFRG(buffer, pos, stop));
            pos += length;
        }
    }

    int binary_MCFRG(byte[] buffer, int bstart, List<MCFRG> triplets) {
        int start = bstart;
        for (MCFRG obj : triplets) {
            int length = _MCFRG(obj, buffer, start);
            start += length;
        }

        return start - bstart;
    }

    void MCF1RG(List<MCF1RG> objs, byte[] buffer, int start, int bufstop, int length) {
        if (length == 0) return;
        int pos = start;
        while (pos + length - 1 <= bufstop) {
            int stop = pos + length - 1;
            objs.add(_MCF1RG(buffer, pos, stop));
            pos += length;
        }
    }

    int binary_MCF1RG(byte[] buffer, int bstart, List<MCF1RG> triplets) {
        int start = bstart;
        for (MCF1RG obj : triplets) {
            int length = _MCF1RG(obj, buffer, start);
            start += length;
        }

        return start - bstart;
    }

    void MDRRG(
            List<MDRRG> objs,
            byte[] buffer,
            int start,
            int bufstop,
            int lengthOffset,
            int lengthSize) {
        int pos = start;
        while (pos <= bufstop) {
            int length =
                    Data.toUnsigned(
                            buffer, pos + lengthOffset, pos + lengthOffset - 1 + lengthSize);
            if (length == 0) break;
            int stop = pos + length - 1;
            if (stop > bufstop) break;
            objs.add(_MDRRG(buffer, pos, stop));
            pos += length;
        }
    }

    int binary_MDRRG(byte[] buffer, int bstart, List<MDRRG> triplets) {
        int start = bstart;
        for (MDRRG obj : triplets) {
            int length = _MDRRG(obj, buffer, start);
            start += length;
        }

        return start - bstart;
    }

    void MGORG(
            List<MGORG> objs,
            byte[] buffer,
            int start,
            int bufstop,
            int lengthOffset,
            int lengthSize) {
        int pos = start;
        while (pos <= bufstop) {
            int length =
                    Data.toUnsigned(
                            buffer, pos + lengthOffset, pos + lengthOffset - 1 + lengthSize);
            if (length == 0) break;
            int stop = pos + length - 1;
            if (stop > bufstop) break;
            objs.add(_MGORG(buffer, pos, stop));
            pos += length;
        }
    }

    int binary_MGORG(byte[] buffer, int bstart, List<MGORG> triplets) {
        int start = bstart;
        for (MGORG obj : triplets) {
            int length = _MGORG(obj, buffer, start);
            start += length;
        }

        return start - bstart;
    }

    void MIORG(
            List<MIORG> objs,
            byte[] buffer,
            int start,
            int bufstop,
            int lengthOffset,
            int lengthSize) {
        int pos = start;
        while (pos <= bufstop) {
            int length =
                    Data.toUnsigned(
                            buffer, pos + lengthOffset, pos + lengthOffset - 1 + lengthSize);
            if (length == 0) break;
            int stop = pos + length - 1;
            if (stop > bufstop) break;
            objs.add(_MIORG(buffer, pos, stop));
            pos += length;
        }
    }

    int binary_MIORG(byte[] buffer, int bstart, List<MIORG> triplets) {
        int start = bstart;
        for (MIORG obj : triplets) {
            int length = _MIORG(obj, buffer, start);
            start += length;
        }

        return start - bstart;
    }

    void MMCRG(List<MMCRG> objs, byte[] buffer, int start, int bufstop, int length) {
        if (length == 0) return;
        int pos = start;
        while (pos + length - 1 <= bufstop) {
            int stop = pos + length - 1;
            objs.add(_MMCRG(buffer, pos, stop));
            pos += length;
        }
    }

    int binary_MMCRG(byte[] buffer, int bstart, List<MMCRG> triplets) {
        int start = bstart;
        for (MMCRG obj : triplets) {
            int length = _MMCRG(obj, buffer, start);
            start += length;
        }

        return start - bstart;
    }

    void MMDRG(
            List<MMDRG> objs,
            byte[] buffer,
            int start,
            int bufstop,
            int lengthOffset,
            int lengthSize) {
        int pos = start;
        while (pos <= bufstop) {
            int length =
                    Data.toUnsigned(
                            buffer, pos + lengthOffset, pos + lengthOffset - 1 + lengthSize);
            if (length == 0) break;
            int stop = pos + length - 1;
            if (stop > bufstop) break;
            objs.add(_MMDRG(buffer, pos, stop));
            pos += length;
        }
    }

    int binary_MMDRG(byte[] buffer, int bstart, List<MMDRG> triplets) {
        int start = bstart;
        for (MMDRG obj : triplets) {
            int length = _MMDRG(obj, buffer, start);
            start += length;
        }

        return start - bstart;
    }

    void MMORG(List<MMORG> objs, byte[] buffer, int start, int bufstop, int length) {
        if (length == 0) return;
        int pos = start;
        while (pos + length - 1 <= bufstop) {
            int stop = pos + length - 1;
            objs.add(_MMORG(buffer, pos, stop));
            pos += length;
        }
    }

    int binary_MMORG(byte[] buffer, int bstart, List<MMORG> triplets) {
        int start = bstart;
        for (MMORG obj : triplets) {
            int length = _MMORG(obj, buffer, start);
            start += length;
        }

        return start - bstart;
    }

    void MMTRG(
            List<MMTRG> objs,
            byte[] buffer,
            int start,
            int bufstop,
            int lengthOffset,
            int lengthSize) {
        int pos = start;
        while (pos <= bufstop) {
            int length =
                    Data.toUnsigned(
                            buffer, pos + lengthOffset, pos + lengthOffset - 1 + lengthSize);
            if (length == 0) break;
            int stop = pos + length - 1;
            if (stop > bufstop) break;
            objs.add(_MMTRG(buffer, pos, stop));
            pos += length;
        }
    }

    int binary_MMTRG(byte[] buffer, int bstart, List<MMTRG> triplets) {
        int start = bstart;
        for (MMTRG obj : triplets) {
            int length = _MMTRG(obj, buffer, start);
            start += length;
        }

        return start - bstart;
    }

    void MPGRG(
            List<MPGRG> objs,
            byte[] buffer,
            int start,
            int bufstop,
            int lengthOffset,
            int lengthSize) {
        int pos = start;
        while (pos <= bufstop) {
            int length =
                    Data.toUnsigned(
                            buffer, pos + lengthOffset, pos + lengthOffset - 1 + lengthSize);
            if (length == 0) break;
            int stop = pos + length - 1;
            if (stop > bufstop) break;
            objs.add(_MPGRG(buffer, pos, stop));
            pos += length;
        }
    }

    int binary_MPGRG(byte[] buffer, int bstart, List<MPGRG> triplets) {
        int start = bstart;
        for (MPGRG obj : triplets) {
            int length = _MPGRG(obj, buffer, start);
            start += length;
        }

        return start - bstart;
    }

    void MPORG(
            List<MPORG> objs,
            byte[] buffer,
            int start,
            int bufstop,
            int lengthOffset,
            int lengthSize) {
        int pos = start;
        while (pos <= bufstop) {
            int length =
                    Data.toUnsigned(
                            buffer, pos + lengthOffset, pos + lengthOffset - 1 + lengthSize);
            if (length == 0) break;
            int stop = pos + length - 1;
            if (stop > bufstop) break;
            objs.add(_MPORG(buffer, pos, stop));
            pos += length;
        }
    }

    int binary_MPORG(byte[] buffer, int bstart, List<MPORG> triplets) {
        int start = bstart;
        for (MPORG obj : triplets) {
            int length = _MPORG(obj, buffer, start);
            start += length;
        }

        return start - bstart;
    }

    void MPSRG(List<MPSRG> objs, byte[] buffer, int start, int bufstop, int length) {
        if (length == 0) return;
        int pos = start;
        while (pos + length - 1 <= bufstop) {
            int stop = pos + length - 1;
            objs.add(_MPSRG(buffer, pos, stop));
            pos += length;
        }
    }

    int binary_MPSRG(byte[] buffer, int bstart, List<MPSRG> triplets) {
        int start = bstart;
        for (MPSRG obj : triplets) {
            int length = _MPSRG(obj, buffer, start);
            start += length;
        }

        return start - bstart;
    }

    void MSURG(List<MSURG> objs, byte[] buffer, int start, int bufstop, int length) {
        if (length == 0) return;
        int pos = start;
        while (pos + length - 1 <= bufstop) {
            int stop = pos + length - 1;
            objs.add(_MSURG(buffer, pos, stop));
            pos += length;
        }
    }

    int binary_MSURG(byte[] buffer, int bstart, List<MSURG> triplets) {
        int start = bstart;
        for (MSURG obj : triplets) {
            int length = _MSURG(obj, buffer, start);
            start += length;
        }

        return start - bstart;
    }

    void PGPRG(
            List<PGPRG> objs,
            byte[] buffer,
            int start,
            int bufstop,
            int lengthOffset,
            int lengthSize) {
        int pos = start;
        while (pos <= bufstop) {
            int length =
                    Data.toUnsigned(
                            buffer, pos + lengthOffset, pos + lengthOffset - 1 + lengthSize);
            if (length == 0) break;
            int stop = pos + length - 1;
            if (stop > bufstop) break;
            objs.add(_PGPRG(buffer, pos, stop));
            pos += length;
        }
    }

    int binary_PGPRG(byte[] buffer, int bstart, List<PGPRG> triplets) {
        int start = bstart;
        for (PGPRG obj : triplets) {
            int length = _PGPRG(obj, buffer, start);
            start += length;
        }

        return start - bstart;
    }

    void PPORG(
            List<PPORG> objs,
            byte[] buffer,
            int start,
            int bufstop,
            int lengthOffset,
            int lengthSize) {
        int pos = start;
        while (pos <= bufstop) {
            int length =
                    Data.toUnsigned(
                            buffer, pos + lengthOffset, pos + lengthOffset - 1 + lengthSize);
            if (length == 0) break;
            int stop = pos + length - 1;
            if (stop > bufstop) break;
            objs.add(_PPORG(buffer, pos, stop));
            pos += length;
        }
    }

    int binary_PPORG(byte[] buffer, int bstart, List<PPORG> triplets) {
        int start = bstart;
        for (PPORG obj : triplets) {
            int length = _PPORG(obj, buffer, start);
            start += length;
        }

        return start - bstart;
    }

    void BandImageRG(List<BandImageRG> objs, byte[] buffer, int start, int bufstop, int length) {
        if (length == 0) return;
        int pos = start;
        while (pos + length - 1 <= bufstop) {
            int stop = pos + length - 1;
            objs.add(_BandImageRG(buffer, pos, stop));
            pos += length;
        }
    }

    int binary_BandImageRG(byte[] buffer, int bstart, List<BandImageRG> triplets) {
        int start = bstart;
        for (BandImageRG obj : triplets) {
            int length = _BandImageRG(obj, buffer, start);
            start += length;
        }

        return start - bstart;
    }

    void ExternalAlgorithmRG(
            List<ExternalAlgorithmRG> objs, byte[] buffer, int start, int bufstop, int length) {
        if (length == 0) return;
        int pos = start;
        while (pos + length - 1 <= bufstop) {
            int stop = pos + length - 1;
            objs.add(_ExternalAlgorithmRG(buffer, pos, stop));
            pos += length;
        }
    }

    int binary_ExternalAlgorithmRG(byte[] buffer, int bstart, List<ExternalAlgorithmRG> triplets) {
        int start = bstart;
        for (ExternalAlgorithmRG obj : triplets) {
            int length = _ExternalAlgorithmRG(obj, buffer, start);
            start += length;
        }

        return start - bstart;
    }

    void SamplingRatiosRG(
            List<SamplingRatiosRG> objs, byte[] buffer, int start, int bufstop, int length) {
        if (length == 0) return;
        int pos = start;
        while (pos + length - 1 <= bufstop) {
            int stop = pos + length - 1;
            objs.add(_SamplingRatiosRG(buffer, pos, stop));
            pos += length;
        }
    }

    int binary_SamplingRatiosRG(byte[] buffer, int bstart, List<SamplingRatiosRG> triplets) {
        int start = bstart;
        for (SamplingRatiosRG obj : triplets) {
            int length = _SamplingRatiosRG(obj, buffer, start);
            start += length;
        }

        return start - bstart;
    }

    void TileTOCRG(List<TileTOCRG> objs, byte[] buffer, int start, int bufstop, int length) {
        if (length == 0) return;
        int pos = start;
        while (pos + length - 1 <= bufstop) {
            int stop = pos + length - 1;
            objs.add(_TileTOCRG(buffer, pos, stop));
            pos += length;
        }
    }

    int binary_TileTOCRG(byte[] buffer, int bstart, List<TileTOCRG> triplets) {
        int start = bstart;
        for (TileTOCRG obj : triplets) {
            int length = _TileTOCRG(obj, buffer, start);
            start += length;
        }

        return start - bstart;
    }

    int _CPIRG(CPIRG obj, byte[] buffer, int start) {
        int length = 9 + cpiCodePointBytes();
        if (obj.getGCGID() != null) {
            Saver.save(buffer, start, start + 7, obj.getGCGID(), CodepageHelper.CHARSET_IBM500);
        }

        if (obj.getPrtFlags() != null) {
            buffer[start + 8] = (byte) (obj.getPrtFlags() & 0xe0);
        }

        if (obj.getCodePoint() != null) {
            Saver.saveUnsigned(buffer, start + 9, start + length - 1, obj.getCodePoint());
        }

        if (cpiHasUnicodeMapping()) {
            byte[] scalars = obj.getUnicodeScalars();
            int size = scalars == null ? 0 : scalars.length;
            if (size % Integer.BYTES != 0 || size / Integer.BYTES > 255) {
                throw new IllegalArgumentException("CPI Unicode mapping must contain up to 255 four-byte values");
            }
            buffer[start + length] = (byte) (size / Integer.BYTES);
            Saver.save(buffer, start + length + 1, scalars);
            length += 1 + size;
        }
        return length;
    }

    CFIRG _CFIRG(byte[] buffer, int pos, int stop) {
        CFIRG obj = AfplibFactory.INSTANCE.createCFIRG();
        if (pos + 7 <= stop) obj.setFCSName(new String(buffer, pos, 8, charset));
        if (pos + 15 <= stop) obj.setCPName(new String(buffer, pos + 8, 8, charset));
        if (pos + 17 <= stop) obj.setSVSize(Data.toUnsigned(buffer, pos + 16, pos + 17));
        if (pos + 19 <= stop) obj.setSHScale(Data.toUnsigned(buffer, pos + 18, pos + 19));
        if (stop >= pos + 20) obj.setReserved(Arrays.copyOfRange(buffer, pos + 20, Math.min(pos + 24, stop + 1)));
        if (pos + 24 <= stop) obj.setSection(Data.toUnsigned(buffer, pos + 24, pos + 24));

        return obj;
    }

    int _CFIRG(CFIRG obj, byte[] buffer, int start) {
        Arrays.fill(buffer, start + 20, start + 24, (byte) 0);
        if (obj.getFCSName() != null) {
            Saver.save(buffer, start, start + 7, obj.getFCSName(), charset);
        }

        if (obj.getCPName() != null) {
            Saver.save(buffer, start + 8, start + 15, obj.getCPName(), charset);
        }

        if (obj.getSVSize() != null) {
            Saver.saveUnsigned(buffer, start + 16, start + 17, obj.getSVSize());
        }

        if (obj.getSHScale() != null) {
            Saver.saveUnsigned(buffer, start + 18, start + 19, obj.getSHScale());
        }

        if (obj.getSection() != null) {
            Saver.saveUnsigned(buffer, start + 24, start + 24, obj.getSection());
        }

        return CFI_GROUP_LENGTH;
    }

    FNIRG _FNIRG(byte[] buffer, int pos, int stop) {
        FNIRG obj = AfplibFactory.INSTANCE.createFNIRG();
        if (pos + 7 <= stop) obj.setGCGID(new String(buffer, pos, 8, charset));
        if (pos + 9 <= stop) obj.setCharInc(Data.toUnsigned(buffer, pos + 8, pos + 9));
        if (stop >= pos + 11) {
            obj.setAscendHt(Data.toSigned(buffer, pos + 10, pos + 11));
        }

        if (stop >= pos + 13) {
            obj.setDescendDp(Data.toSigned(buffer, pos + 12, pos + 13));
        }

        if (stop >= pos + 15) {
            obj.setReserved(Data.toUnsigned(buffer, pos + 14, pos + 15));
        }

        if (stop >= pos + 17) {
            obj.setFNMCnt(Data.toUnsigned(buffer, pos + 16, pos + 17));
        }

        if (stop >= pos + 19) {
            obj.setASpace(Data.toSigned(buffer, pos + 18, pos + 19));
        }

        if (stop >= pos + 21) {
            obj.setBSpace(Data.toUnsigned(buffer, pos + 20, pos + 21));
        }

        if (stop >= pos + 23) {
            obj.setCSpace(Data.toSigned(buffer, pos + 22, pos + 23));
        }

        if (stop >= pos + 25) {
            obj.setReserved2(Data.toUnsigned(buffer, pos + 24, pos + 25));
        }

        if (stop >= pos + 27) {
            obj.setBaseOset(Data.toSigned(buffer, pos + 26, pos + 27));
        }

        return obj;
    }

    void _FNIRG(FNIRG obj, byte[] buffer, int start) {
        if (obj.getGCGID() != null) {
            Saver.save(buffer, start, start + 7, obj.getGCGID(), charset);
        }

        if (obj.getCharInc() != null) {
            Saver.saveUnsigned(buffer, start + 8, start + 9, obj.getCharInc());
        }

        if (fniGroupLength == FNI_SHORT_GROUP_LENGTH) {
            return;
        }

        Arrays.fill(buffer, start + 14, start + 16, (byte) 0);
        Arrays.fill(buffer, start + 24, start + 26, (byte) 0);

        if (obj.getAscendHt() != null) {
            Saver.saveSigned(buffer, start + 10, start + 11, obj.getAscendHt());
        }

        if (obj.getDescendDp() != null) {
            Saver.saveSigned(buffer, start + 12, start + 13, obj.getDescendDp());
        }

        if (obj.getFNMCnt() != null) {
            Saver.saveUnsigned(buffer, start + 16, start + 17, obj.getFNMCnt());
        }

        if (obj.getASpace() != null) {
            Saver.saveSigned(buffer, start + 18, start + 19, obj.getASpace());
        }

        if (obj.getBSpace() != null) {
            Saver.saveUnsigned(buffer, start + 20, start + 21, obj.getBSpace());
        }

        if (obj.getCSpace() != null) {
            Saver.saveSigned(buffer, start + 22, start + 23, obj.getCSpace());
        }

        if (obj.getBaseOset() != null) {
            Saver.saveSigned(buffer, start + 26, start + 27, obj.getBaseOset());
        }
    }

    FNMRG _FNMRG(byte[] buffer, int pos, int stop) {
        FNMRG obj = AfplibFactory.INSTANCE.createFNMRG();
        if (pos + 1 <= stop) obj.setCharBoxWd(Data.toUnsigned(buffer, pos, pos + 1));
        if (pos + 3 <= stop) obj.setCharBoxHt(Data.toUnsigned(buffer, pos + 2, pos + 3));
        if (pos + 7 <= stop) obj.setPatDOset(Data.toUnsigned(buffer, pos + 4, pos + 7));

        return obj;
    }

    int _FNMRG(FNMRG obj, byte[] buffer, int start) {
        if (obj.getCharBoxWd() != null) {
            Saver.saveUnsigned(buffer, start, start + 1, obj.getCharBoxWd());
        }

        if (obj.getCharBoxHt() != null) {
            Saver.saveUnsigned(buffer, start + 2, start + 3, obj.getCharBoxHt());
        }

        if (obj.getPatDOset() != null) {
            Saver.saveUnsigned(buffer, start + 4, start + 7, obj.getPatDOset());
        }

        return 8;
    }

    LLERG _LLERG(byte[] buffer, int pos, int stop) {
        LLERG obj = AfplibFactory.INSTANCE.createLLERG();
        if (stop >= pos + 3) {
            triplet(obj.getTriplets(), buffer, pos + 3, stop);
        }

        if (pos + 1 <= stop) obj.setRGLength(Data.toUnsigned(buffer, pos, pos + 1));
        if (pos + 2 <= stop) obj.setRGFunct(Data.toUnsigned(buffer, pos + 2, pos + 2));

        return obj;
    }

    int _LLERG(LLERG obj, byte[] buffer, int start) {
        int length = 3;
        {
            int size = binary_triplets(buffer, start + 3, obj.getTriplets());
            length = Math.max(length, 3 + size);
        }
        obj.setRGLength(length);
        if (obj.getRGLength() != null) {
            Saver.saveUnsigned(buffer, start, start + 1, obj.getRGLength());
        }

        if (obj.getRGFunct() != null) {
            Saver.saveUnsigned(buffer, start + 2, start + 2, obj.getRGFunct());
        }

        return length;
    }

    MPSRG _MPSRG(byte[] buffer, int pos, int stop) {
        MPSRG obj = AfplibFactory.INSTANCE.createMPSRG();
        if (pos + 3 <= stop) obj.setReserved(Data.toUnsigned(buffer, pos, pos + 3));
        if (pos + 11 <= stop) obj.setPsegName(new String(buffer, pos + 4, 8, charset));

        return obj;
    }

    int _MPSRG(MPSRG obj, byte[] buffer, int start) {
        if (obj.getReserved() != null) {
            Saver.saveUnsigned(buffer, start, start + 3, obj.getReserved());
        }

        if (obj.getPsegName() != null) {
            Saver.save(buffer, start + 4, start + 11, obj.getPsegName(), charset);
        }

        return 12;
    }

    MCFRG _MCFRG(byte[] buffer, int pos, int stop) {
        MCFRG obj = AfplibFactory.INSTANCE.createMCFRG();
        if (stop >= pos + 2) {
            triplet(obj.getTriplets(), buffer, pos + 2, stop);
        }

        if (pos + 1 <= stop) obj.setRGLength(Data.toUnsigned(buffer, pos, pos + 1));

        return obj;
    }

    int _MCFRG(MCFRG obj, byte[] buffer, int start) {
        int length = 2;
        {
            int size = binary_triplets(buffer, start + 2, obj.getTriplets());
            length = Math.max(length, 2 + size);
        }
        obj.setRGLength(length);
        if (obj.getRGLength() != null) {
            Saver.saveUnsigned(buffer, start, start + 1, obj.getRGLength());
        }

        return length;
    }

    MBCRG _MBCRG(byte[] buffer, int pos, int stop) {
        MBCRG obj = AfplibFactory.INSTANCE.createMBCRG();
        if (pos + 4 <= stop) {
            triplet(obj.getTriplets(), buffer, pos + 2, pos + 4);
        }

        if (pos + 1 <= stop) obj.setRGLength(Data.toUnsigned(buffer, pos, pos + 1));

        return obj;
    }

    int _MBCRG(MBCRG obj, byte[] buffer, int start) {
        int length = 2;
        {
            int size = binary_triplets(buffer, start + 2, obj.getTriplets());
            length = Math.max(length, 2 + size);
        }
        obj.setRGLength(length);
        if (obj.getRGLength() != null) {
            Saver.saveUnsigned(buffer, start, start + 1, obj.getRGLength());
        }

        return length;
    }

    MCARG _MCARG(byte[] buffer, int pos, int stop) {
        MCARG obj = AfplibFactory.INSTANCE.createMCARG();
        if (stop >= pos + 2) {
            triplet(obj.getTriplets(), buffer, pos + 2, stop);
        }

        if (pos + 1 <= stop) obj.setRGLength(Data.toUnsigned(buffer, pos, pos + 1));

        return obj;
    }

    int _MCARG(MCARG obj, byte[] buffer, int start) {
        int length = 2;
        {
            int size = binary_triplets(buffer, start + 2, obj.getTriplets());
            length = Math.max(length, 2 + size);
        }
        obj.setRGLength(length);
        if (obj.getRGLength() != null) {
            Saver.saveUnsigned(buffer, start, start + 1, obj.getRGLength());
        }

        return length;
    }

    MCDRG _MCDRG(byte[] buffer, int pos, int stop) {
        MCDRG obj = AfplibFactory.INSTANCE.createMCDRG();
        if (pos + 4 <= stop) {
            triplet(obj.getTriplets(), buffer, pos + 2, pos + 4);
        }

        if (pos + 1 <= stop) obj.setRGLength(Data.toUnsigned(buffer, pos, pos + 1));

        return obj;
    }

    int _MCDRG(MCDRG obj, byte[] buffer, int start) {
        int length = 2;
        {
            int size = binary_triplets(buffer, start + 2, obj.getTriplets());
            length = Math.max(length, 2 + size);
        }
        obj.setRGLength(length);
        if (obj.getRGLength() != null) {
            Saver.saveUnsigned(buffer, start, start + 1, obj.getRGLength());
        }

        return length;
    }

    MDRRG _MDRRG(byte[] buffer, int pos, int stop) {
        MDRRG obj = AfplibFactory.INSTANCE.createMDRRG();
        if (stop >= pos + 2) {
            triplet(obj.getTriplets(), buffer, pos + 2, stop);
        }

        if (pos + 1 <= stop) obj.setRGLength(Data.toUnsigned(buffer, pos, pos + 1));

        return obj;
    }

    int _MDRRG(MDRRG obj, byte[] buffer, int start) {
        int length = 2;
        {
            int size = binary_triplets(buffer, start + 2, obj.getTriplets());
            length = Math.max(length, 2 + size);
        }
        obj.setRGLength(length);
        if (obj.getRGLength() != null) {
            Saver.saveUnsigned(buffer, start, start + 1, obj.getRGLength());
        }

        return length;
    }

    MGORG _MGORG(byte[] buffer, int pos, int stop) {
        MGORG obj = AfplibFactory.INSTANCE.createMGORG();
        if (stop >= pos + 2) {
            triplet(obj.getTriplets(), buffer, pos + 2, stop);
        }

        if (pos + 1 <= stop) obj.setRGLength(Data.toUnsigned(buffer, pos, pos + 1));

        return obj;
    }

    int _MGORG(MGORG obj, byte[] buffer, int start) {
        int length = 2;
        {
            int size = binary_triplets(buffer, start + 2, obj.getTriplets());
            length = Math.max(length, 2 + size);
        }
        obj.setRGLength(length);
        if (obj.getRGLength() != null) {
            Saver.saveUnsigned(buffer, start, start + 1, obj.getRGLength());
        }

        return length;
    }

    MIORG _MIORG(byte[] buffer, int pos, int stop) {
        MIORG obj = AfplibFactory.INSTANCE.createMIORG();
        if (stop >= pos + 2) {
            triplet(obj.getTriplets(), buffer, pos + 2, stop);
        }

        if (pos + 1 <= stop) obj.setRGLength(Data.toUnsigned(buffer, pos, pos + 1));

        return obj;
    }

    int _MIORG(MIORG obj, byte[] buffer, int start) {
        int length = 2;
        {
            int size = binary_triplets(buffer, start + 2, obj.getTriplets());
            length = Math.max(length, 2 + size);
        }
        obj.setRGLength(length);
        if (obj.getRGLength() != null) {
            Saver.saveUnsigned(buffer, start, start + 1, obj.getRGLength());
        }

        return length;
    }

    MMDRG _MMDRG(byte[] buffer, int pos, int stop) {
        MMDRG obj = AfplibFactory.INSTANCE.createMMDRG();
        if (stop >= pos + 2) {
            triplet(obj.getTriplets(), buffer, pos + 2, stop);
        }

        if (pos + 1 <= stop) obj.setRGLength(Data.toUnsigned(buffer, pos, pos + 1));

        return obj;
    }

    int _MMDRG(MMDRG obj, byte[] buffer, int start) {
        int length = 2;
        {
            int size = binary_triplets(buffer, start + 2, obj.getTriplets());
            length = Math.max(length, 2 + size);
        }
        obj.setRGLength(length);
        if (obj.getRGLength() != null) {
            Saver.saveUnsigned(buffer, start, start + 1, obj.getRGLength());
        }

        return length;
    }

    MMTRG _MMTRG(byte[] buffer, int pos, int stop) {
        MMTRG obj = AfplibFactory.INSTANCE.createMMTRG();
        if (stop >= pos + 2) {
            triplet(obj.getTriplets(), buffer, pos + 2, stop);
        }

        if (pos + 1 <= stop) obj.setRGLength(Data.toUnsigned(buffer, pos, pos + 1));

        return obj;
    }

    int _MMTRG(MMTRG obj, byte[] buffer, int start) {
        int length = 2;
        {
            int size = binary_triplets(buffer, start + 2, obj.getTriplets());
            length = Math.max(length, 2 + size);
        }
        obj.setRGLength(length);
        if (obj.getRGLength() != null) {
            Saver.saveUnsigned(buffer, start, start + 1, obj.getRGLength());
        }

        return length;
    }

    MPGRG _MPGRG(byte[] buffer, int pos, int stop) {
        MPGRG obj = AfplibFactory.INSTANCE.createMPGRG();
        if (stop >= pos + 2) {
            triplet(obj.getTriplets(), buffer, pos + 2, stop);
        }

        if (pos + 1 <= stop) obj.setRGLength(Data.toUnsigned(buffer, pos, pos + 1));

        return obj;
    }

    int _MPGRG(MPGRG obj, byte[] buffer, int start) {
        int length = 2;
        {
            int size = binary_triplets(buffer, start + 2, obj.getTriplets());
            length = Math.max(length, 2 + size);
        }
        obj.setRGLength(length);
        if (obj.getRGLength() != null) {
            Saver.saveUnsigned(buffer, start, start + 1, obj.getRGLength());
        }

        return length;
    }

    MPORG _MPORG(byte[] buffer, int pos, int stop) {
        MPORG obj = AfplibFactory.INSTANCE.createMPORG();
        if (stop >= pos + 2) {
            triplet(obj.getTriplets(), buffer, pos + 2, stop);
        }

        if (pos + 1 <= stop) obj.setRGLength(Data.toUnsigned(buffer, pos, pos + 1));

        return obj;
    }

    int _MPORG(MPORG obj, byte[] buffer, int start) {
        int length = 2;
        {
            int size = binary_triplets(buffer, start + 2, obj.getTriplets());
            length = Math.max(length, 2 + size);
        }
        obj.setRGLength(length);
        if (obj.getRGLength() != null) {
            Saver.saveUnsigned(buffer, start, start + 1, obj.getRGLength());
        }

        return length;
    }

    PPORG _PPORG(byte[] buffer, int pos, int stop) {
        PPORG obj = AfplibFactory.INSTANCE.createPPORG();
        if (stop >= pos + 12) {
            triplet(obj.getTriplets(), buffer, pos + 12, stop);
        }

        if (pos + 1 <= stop) obj.setRGLength(Data.toUnsigned(buffer, pos, pos + 1));
        if (pos + 2 <= stop) obj.setObjType(Data.toUnsigned(buffer, pos + 2, pos + 2));
        if (pos + 5 <= stop) obj.setProcFlgs(Data.toUnsigned(buffer, pos + 5, pos + 5));
        if (pos + 8 <= stop) obj.setXocaOset(Data.toSigned(buffer, pos + 6, pos + 8));
        if (pos + 11 <= stop) obj.setYocaOset(Data.toSigned(buffer, pos + 9, pos + 11));

        return obj;
    }

    int _PPORG(PPORG obj, byte[] buffer, int start) {
        int length = 12;
        {
            int size = binary_triplets(buffer, start + 12, obj.getTriplets());
            length = Math.max(length, 12 + size);
        }
        obj.setRGLength(length);
        if (obj.getRGLength() != null) {
            Saver.saveUnsigned(buffer, start, start + 1, obj.getRGLength());
        }

        if (obj.getObjType() != null) {
            Saver.saveUnsigned(buffer, start + 2, start + 2, obj.getObjType());
        }

        if (obj.getProcFlgs() != null) {
            Saver.saveUnsigned(buffer, start + 5, start + 5, obj.getProcFlgs());
        }

        if (obj.getXocaOset() != null) {
            Saver.saveSigned(buffer, start + 6, start + 8, obj.getXocaOset());
        }

        if (obj.getYocaOset() != null) {
            Saver.saveSigned(buffer, start + 9, start + 11, obj.getYocaOset());
        }

        return length;
    }

    PGPRG _PGPRG(byte[] buffer, int pos, int stop) {
        PGPRG obj = AfplibFactory.INSTANCE.createPGPRG();
        if (pos <= stop) obj.setRGLength(Data.toUnsigned(buffer, pos, pos));
        if (pos + 3 <= stop) obj.setXmOset(Data.toSigned(buffer, pos + 1, pos + 3));
        if (pos + 6 <= stop) obj.setYmOset(Data.toSigned(buffer, pos + 4, pos + 6));
        if (pos + 8 <= stop) obj.setPGorient(Data.toUnsigned(buffer, pos + 7, pos + 8));
        if (pos + 9 <= stop) obj.setSHside(Data.toUnsigned(buffer, pos + 9, pos + 9));
        if (stop >= pos + 10) {
            obj.setPgFlgs(Data.toUnsigned(buffer, pos + 10, pos + 10));
        }

        if (stop >= pos + 11) {
            obj.setPMCid(Data.toUnsigned(buffer, pos + 11, pos + 11));
        }

        return obj;
    }

    int _PGPRG(PGPRG obj, byte[] buffer, int start) {
        int length = 10;
        if (obj.getPgFlgs() != null) {
            length = 11;
        }

        if (obj.getPMCid() != null) {
            length = 12;
        }
        obj.setRGLength(length);
        if (obj.getRGLength() != null) {
            Saver.saveUnsigned(buffer, start, start, obj.getRGLength());
        }

        if (obj.getXmOset() != null) {
            Saver.saveSigned(buffer, start + 1, start + 3, obj.getXmOset());
        }

        if (obj.getYmOset() != null) {
            Saver.saveSigned(buffer, start + 4, start + 6, obj.getYmOset());
        }

        if (obj.getPGorient() != null) {
            Saver.saveUnsigned(buffer, start + 7, start + 8, obj.getPGorient());
        }

        if (obj.getSHside() != null) {
            Saver.saveUnsigned(buffer, start + 9, start + 9, obj.getSHside());
        }

        if (obj.getPgFlgs() != null) {
            Saver.saveUnsigned(buffer, start + 10, start + 10, obj.getPgFlgs());
        }

        if (obj.getPMCid() != null) {
            Saver.saveUnsigned(buffer, start + 11, start + 11, obj.getPMCid());

        }

        return length;
    }

    MCCRG _MCCRG(byte[] buffer, int pos, int stop) {
        MCCRG obj = AfplibFactory.INSTANCE.createMCCRG();
        if (pos + 1 <= stop) obj.setStartnum(Data.toUnsigned(buffer, pos, pos + 1));
        if (pos + 3 <= stop) obj.setStopnum(Data.toUnsigned(buffer, pos + 2, pos + 3));
        if (pos + 5 <= stop) obj.setMMCid(Data.toUnsigned(buffer, pos + 5, pos + 5));

        return obj;
    }

    int _MCCRG(MCCRG obj, byte[] buffer, int start) {
        if (obj.getStartnum() != null) {
            Saver.saveUnsigned(buffer, start, start + 1, obj.getStartnum());
        }

        if (obj.getStopnum() != null) {
            Saver.saveUnsigned(buffer, start + 2, start + 3, obj.getStopnum());
        }

        if (obj.getMMCid() != null) {
            Saver.saveUnsigned(buffer, start + 5, start + 5, obj.getMMCid());
        }

        return 6;
    }

    MMORG _MMORG(byte[] buffer, int pos, int stop) {
        MMORG obj = AfplibFactory.INSTANCE.createMMORG();
        if (pos <= stop) obj.setOVLid(Data.toUnsigned(buffer, pos, pos));
        if (pos + 1 <= stop) obj.setFlags(Data.toUnsigned(buffer, pos + 1, pos + 1));
        if (pos + 11 <= stop) obj.setOVLname(new String(buffer, pos + 4, 8, charset));

        return obj;
    }

    int _MMORG(MMORG obj, byte[] buffer, int start) {
        if (obj.getOVLid() != null) {
            Saver.saveUnsigned(buffer, start, start, obj.getOVLid());
        }

        if (obj.getFlags() != null) {
            Saver.saveUnsigned(buffer, start + 1, start + 1, obj.getFlags());
        }

        if (obj.getOVLname() != null) {
            Saver.save(buffer, start + 4, start + 11, obj.getOVLname(), charset);
        }

        return 12;
    }

    BandImageRG _BandImageRG(byte[] buffer, int pos, int stop) {
        BandImageRG obj = AfplibFactory.INSTANCE.createBandImageRG();
        if (pos <= stop) obj.setBITCNT(Data.toUnsigned(buffer, pos, pos));

        return obj;
    }

    int _BandImageRG(BandImageRG obj, byte[] buffer, int start) {
        if (obj.getBITCNT() != null) {
            Saver.saveUnsigned(buffer, start, start, obj.getBITCNT());
        }

        return 1;
    }

    MCF1RG _MCF1RG(byte[] buffer, int pos, int stop) {
        MCF1RG obj = AfplibFactory.INSTANCE.createMCF1RG();
        if (pos <= stop) obj.setCFLid(Data.toUnsigned(buffer, pos, pos));
        if (pos + 2 <= stop) obj.setSectid(Data.toUnsigned(buffer, pos + 2, pos + 2));
        if (pos + 11 <= stop) obj.setCFName(new String(buffer, pos + 4, 8, charset));
        if (pos + 19 <= stop) obj.setCPName(new String(buffer, pos + 12, 8, charset));
        if (pos + 27 <= stop) obj.setFCSName(new String(buffer, pos + 20, 8, charset));
        if (stop >= pos + 29) {
            obj.setCharRot(Data.toUnsigned(buffer, pos + 28, pos + 29));
        }

        return obj;
    }

    int _MCF1RG(MCF1RG obj, byte[] buffer, int start) {
        int length = 28;
        if (obj.getCharRot() != null) {
            length = 30;
        }

        if (obj.getCFLid() != null) {
            Saver.saveUnsigned(buffer, start, start, obj.getCFLid());
        }

        if (obj.getSectid() != null) {
            Saver.saveUnsigned(buffer, start + 2, start + 2, obj.getSectid());
        }

        if (obj.getCFName() != null) {
            Saver.save(buffer, start + 4, start + 11, obj.getCFName(), charset);
        }

        if (obj.getCPName() != null) {
            Saver.save(buffer, start + 12, start + 19, obj.getCPName(), charset);
        }

        if (obj.getFCSName() != null) {
            Saver.save(buffer, start + 20, start + 27, obj.getFCSName(), charset);
        }

        if (obj.getCharRot() != null) {
            Saver.saveUnsigned(buffer, start + 28, start + 29, obj.getCharRot());
        }

        return length;
    }

    MMCRG _MMCRG(byte[] buffer, int pos, int stop) {
        MMCRG obj = AfplibFactory.INSTANCE.createMMCRG();
        if (pos <= stop) obj.setKey(Data.toUnsigned(buffer, pos, pos));
        if (pos + 1 <= stop) obj.setValue(Data.toUnsigned(buffer, pos + 1, pos + 1));

        return obj;
    }

    int _MMCRG(MMCRG obj, byte[] buffer, int start) {
        if (obj.getKey() != null) {
            Saver.saveUnsigned(buffer, start, start, obj.getKey());
        }

        if (obj.getValue() != null) {
            Saver.saveUnsigned(buffer, start + 1, start + 1, obj.getValue());
        }

        return 2;
    }

    FNORG _FNORG(byte[] buffer, int pos, int stop) {
        FNORG obj = AfplibFactory.INSTANCE.createFNORG();
        if (pos + 1 <= stop) obj.setReserved(Data.toUnsigned(buffer, pos, pos + 1));
        if (pos + 3 <= stop) obj.setCharRot(Data.toUnsigned(buffer, pos + 2, pos + 3));
        if (pos + 5 <= stop) obj.setMaxBOset(Data.toSigned(buffer, pos + 4, pos + 5));
        if (pos + 7 <= stop) obj.setMaxCharInc(Data.toUnsigned(buffer, pos + 6, pos + 7));
        if (pos + 9 <= stop) obj.setSpCharInc(Data.toUnsigned(buffer, pos + 8, pos + 9));
        if (pos + 11 <= stop) obj.setMaxBExt(Data.toUnsigned(buffer, pos + 10, pos + 11));
        if (pos + 12 <= stop) obj.setOrntFlgs(Data.toUnsigned(buffer, pos + 12, pos + 12));
        if (pos + 13 <= stop) obj.setReserved2(Data.toUnsigned(buffer, pos + 13, pos + 13));
        if (pos + 15 <= stop) obj.setEmSpInc(Data.toUnsigned(buffer, pos + 14, pos + 15));
        if (pos + 17 <= stop) obj.setReserved3(Data.toUnsigned(buffer, pos + 16, pos + 17));
        if (pos + 19 <= stop) obj.setFigSpInc(Data.toUnsigned(buffer, pos + 18, pos + 19));
        if (pos + 21 <= stop) obj.setNomCharInc(Data.toUnsigned(buffer, pos + 20, pos + 21));
        if (pos + 23 <= stop) obj.setDefBInc(Data.toUnsigned(buffer, pos + 22, pos + 23));
        if (pos + 25 <= stop) obj.setMinASp(Data.toSigned(buffer, pos + 24, pos + 25));

        return obj;
    }

    int _FNORG(FNORG obj, byte[] buffer, int start) {
        Arrays.fill(buffer, start, start + 2, (byte) 0);
        buffer[start + 13] = 0;
        Arrays.fill(buffer, start + 16, start + 18, (byte) 0);

        if (obj.getCharRot() != null) {
            Saver.saveUnsigned(buffer, start + 2, start + 3, obj.getCharRot());
        }

        if (obj.getMaxBOset() != null) {
            Saver.saveSigned(buffer, start + 4, start + 5, obj.getMaxBOset());
        }

        if (obj.getMaxCharInc() != null) {
            Saver.saveUnsigned(buffer, start + 6, start + 7, obj.getMaxCharInc());
        }

        if (obj.getSpCharInc() != null) {
            Saver.saveUnsigned(buffer, start + 8, start + 9, obj.getSpCharInc());
        }

        if (obj.getMaxBExt() != null) {
            Saver.saveUnsigned(buffer, start + 10, start + 11, obj.getMaxBExt());
        }

        if (obj.getOrntFlgs() != null) {
            Saver.saveUnsigned(buffer, start + 12, start + 12, obj.getOrntFlgs() & ~0x10);
        }

        if (obj.getEmSpInc() != null) {
            Saver.saveUnsigned(buffer, start + 14, start + 15, obj.getEmSpInc());
        }

        if (obj.getFigSpInc() != null) {
            Saver.saveUnsigned(buffer, start + 18, start + 19, obj.getFigSpInc());
        }

        if (obj.getNomCharInc() != null) {
            Saver.saveUnsigned(buffer, start + 20, start + 21, obj.getNomCharInc());
        }

        if (obj.getDefBInc() != null) {
            Saver.saveUnsigned(buffer, start + 22, start + 23, obj.getDefBInc());
        }

        if (obj.getMinASp() != null) {
            Saver.saveSigned(buffer, start + 24, start + 25, obj.getMinASp());
        }

        return FNO_GROUP_LENGTH;
    }

    FNPRG _FNPRG(byte[] buffer, int pos, int stop) {
        FNPRG obj = AfplibFactory.INSTANCE.createFNPRG();
        if (pos + 1 <= stop) obj.setReserved(Data.toUnsigned(buffer, pos, pos + 1));
        if (pos + 3 <= stop) obj.setLcHeight(Data.toSigned(buffer, pos + 2, pos + 3));
        if (pos + 5 <= stop) obj.setCapMHt(Data.toSigned(buffer, pos + 4, pos + 5));
        if (pos + 7 <= stop) obj.setMaxAscHt(Data.toSigned(buffer, pos + 6, pos + 7));
        if (pos + 9 <= stop) obj.setMaxDesDp(Data.toSigned(buffer, pos + 8, pos + 9));
        if (pos + 14 <= stop) obj.setReserved2(Arrays.copyOfRange(buffer, pos + 10, pos + 14 + 1));
        if (pos + 15 <= stop) obj.setRetired(Data.toUnsigned(buffer, pos + 15, pos + 15));
        if (pos + 16 <= stop) obj.setReserved3(Data.toUnsigned(buffer, pos + 16, pos + 16));
        if (pos + 18 <= stop) obj.setUscoreWd(Data.toUnsigned(buffer, pos + 17, pos + 18));
        if (pos + 19 <= stop) obj.setUscoreWdf(Data.toUnsigned(buffer, pos + 19, pos + 19));
        if (pos + 21 <= stop) obj.setUscorePos(Data.toSigned(buffer, pos + 20, pos + 21));

        return obj;
    }

    int _FNPRG(FNPRG obj, byte[] buffer, int start) {
        Arrays.fill(buffer, start, start + 2, (byte) 0);
        Arrays.fill(buffer, start + 10, start + 17, (byte) 0);
        buffer[start + 15] = 1;
        buffer[start + 19] = 0;

        if (obj.getLcHeight() != null) {
            Saver.saveSigned(buffer, start + 2, start + 3, obj.getLcHeight());
        }

        if (obj.getCapMHt() != null) {
            Saver.saveSigned(buffer, start + 4, start + 5, obj.getCapMHt());
        }

        if (obj.getMaxAscHt() != null) {
            Saver.saveSigned(buffer, start + 6, start + 7, obj.getMaxAscHt());
        }

        if (obj.getMaxDesDp() != null) {
            Saver.saveSigned(buffer, start + 8, start + 9, obj.getMaxDesDp());
        }

        if (obj.getUscoreWd() != null) {
            Saver.saveUnsigned(buffer, start + 17, start + 18, obj.getUscoreWd());
        }

        if (obj.getUscorePos() != null) {
            Saver.saveSigned(buffer, start + 20, start + 21, obj.getUscorePos());
        }

        return FNP_GROUP_LENGTH;
    }

    TileTOCRG _TileTOCRG(byte[] buffer, int pos, int stop) {
        TileTOCRG obj = AfplibFactory.INSTANCE.createTileTOCRG();
        if (pos + 3 <= stop) obj.setXOFFSET(Data.toUnsigned(buffer, pos, pos + 3));
        if (pos + 7 <= stop) obj.setYOFFSET(Data.toUnsigned(buffer, pos + 4, pos + 7));
        if (pos + 11 <= stop) obj.setTHSIZE(Data.toUnsigned(buffer, pos + 8, pos + 11));
        if (pos + 15 <= stop) obj.setTVSIZE(Data.toUnsigned(buffer, pos + 12, pos + 15));
        if (pos + 16 <= stop) obj.setRELRES(Data.toUnsigned(buffer, pos + 16, pos + 16));
        if (pos + 17 <= stop) obj.setCOMPR(Data.toUnsigned(buffer, pos + 17, pos + 17));
        if (pos + 25 <= stop) obj.setDATAPOS(ByteBuffer.wrap(buffer).getLong(pos + 18));

        return obj;
    }

    int _TileTOCRG(TileTOCRG obj, byte[] buffer, int start) {
        if (obj.getXOFFSET() != null) {
            Saver.saveUnsigned(buffer, start, start + 3, obj.getXOFFSET());
        }

        if (obj.getYOFFSET() != null) {
            Saver.saveUnsigned(buffer, start + 4, start + 7, obj.getYOFFSET());
        }

        if (obj.getTHSIZE() != null) {
            Saver.saveUnsigned(buffer, start + 8, start + 11, obj.getTHSIZE());
        }

        if (obj.getTVSIZE() != null) {
            Saver.saveUnsigned(buffer, start + 12, start + 15, obj.getTVSIZE());
        }

        if (obj.getRELRES() != null) {
            Saver.saveUnsigned(buffer, start + 16, start + 16, obj.getRELRES());
        }

        if (obj.getCOMPR() != null) {
            Saver.saveUnsigned(buffer, start + 17, start + 17, obj.getCOMPR());
        }

        if (obj.getDATAPOS() != null) {
            ByteBuffer.wrap(buffer).putLong(start + 18, obj.getDATAPOS());
        }

        return 26;
    }

    SamplingRatiosRG _SamplingRatiosRG(byte[] buffer, int pos, int stop) {
        SamplingRatiosRG obj = AfplibFactory.INSTANCE.createSamplingRatiosRG();
        if (pos <= stop) obj.setHSAMPLE(Data.toUnsigned(buffer, pos, pos));
        if (pos + 1 <= stop) obj.setVSAMPLE(Data.toUnsigned(buffer, pos + 1, pos + 1));

        return obj;
    }

    int _SamplingRatiosRG(SamplingRatiosRG obj, byte[] buffer, int start) {
        if (obj.getHSAMPLE() != null) {
            Saver.saveUnsigned(buffer, start, start, obj.getHSAMPLE());
        }

        if (obj.getVSAMPLE() != null) {
            Saver.saveUnsigned(buffer, start + 1, start + 1, obj.getVSAMPLE());
        }

        return 2;
    }

    ExternalAlgorithmRG _ExternalAlgorithmRG(byte[] buffer, int pos, int stop) {
        ExternalAlgorithmRG obj = AfplibFactory.INSTANCE.createExternalAlgorithmRG();
        if (pos <= stop) obj.setDIRCTN(Data.toUnsigned(buffer, pos, pos));
        if (pos + 1 <= stop) obj.setPADBDRY(Data.toUnsigned(buffer, pos + 1, pos + 1));
        if (pos + 2 <= stop) obj.setPADALMT(Data.toUnsigned(buffer, pos + 2, pos + 2));

        return obj;
    }

    int _ExternalAlgorithmRG(ExternalAlgorithmRG obj, byte[] buffer, int start) {
        if (obj.getDIRCTN() != null) {
            Saver.saveUnsigned(buffer, start, start, obj.getDIRCTN());
        }

        if (obj.getPADBDRY() != null) {
            Saver.saveUnsigned(buffer, start + 1, start + 1, obj.getPADBDRY());
        }

        if (obj.getPADALMT() != null) {
            Saver.saveUnsigned(buffer, start + 2, start + 2, obj.getPADALMT());
        }

        return 3;
    }

    FNNRG _FNNRG(byte[] buffer, int pos, int stop) {
        FNNRG obj = AfplibFactory.INSTANCE.createFNNRG();
        if (pos + 7 <= stop) obj.setGCGID(new String(buffer, pos, 8, charset));
        if (pos + 11 <= stop) obj.setTSOffset(Data.toUnsigned(buffer, pos + 8, pos + 11));

        return obj;
    }

    int _FNNRG(FNNRG obj, byte[] buffer, int start) {
        if (obj.getGCGID() != null) {
            Saver.save(buffer, start, start + 7, obj.getGCGID(), charset);
        }

        if (obj.getTSOffset() != null) {
            Saver.saveUnsigned(buffer, start + 8, start + 11, obj.getTSOffset());
        }

        return 12;
    }

    FNNRG2 _FNNRG2(byte[] buffer, int pos, int stop) {
        FNNRG2 obj = AfplibFactory.INSTANCE.createFNNRG2();
        if (stop >= pos) {
            obj.setTSIDLen(Data.toUnsigned(buffer, pos, pos));
        }

        if (stop >= pos + 1) {
            obj.setTSID(Arrays.copyOfRange(buffer, pos + 1, stop + 1));
        }

        return obj;
    }

    int _FNNRG2(FNNRG2 obj, byte[] buffer, int start) {
        int length = 0;
        if (obj.getTSIDLen() != null) {
            length = 1;
        }

        if (obj.getTSIDLen() != null) {
            Saver.saveUnsigned(buffer, start, start, obj.getTSIDLen());
        }

        if (obj.getTSID() != null) {
            {
                int size = Saver.save(buffer, start + 1, obj.getTSID());
                length = Math.max(length, 1 + size);
            }
        }

        return length;
    }

    MSURG _MSURG(byte[] buffer, int pos, int stop) {
        MSURG obj = AfplibFactory.INSTANCE.createMSURG();
        if (pos + 7 <= stop) obj.setSUPname(new String(buffer, pos, 8, charset));
        if (pos + 8 <= stop) obj.setReserved(Arrays.copyOfRange(buffer, pos + 8, pos + 8 + 1));
        if (pos + 9 <= stop) obj.setSUPid(Data.toUnsigned(buffer, pos + 9, pos + 9));

        return obj;
    }

    int _MSURG(MSURG obj, byte[] buffer, int start) {
        if (obj.getSUPname() != null) {
            Saver.save(buffer, start, start + 7, obj.getSUPname(), charset);
        }

        if (obj.getReserved() != null) {
            Saver.save(buffer, start + 8, start + 8, obj.getReserved());
        }

        if (obj.getSUPid() != null) {
            Saver.saveUnsigned(buffer, start + 9, start + 9, obj.getSUPid());
        }

        return 10;
    }

    int binary_triplets(byte[] buffer, int bstart, List<Triplet> triplets) {
        int start = bstart;
        for (Triplet m : triplets) {
            int length = 0;
            switch (m) {
                case AttributeQualifier obj -> {
                    m.setTripletId(128);
                    length = 10;
                    if (obj.getSeqNum() != null) {
                        Saver.saveUnsigned(buffer, start + 2, start + 5, obj.getSeqNum());
                    }

                    if (obj.getLevNum() != null) {
                        Saver.saveUnsigned(buffer, start + 6, start + 9, obj.getLevNum());
                    }

                    buffer[start] = Data.toUnsignedByte(length)[0];
                    buffer[start + 1] = Data.toUnsignedByte(128)[0];
                }

                case AttributeValue obj -> {
                    m.setTripletId(54);
                    length = 4;
                    if (obj.getReserved0() != null) {
                        Saver.saveUnsigned(buffer, start + 2, start + 3, obj.getReserved0());
                    }

                    if (obj.getAttVal() != null) {
                        {
                            int size = Saver.save(buffer, start + 4, obj.getAttVal(), charset);
                            length = Math.max(length, 4 + size);
                        }
                    }

                    buffer[start] = Data.toUnsignedByte(length)[0];
                    buffer[start + 1] = Data.toUnsignedByte(54)[0];
                }

                case CGCSGID obj -> {
                    m.setTripletId(1);
                    length = 6;
                    if (obj.getGCSGID() != null) {
                        Saver.saveUnsigned(buffer, start + 2, start + 3, obj.getGCSGID());
                    }

                    if (obj.getCPGID() != null) {
                        Saver.saveUnsigned(buffer, start + 4, start + 5, obj.getCPGID());
                    }

                    buffer[start] = Data.toUnsignedByte(length)[0];
                    buffer[start + 1] = Data.toUnsignedByte(1)[0];
                    charset = CodepageHelper.getCharset(obj.getCPGID(), obj.getGCSGID());
                }

                case CRCResourceManagement obj -> {
                    m.setTripletId(99);
                    length = 6;
                    if (obj.getFmtQual() != null) {
                        Saver.saveUnsigned(buffer, start + 2, start + 2, obj.getFmtQual());
                    }

                    if (obj.getRMValue() != null) {
                        Saver.saveUnsigned(buffer, start + 3, start + 5, obj.getRMValue());
                    }

                    if (obj.getResClassFlg() != null) {
                        Saver.saveUnsigned(buffer, start + 5, start + 5, obj.getResClassFlg());
                    }

                    buffer[start] = Data.toUnsignedByte(length)[0];
                    buffer[start + 1] = Data.toUnsignedByte(99)[0];
                }

                case CharacterRotation obj -> {
                    m.setTripletId(38);
                    length = 4;
                    if (obj.getCharRot() != null) {
                        Saver.saveUnsigned(buffer, start + 2, start + 3, obj.getCharRot());
                    }

                    buffer[start] = Data.toUnsignedByte(length)[0];
                    buffer[start + 1] = Data.toUnsignedByte(38)[0];
                }

                case ColorSpecification obj -> {
                    m.setTripletId(78);
                    length = 12;
                    if (obj.getColSpce() != null) {
                        Saver.saveUnsigned(buffer, start + 3, start + 3, obj.getColSpce());
                    }

                    if (obj.getColSize1() != null) {
                        Saver.saveUnsigned(buffer, start + 8, start + 8, obj.getColSize1());
                    }

                    if (obj.getColSize2() != null) {
                        Saver.saveUnsigned(buffer, start + 9, start + 9, obj.getColSize2());
                    }

                    if (obj.getColSize3() != null) {
                        Saver.saveUnsigned(buffer, start + 10, start + 10, obj.getColSize3());
                    }

                    if (obj.getColSize4() != null) {
                        Saver.saveUnsigned(buffer, start + 11, start + 11, obj.getColSize4());
                    }

                    if (obj.getColor() != null) {
                        {
                            int size = Saver.save(buffer, start + 12, obj.getColor());
                            length = Math.max(length, 12 + size);
                        }
                    }

                    buffer[start] = Data.toUnsignedByte(length)[0];
                    buffer[start + 1] = Data.toUnsignedByte(78)[0];
                }

                case Comment obj -> {
                    m.setTripletId(101);
                    if (obj.getComment() != null) {
                        {
                            int size = Saver.save(buffer, start + 2, obj.getComment(), charset);
                            length = Math.max(length, 2 + size);
                        }
                    }

                    if (length == 0) length = 2;
                    buffer[start] = Data.toUnsignedByte(length)[0];
                    buffer[start + 1] = Data.toUnsignedByte(101)[0];
                }

                case DataObjectFontDescriptor obj -> {
                    m.setTripletId(139);
                    length = 16;
                    if (obj.getDOFtFlgs() != null) {
                        Saver.saveUnsigned(buffer, start + 2, start + 2, obj.getDOFtFlgs());
                    }

                    if (obj.getFontTech() != null) {
                        Saver.saveUnsigned(buffer, start + 3, start + 3, obj.getFontTech());
                    }

                    if (obj.getVFS() != null) {
                        Saver.saveUnsigned(buffer, start + 4, start + 5, obj.getVFS());
                    }

                    if (obj.getHFS() != null) {
                        Saver.saveUnsigned(buffer, start + 6, start + 7, obj.getHFS());
                    }

                    if (obj.getCharRot() != null) {
                        Saver.saveUnsigned(buffer, start + 8, start + 9, obj.getCharRot());
                    }

                    if (obj.getEncEnv() != null) {
                        Saver.saveUnsigned(buffer, start + 10, start + 11, obj.getEncEnv());
                    }

                    if (obj.getEncID() != null) {
                        Saver.saveUnsigned(buffer, start + 12, start + 13, obj.getEncID());
                    }

                    if (obj.getReserved() != null) {
                        Saver.save(buffer, start + 14, start + 15, obj.getReserved());
                    }

                    buffer[start] = Data.toUnsignedByte(length)[0];
                    buffer[start + 1] = Data.toUnsignedByte(139)[0];
                }

                case DescriptorPosition obj -> {
                    m.setTripletId(67);
                    length = 3;
                    if (obj.getDesPosID() != null) {
                        Saver.saveUnsigned(buffer, start + 2, start + 2, obj.getDesPosID());
                    }

                    buffer[start] = Data.toUnsignedByte(length)[0];
                    buffer[start + 1] = Data.toUnsignedByte(67)[0];
                }

                case EncodingSchemeID obj -> {
                    m.setTripletId(80);
                    length = 4;
                    if (obj.getESidUD() != null) {
                        length = 6;
                    }

                    if (obj.getESidCP() != null) {
                        Saver.saveUnsigned(buffer, start + 2, start + 3, obj.getESidCP());
                    }

                    if (obj.getESidUD() != null) {
                        Saver.saveUnsigned(buffer, start + 4, start + 5, obj.getESidUD());
                    }

                    buffer[start] = Data.toUnsignedByte(length)[0];
                    buffer[start + 1] = Data.toUnsignedByte(80)[0];
                }

                case FontResolution obj -> {
                    m.setTripletId(132);
                    length = 6;
                    if (obj.getMetTech() != null) {
                        Saver.saveUnsigned(buffer, start + 2, start + 2, obj.getMetTech());
                    }

                    if (obj.getRPuBase() != null) {
                        Saver.saveUnsigned(buffer, start + 3, start + 3, obj.getRPuBase());
                    }

                    if (obj.getRPUnits() != null) {
                        Saver.saveUnsigned(buffer, start + 4, start + 5, obj.getRPUnits());
                    }

                    buffer[start] = Data.toUnsignedByte(length)[0];
                    buffer[start + 1] = Data.toUnsignedByte(132)[0];
                }

                case FullyQualifiedName obj -> {
                    m.setTripletId(2);
                    length = 4;
                    if (obj.getFQNType() != null) {
                        Saver.saveUnsigned(buffer, start + 2, start + 2, obj.getFQNType());
                    }

                    if (obj.getFQNFormat() != null) {
                        Saver.saveUnsigned(buffer, start + 3, start + 3, obj.getFQNFormat());
                    }

                    if (obj.getFQName() != null) {
                        if (obj.getFQNType()
                                == FullyQualifiedNameFQNType
                                .CONST_DATA_OBJECT_INTERNAL_RESOURCE_REFERENCE_VALUE) {
                            int lid = Integer.parseInt(obj.getFQName());
                            Saver.saveUnsigned(buffer, start + 4, start + 4, lid);
                            length = 5;
                        } else {
                            int size = Saver.save(buffer, start + 4, obj.getFQName(), charset);
                            length = Math.max(length, 4 + size);
                        }
                    }

                    buffer[start] = Data.toUnsignedByte(length)[0];
                    buffer[start + 1] = Data.toUnsignedByte(2)[0];
                }

                case LocalDateAndTimeStamp obj -> {
                    m.setTripletId(98);
                    length = 17;
                    if (obj.getStampType() != null) {
                        Saver.saveUnsigned(buffer, start + 2, start + 2, obj.getStampType());
                    }

                    if (obj.getTHunYear() != null) {
                        Saver.saveUnsigned(buffer, start + 3, start + 3, obj.getTHunYear());
                    }

                    if (obj.getTenYear() != null) {
                        Saver.saveUnsigned(buffer, start + 4, start + 5, obj.getTenYear());
                    }

                    if (obj.getDay() != null) {
                        Saver.saveUnsigned(buffer, start + 6, start + 8, obj.getDay());
                    }

                    if (obj.getHour() != null) {
                        Saver.saveUnsigned(buffer, start + 9, start + 10, obj.getHour());
                    }

                    if (obj.getMinute() != null) {
                        Saver.saveUnsigned(buffer, start + 11, start + 12, obj.getMinute());
                    }

                    if (obj.getSecond() != null) {
                        Saver.saveUnsigned(buffer, start + 13, start + 14, obj.getSecond());
                    }

                    if (obj.getHundSec() != null) {
                        Saver.saveUnsigned(buffer, start + 15, start + 16, obj.getHundSec());
                    }

                    buffer[start] = Data.toUnsignedByte(length)[0];
                    buffer[start + 1] = Data.toUnsignedByte(98)[0];
                }

                case UniversalDateAndTimeStamp obj -> {
                    m.setTripletId(114);
                    length = 13;
                    if (obj.getReserved() != null) {
                        Saver.saveUnsigned(buffer, start + 2, start + 2, obj.getReserved());
                    }

                    if (obj.getYearAD() != null) {
                        Saver.saveUnsigned(buffer, start + 3, start + 4, obj.getYearAD());
                    }

                    if (obj.getMonth() != null) {
                        Saver.saveUnsigned(buffer, start + 5, start + 5, obj.getMonth());
                    }

                    if (obj.getDay() != null) {
                        Saver.saveUnsigned(buffer, start + 6, start + 6, obj.getDay());
                    }

                    if (obj.getHour() != null) {
                        Saver.saveUnsigned(buffer, start + 7, start + 7, obj.getHour());
                    }

                    if (obj.getMinute() != null) {
                        Saver.saveUnsigned(buffer, start + 8, start + 8, obj.getMinute());
                    }

                    if (obj.getSecond() != null) {
                        Saver.saveUnsigned(buffer, start + 9, start + 9, obj.getSecond());
                    }

                    if (obj.getTimeZone() != null) {
                        Saver.saveUnsigned(buffer, start + 10, start + 10, obj.getTimeZone());
                    }

                    if (obj.getUTCDiffH() != null) {
                        Saver.saveUnsigned(buffer, start + 11, start + 11, obj.getUTCDiffH());
                    }

                    if (obj.getUTCDiffM() != null) {
                        Saver.saveUnsigned(buffer, start + 12, start + 12, obj.getUTCDiffM());
                    }

                    buffer[start] = Data.toUnsignedByte(length)[0];
                    buffer[start + 1] = Data.toUnsignedByte(114)[0];
                }

                case MappingOption obj -> {
                    m.setTripletId(4);
                    length = 3;
                    if (obj.getMapValue() != null) {
                        Saver.saveUnsigned(buffer, start + 2, start + 2, obj.getMapValue());
                    }

                    buffer[start] = Data.toUnsignedByte(length)[0];
                    buffer[start + 1] = Data.toUnsignedByte(4)[0];
                }

                case MediaEjectControl obj -> {
                    m.setTripletId(69);
                    length = 4;
                    if (obj.getReserved() != null) {
                        Saver.saveUnsigned(buffer, start + 2, start + 2, obj.getReserved());
                    }

                    if (obj.getEjCtrl() != null) {
                        Saver.saveUnsigned(buffer, start + 3, start + 3, obj.getEjCtrl());
                    }

                    buffer[start] = Data.toUnsignedByte(length)[0];
                    buffer[start + 1] = Data.toUnsignedByte(69)[0];
                }

                case MediumMapPageNumber obj -> {
                    m.setTripletId(86);
                    length = 6;
                    if (obj.getPageNum() != null) {
                        Saver.saveUnsigned(buffer, start + 2, start + 5, obj.getPageNum());
                    }

                    buffer[start] = Data.toUnsignedByte(length)[0];
                    buffer[start + 1] = Data.toUnsignedByte(86)[0];
                }

                case MediumOrientation obj -> {
                    m.setTripletId(104);
                    length = 3;
                    if (obj.getMedOrient() != null) {
                        Saver.saveUnsigned(buffer, start + 2, start + 2, obj.getMedOrient());
                    }

                    buffer[start] = Data.toUnsignedByte(length)[0];
                    buffer[start + 1] = Data.toUnsignedByte(104)[0];
                }

                case MeasurementUnits obj -> {
                    m.setTripletId(75);
                    length = 8;
                    if (obj.getXoaBase() != null) {
                        Saver.saveUnsigned(buffer, start + 2, start + 2, obj.getXoaBase());
                    }

                    if (obj.getYoaBase() != null) {
                        Saver.saveUnsigned(buffer, start + 3, start + 3, obj.getYoaBase());
                    }

                    if (obj.getXoaUnits() != null) {
                        Saver.saveUnsigned(buffer, start + 4, start + 5, obj.getXoaUnits());
                    }

                    if (obj.getYoaUnits() != null) {
                        Saver.saveUnsigned(buffer, start + 6, start + 7, obj.getYoaUnits());
                    }

                    buffer[start] = Data.toUnsignedByte(length)[0];
                    buffer[start + 1] = Data.toUnsignedByte(75)[0];
                }

                case MODCAInterchangeSet obj -> {
                    m.setTripletId(24);
                    length = 5;
                    if (obj.getIStype() != null) {
                        Saver.saveUnsigned(buffer, start + 2, start + 2, obj.getIStype());
                    }

                    if (obj.getISid() != null) {
                        Saver.saveUnsigned(buffer, start + 3, start + 4, obj.getISid());
                    }

                    buffer[start] = Data.toUnsignedByte(length)[0];
                    buffer[start + 1] = Data.toUnsignedByte(24)[0];
                }

                case ObjectAreaSize obj -> {
                    m.setTripletId(76);
                    length = 9;
                    if (obj.getSizeType() != null) {
                        Saver.saveUnsigned(buffer, start + 2, start + 2, obj.getSizeType());
                    }

                    if (obj.getXoaSize() != null) {
                        Saver.saveUnsigned(buffer, start + 3, start + 5, obj.getXoaSize());
                    }

                    if (obj.getYoaSize() != null) {
                        Saver.saveUnsigned(buffer, start + 6, start + 8, obj.getYoaSize());
                    }

                    buffer[start] = Data.toUnsignedByte(length)[0];
                    buffer[start + 1] = Data.toUnsignedByte(76)[0];
                }

                case ObjectClassification obj -> {
                    m.setTripletId(16);
                    length = 24;
                    if (obj.getObjTpName() != null) {
                        length = 56;
                    }

                    if (obj.getObjLev() != null) {
                        length = 64;
                    }

                    if (obj.getCompName() != null) {
                        length = 96;
                    }

                    if (obj.getObjClass() != null) {
                        Saver.saveUnsigned(buffer, start + 3, start + 3, obj.getObjClass());
                    }

                    if (obj.getStrucFlgs() != null) {
                        Saver.saveUnsigned(buffer, start + 6, start + 7, obj.getStrucFlgs());
                    }

                    if (obj.getRegObjId() != null) {
                        Saver.save(buffer, start + 8, start + 23, obj.getRegObjId());
                    }

                    if (obj.getObjTpName() != null) {
                        Saver.save(buffer, start + 24, start + 55, obj.getObjTpName(), charset);
                    }

                    if (obj.getObjLev() != null) {
                        Saver.save(buffer, start + 56, start + 63, obj.getObjLev(), charset);


                    }

                    if (obj.getCompName() != null) {
                        Saver.save(buffer, start + 64, start + 95, obj.getCompName(), charset);


                    }

                    buffer[start] = Data.toUnsignedByte(length)[0];
                    buffer[start + 1] = Data.toUnsignedByte(16)[0];
                }

                case ObjectFunctionSetSpecification obj -> {
                    m.setTripletId(-33);
                    length = 8;
                    if (obj.getObjType() != null) {
                        Saver.saveUnsigned(buffer, start + 2, start + 2, obj.getObjType());
                    }

                    if (obj.getArchVrsn() != null) {
                        Saver.saveUnsigned(buffer, start + 3, start + 3, obj.getArchVrsn());
                    }

                    if (obj.getDCAFnSet() != null) {
                        Saver.saveUnsigned(buffer, start + 4, start + 5, obj.getDCAFnSet());
                    }

                    if (obj.getOCAFnSet() != null) {
                        Saver.saveUnsigned(buffer, start + 6, start + 7, obj.getOCAFnSet());
                    }

                    buffer[start] = Data.toUnsignedByte(length)[0];
                    buffer[start + 1] = Data.toUnsignedByte(-33)[0];
                }

                case ObjectOffset obj -> {
                    m.setTripletId(90);
                    length = 8;
                    if (obj.getObjOstHi() != null) {
                        length = 12;
                    }

                    if (obj.getObjTpe() != null) {
                        Saver.saveUnsigned(buffer, start + 2, start + 2, obj.getObjTpe());
                    }

                    if (obj.getObjOset() != null) {
                        Saver.saveUnsigned(buffer, start + 4, start + 7, obj.getObjOset());
                    }

                    if (obj.getObjOstHi() != null) {
                        Saver.saveUnsigned(buffer, start + 8, start + 11, obj.getObjOstHi());
                    }

                    buffer[start] = Data.toUnsignedByte(length)[0];
                    buffer[start + 1] = Data.toUnsignedByte(90)[0];
                }

                case ResourceObjectType obj -> {
                    m.setTripletId(33);
                    length = 10;
                    if (obj.getObjType() != null) {
                        Saver.saveUnsigned(buffer, start + 2, start + 2, obj.getObjType());
                    }

                    if (obj.getConData() != null) {
                        Saver.save(buffer, start + 3, start + 9, obj.getConData());
                    }

                    buffer[start] = Data.toUnsignedByte(length)[0];
                    buffer[start + 1] = Data.toUnsignedByte(33)[0];
                }

                case PagePositionInformation obj -> {
                    m.setTripletId(129);
                    length = 3;
                    if (obj.getPGPRG() != null) {
                        Saver.saveUnsigned(buffer, start + 2, start + 2, obj.getPGPRG());
                    }

                    buffer[start] = Data.toUnsignedByte(length)[0];
                    buffer[start + 1] = Data.toUnsignedByte(129)[0];
                }

                case PresentationControl obj -> {
                    m.setTripletId(131);
                    length = 3;
                    if (obj.getPRSFlg() != null) {
                        Saver.saveUnsigned(buffer, start + 2, start + 2, obj.getPRSFlg());
                    }

                    buffer[start] = Data.toUnsignedByte(length)[0];
                    buffer[start + 1] = Data.toUnsignedByte(131)[0];
                }

                case PresentationSpaceResetMixing obj -> {
                    m.setTripletId(112);
                    length = 3;
                    if (obj.getBgMxFlag() != null) {
                        Saver.saveUnsigned(buffer, start + 2, start + 2, obj.getBgMxFlag());
                    }

                    buffer[start] = Data.toUnsignedByte(length)[0];
                    buffer[start + 1] = Data.toUnsignedByte(112)[0];
                }

                case PresentationSpaceMixingRules obj -> {
                    m.setTripletId(113);
                    length = 2;
                    buffer[start] = Data.toUnsignedByte(length)[0];
                    buffer[start + 1] = Data.toUnsignedByte(113)[0];
                }

                case ResourceLocalIdentifier obj -> {
                    m.setTripletId(36);
                    length = 4;
                    if (obj.getResType() != null) {
                        Saver.saveUnsigned(buffer, start + 2, start + 2, obj.getResType());
                    }

                    if (obj.getResLID() != null) {
                        Saver.saveUnsigned(buffer, start + 3, start + 3, obj.getResLID());
                    }

                    buffer[start] = Data.toUnsignedByte(length)[0];
                    buffer[start + 1] = Data.toUnsignedByte(36)[0];
                }

                case ResourceSectionNumber obj -> {
                    m.setTripletId(37);
                    length = 3;
                    if (obj.getResSNum() != null) {
                        Saver.saveUnsigned(buffer, start + 2, start + 2, obj.getResSNum());
                    }

                    buffer[start] = Data.toUnsignedByte(length)[0];
                    buffer[start + 1] = Data.toUnsignedByte(37)[0];
                }

                case TextOrientation obj -> {
                    m.setTripletId(29);
                    length = 6;
                    if (obj.getIAxis() != null) {
                        Saver.saveUnsigned(buffer, start + 2, start + 3, obj.getIAxis());
                    }

                    if (obj.getBAxis() != null) {
                        Saver.saveUnsigned(buffer, start + 4, start + 5, obj.getBAxis());
                    }

                    buffer[start] = Data.toUnsignedByte(length)[0];
                    buffer[start + 1] = Data.toUnsignedByte(29)[0];
                }

                case FontHorizontalScaleFactor obj -> {
                    m.setTripletId(93);
                    length = 4;
                    if (obj.getHscale() != null) {
                        Saver.saveUnsigned(buffer, start + 2, start + 3, obj.getHscale());
                    }

                    buffer[start] = Data.toUnsignedByte(length)[0];
                    buffer[start + 1] = Data.toUnsignedByte(93)[0];
                }

                case FontDescriptorSpecification obj -> {
                    m.setTripletId(31);
                    length = 9;
                    if (obj.getFtUsFlags() != null) {
                        length = 20;
                    }

                    if (obj.getFtWtClass() != null) {
                        Saver.saveUnsigned(buffer, start + 2, start + 2, obj.getFtWtClass());
                    }

                    if (obj.getFtWdClass() != null) {
                        Saver.saveUnsigned(buffer, start + 3, start + 3, obj.getFtWdClass());
                    }

                    if (obj.getFtHeight() != null) {
                        Saver.saveUnsigned(buffer, start + 4, start + 5, obj.getFtHeight());
                    }

                    if (obj.getFtWidth() != null) {
                        Saver.saveUnsigned(buffer, start + 6, start + 7, obj.getFtWidth());
                    }

                    if (obj.getFtDsFlags() != null) {
                        Saver.saveUnsigned(buffer, start + 8, start + 8, obj.getFtDsFlags());
                    }

                    if (obj.getFtUsFlags() != null) {
                        Saver.saveUnsigned(buffer, start + 19, start + 19, obj.getFtUsFlags());
                    }

                    buffer[start] = Data.toUnsignedByte(length)[0];
                    buffer[start + 1] = Data.toUnsignedByte(31)[0];
                }

                case TonerSaver obj -> {
                    m.setTripletId(116);
                    length = 4;
                    if (obj.getTSvCtrl() != null) {
                        Saver.saveUnsigned(buffer, start + 3, start + 3, obj.getTSvCtrl());
                    }

                    buffer[start] = Data.toUnsignedByte(length)[0];
                    buffer[start + 1] = Data.toUnsignedByte(116)[0];
                }

                case ColorFidelity obj -> {
                    m.setTripletId(117);
                    length = 7;
                    if (obj.getStpCoEx() != null) {
                        Saver.saveUnsigned(buffer, start + 2, start + 2, obj.getStpCoEx());
                    }

                    if (obj.getRepCoEx() != null) {
                        Saver.saveUnsigned(buffer, start + 4, start + 4, obj.getRepCoEx());
                    }

                    if (obj.getColSub() != null) {
                        Saver.saveUnsigned(buffer, start + 6, start + 6, obj.getColSub());
                    }

                    buffer[start] = Data.toUnsignedByte(length)[0];
                    buffer[start + 1] = Data.toUnsignedByte(117)[0];
                }

                case FontFidelity obj -> {
                    m.setTripletId(120);
                    length = 3;
                    if (obj.getStpFntEx() != null) {
                        Saver.saveUnsigned(buffer, start + 2, start + 2, obj.getStpFntEx());
                    }

                    buffer[start] = Data.toUnsignedByte(length)[0];
                    buffer[start + 1] = Data.toUnsignedByte(120)[0];
                }

                case TextFidelity obj -> {
                    m.setTripletId(134);
                    length = 5;
                    if (obj.getStpTxtEx() != null) {
                        Saver.saveUnsigned(buffer, start + 2, start + 2, obj.getStpTxtEx());
                    }

                    if (obj.getRepTxtEx() != null) {
                        Saver.saveUnsigned(buffer, start + 4, start + 4, obj.getRepTxtEx());
                    }

                    buffer[start] = Data.toUnsignedByte(length)[0];
                    buffer[start + 1] = Data.toUnsignedByte(134)[0];
                }

                case MediaFidelity obj -> {
                    m.setTripletId(135);
                    length = 7;
                    if (obj.getStpMedEx() != null) {
                        Saver.saveUnsigned(buffer, start + 2, start + 2, obj.getStpMedEx());
                    }

                    if (obj.getReserved() != null) {
                        Saver.save(buffer, start + 3, start + 6, obj.getReserved());
                    }

                    buffer[start] = Data.toUnsignedByte(length)[0];
                    buffer[start + 1] = Data.toUnsignedByte(135)[0];
                }

                case FinishingFidelity obj -> {
                    m.setTripletId(136);
                    length = 5;
                    if (obj.getStpFinEx() != null) {
                        Saver.saveUnsigned(buffer, start + 2, start + 2, obj.getStpFinEx());
                    }

                    if (obj.getRepFinEx() != null) {
                        Saver.saveUnsigned(buffer, start + 4, start + 4, obj.getRepFinEx());
                    }

                    buffer[start] = Data.toUnsignedByte(length)[0];
                    buffer[start + 1] = Data.toUnsignedByte(136)[0];
                }

                case CMRFidelity obj -> {
                    m.setTripletId(150);
                    length = 5;
                    if (obj.getStpCMREx() != null) {
                        Saver.saveUnsigned(buffer, start + 2, start + 2, obj.getStpCMREx());
                    }

                    if (obj.getRepCMREx() != null) {
                        Saver.saveUnsigned(buffer, start + 4, start + 4, obj.getRepCMREx());
                    }

                    buffer[start] = Data.toUnsignedByte(length)[0];
                    buffer[start + 1] = Data.toUnsignedByte(150)[0];
                }

                case ObjectByteExtent obj -> {
                    m.setTripletId(87);
                    length = 6;
                    if (obj.getByteExtHi() != null) {
                        length = 10;
                    }

                    if (obj.getByteExt() != null) {
                        Saver.saveUnsigned(buffer, start + 2, start + 5, obj.getByteExt());
                    }

                    if (obj.getByteExtHi() != null) {
                        Saver.saveUnsigned(buffer, start + 6, start + 9, obj.getByteExtHi());
                    }

                    buffer[start] = Data.toUnsignedByte(length)[0];
                    buffer[start + 1] = Data.toUnsignedByte(87)[0];
                }

                case ObjectByteOffset obj -> {
                    m.setTripletId(45);
                    length = 6;
                    if (obj.getDirByHi() != null) {
                        length = 10;
                    }

                    if (obj.getDirByOff() != null) {
                        Saver.saveUnsigned(buffer, start + 2, start + 5, obj.getDirByOff());
                    }

                    if (obj.getDirByHi() != null) {
                        Saver.saveUnsigned(buffer, start + 6, start + 9, obj.getDirByHi());
                    }

                    buffer[start] = Data.toUnsignedByte(length)[0];
                    buffer[start + 1] = Data.toUnsignedByte(45)[0];
                }

                case ObjectStructuredFieldExtent obj -> {
                    m.setTripletId(89);
                    length = 6;
                    if (obj.getSFExtHi() != null) {
                        length = 10;
                    }

                    if (obj.getSFExt() != null) {
                        Saver.saveUnsigned(buffer, start + 2, start + 5, obj.getSFExt());
                    }

                    if (obj.getSFExtHi() != null) {
                        Saver.saveUnsigned(buffer, start + 6, start + 9, obj.getSFExtHi());
                    }

                    buffer[start] = Data.toUnsignedByte(length)[0];
                    buffer[start + 1] = Data.toUnsignedByte(89)[0];
                }

                case ObjectStructuredFieldOffset obj -> {
                    m.setTripletId(88);
                    length = 6;
                    if (obj.getSFOffHi() != null) {
                        length = 10;
                    }

                    if (obj.getSFOff() != null) {
                        Saver.saveUnsigned(buffer, start + 2, start + 5, obj.getSFOff());
                    }

                    if (obj.getSFOffHi() != null) {
                        Saver.saveUnsigned(buffer, start + 6, start + 9, obj.getSFOffHi());
                    }

                    buffer[start] = Data.toUnsignedByte(length)[0];
                    buffer[start + 1] = Data.toUnsignedByte(88)[0];
                }

                case ObjectCount obj -> {
                    m.setTripletId(94);
                    length = 8;
                    if (obj.getSobjNmHi() != null) {
                        length = 12;
                    }

                    if (obj.getSubObj() != null) {
                        Saver.saveUnsigned(buffer, start + 2, start + 2, obj.getSubObj());
                    }

                    if (obj.getSObjNum() != null) {
                        Saver.saveUnsigned(buffer, start + 4, start + 7, obj.getSObjNum());
                    }

                    if (obj.getSobjNmHi() != null) {
                        Saver.saveUnsigned(buffer, start + 8, start + 11, obj.getSobjNmHi());
                    }

                    buffer[start] = Data.toUnsignedByte(length)[0];
                    buffer[start + 1] = Data.toUnsignedByte(94)[0];
                }

                case ObjectOriginIdentifier obj -> {
                    m.setTripletId(100);
                    length = 61;
                    if (obj.getSystem() != null) {
                        Saver.saveUnsigned(buffer, start + 2, start + 2, obj.getSystem());
                    }

                    if (obj.getSysID() != null) {
                        Saver.save(buffer, start + 3, start + 10, obj.getSysID());
                    }

                    if (obj.getMedID() != null) {
                        Saver.save(buffer, start + 11, start + 16, obj.getMedID());
                    }

                    if (obj.getDSID() != null) {
                        Saver.save(buffer, start + 17, start + 60, obj.getDSID());
                    }

                    buffer[start] = Data.toUnsignedByte(length)[0];
                    buffer[start + 1] = Data.toUnsignedByte(100)[0];
                }

                case LineDataObjectPositionMigration obj -> {
                    m.setTripletId(39);
                    length = 3;
                    if (obj.getTempOrient() != null) {
                        Saver.saveUnsigned(buffer, start + 2, start + 2, obj.getTempOrient());
                    }

                    buffer[start] = Data.toUnsignedByte(length)[0];
                    buffer[start + 1] = Data.toUnsignedByte(39)[0];
                }

                case ColorManagementResourceDescriptor obj -> {
                    m.setTripletId(145);
                    length = 5;
                    if (obj.getProcMode() != null) {
                        Saver.saveUnsigned(buffer, start + 3, start + 3, obj.getProcMode());
                    }

                    if (obj.getCMRScpe() != null) {
                        Saver.saveUnsigned(buffer, start + 4, start + 4, obj.getCMRScpe());
                    }

                    buffer[start] = Data.toUnsignedByte(length)[0];
                    buffer[start + 1] = Data.toUnsignedByte(145)[0];
                }

                case ImageResolution obj -> {
                    m.setTripletId(154);
                    length = 10;
                    if (obj.getXBase() != null) {
                        Saver.saveUnsigned(buffer, start + 4, start + 4, obj.getXBase());
                    }

                    if (obj.getYBase() != null) {
                        Saver.saveUnsigned(buffer, start + 5, start + 5, obj.getYBase());
                    }

                    if (obj.getXResol() != null) {
                        Saver.saveUnsigned(buffer, start + 6, start + 7, obj.getXResol());
                    }

                    if (obj.getYResol() != null) {
                        Saver.saveUnsigned(buffer, start + 8, start + 9, obj.getYResol());
                    }

                    buffer[start] = Data.toUnsignedByte(length)[0];
                    buffer[start + 1] = Data.toUnsignedByte(154)[0];
                }

                case ObjectContainerPresentationSpaceSize obj -> {
                    m.setTripletId(156);
                    length = 5;
                    if (obj.getPDFSize() != null) {
                        Saver.saveUnsigned(buffer, start + 4, start + 4, obj.getPDFSize());
                    }

                    buffer[start] = Data.toUnsignedByte(length)[0];
                    buffer[start + 1] = Data.toUnsignedByte(156)[0];
                }

                case ExtendedResourceLocalIdentifier obj -> {
                    m.setTripletId(34);
                    length = 7;
                    if (obj.getResType() != null) {
                        Saver.saveUnsigned(buffer, start + 2, start + 2, obj.getResType());
                    }

                    if (obj.getResLID() != null) {
                        Saver.saveUnsigned(buffer, start + 3, start + 6, obj.getResLID());
                    }

                    buffer[start] = Data.toUnsignedByte(length)[0];
                    buffer[start + 1] = Data.toUnsignedByte(34)[0];
                }

                case MetricAdjustment obj -> {
                    m.setTripletId(121);
                    length = 15;
                    if (obj.getUnitBase() != null) {
                        Saver.saveUnsigned(buffer, start + 2, start + 2, obj.getUnitBase());
                    }

                    if (obj.getXUPUB() != null) {
                        Saver.saveUnsigned(buffer, start + 3, start + 4, obj.getXUPUB());
                    }

                    if (obj.getYUPUB() != null) {
                        Saver.saveUnsigned(buffer, start + 5, start + 6, obj.getYUPUB());
                    }

                    if (obj.getHUniformIncrement() != null) {
                        Saver.saveSigned(buffer, start + 7, start + 8, obj.getHUniformIncrement());
                    }

                    if (obj.getVUniformIncrement() != null) {
                        Saver.saveSigned(buffer, start + 9, start + 10, obj.getVUniformIncrement());
                    }

                    if (obj.getHBaselineIncrement() != null) {
                        Saver.saveSigned(
                                buffer, start + 11, start + 12, obj.getHBaselineIncrement());
                    }

                    if (obj.getVBaselineIncrement() != null) {
                        Saver.saveSigned(
                                buffer, start + 13, start + 14, obj.getVBaselineIncrement());
                    }

                    buffer[start] = Data.toUnsignedByte(length)[0];
                    buffer[start + 1] = Data.toUnsignedByte(121)[0];
                }

                case ExtensionFont obj -> {
                    m.setTripletId(109);
                    length = 4;
                    if (obj.getGCSGID() != null) {
                        Saver.saveUnsigned(buffer, start + 2, start + 3, obj.getGCSGID());
                    }

                    buffer[start] = Data.toUnsignedByte(length)[0];
                    buffer[start + 1] = Data.toUnsignedByte(109)[0];
                }

                case RenderingIntent obj -> {
                    m.setTripletId(149);
                    length = 10;
                    if (obj.getReserved() != null) {
                        Saver.saveUnsigned(buffer, start + 2, start + 3, obj.getReserved());
                    }

                    if (obj.getIOCARI() != null) {
                        Saver.saveUnsigned(buffer, start + 4, start + 4, obj.getIOCARI());
                    }

                    if (obj.getOCRI() != null) {
                        Saver.saveUnsigned(buffer, start + 5, start + 5, obj.getOCRI());
                    }

                    if (obj.getPTOCRI() != null) {
                        Saver.saveUnsigned(buffer, start + 6, start + 6, obj.getPTOCRI());
                    }

                    if (obj.getGOCARI() != null) {
                        Saver.saveUnsigned(buffer, start + 7, start + 7, obj.getGOCARI());
                    }

                    if (obj.getReserved2() != null) {
                        Saver.saveUnsigned(buffer, start + 8, start + 9, obj.getReserved2());
                    }

                    buffer[start] = Data.toUnsignedByte(length)[0];
                    buffer[start + 1] = Data.toUnsignedByte(149)[0];
                }

                case FontCodedGraphicCharacterSetGlobalIdentifier obj -> {
                    m.setTripletId(32);
                    length = 6;
                    if (obj.getGCSGID() != null) {
                        Saver.saveUnsigned(buffer, start + 2, start + 3, obj.getGCSGID());
                    }

                    if (obj.getCPGID() != null) {
                        Saver.saveUnsigned(buffer, start + 4, start + 5, obj.getCPGID());
                    }

                    buffer[start] = Data.toUnsignedByte(length)[0];
                    buffer[start + 1] = Data.toUnsignedByte(32)[0];
                }

                case LocaleSelector obj -> {
                    m.setTripletId(140);
                    length = 36;

                    if (obj.getLocFlgs() != null) {
                        Saver.saveUnsigned(buffer, start + 3, start + 3, obj.getLocFlgs());
                    }

                    if (obj.getLangCode() != null) {
                        Saver.save(buffer, start + 4, start + 11, obj.getLangCode(), charset);
                    }

                    if (obj.getScrptCde() != null) {
                        Saver.save(buffer, start + 12, start + 19, obj.getScrptCde(), charset);
                    }

                    if (obj.getRegCde() != null) {
                        Saver.save(buffer, start + 20, start + 27, obj.getRegCde(), charset);
                    }

                    if (obj.getReserved() != null) {
                        Saver.save(buffer, start + 28, start + 35, obj.getReserved());
                    }

                    if (obj.getVarCde() != null) {
                        {
                            int size = Saver.save(buffer, start + 36, obj.getVarCde(), charset);
                            length = Math.max(length, 36 + size);
                        }
                    }

                    buffer[start] = Data.toUnsignedByte(length)[0];
                    buffer[start + 1] = Data.toUnsignedByte(140)[0];
                }

                case FinishingOperation obj -> {
                    m.setTripletId(133);
                    length = 9;

                    if (obj.getFOpType() != null) {
                        Saver.saveUnsigned(buffer, start + 2, start + 2, obj.getFOpType());
                    }

                    if (obj.getRefEdge() != null) {
                        Saver.saveUnsigned(buffer, start + 5, start + 5, obj.getRefEdge());
                    }

                    if (obj.getFOpCnt() != null) {
                        Saver.saveUnsigned(buffer, start + 6, start + 6, obj.getFOpCnt());
                    }

                    if (obj.getAxOffst() != null) {
                        Saver.saveUnsigned(buffer, start + 7, start + 8, obj.getAxOffst());
                    }

                    if (obj.getOpPos() != null) {
                        {
                            int size = Saver.save(buffer, start + 9, obj.getOpPos());
                            length = Math.max(length, 9 + size);
                        }
                    }

                    buffer[start] = Data.toUnsignedByte(length)[0];
                    buffer[start + 1] = Data.toUnsignedByte(133)[0];
                }

                case UP3iFinishingOperation obj -> {
                    m.setTripletId(142);
                    length = 3;
                    if (obj.getSeqnum() != null) {
                        Saver.saveUnsigned(buffer, start + 2, start + 2, obj.getSeqnum());
                    }

                    if (obj.getUP3iDat() != null) {
                        {
                            int size = Saver.save(buffer, start + 4, obj.getUP3iDat());
                            length = Math.max(length, 4 + size);
                        }
                    }

                    buffer[start] = Data.toUnsignedByte(length)[0];
                    buffer[start + 1] = Data.toUnsignedByte(142)[0];
                }

                case DeviceAppearance obj -> {
                    m.setTripletId(151);
                    length = 7;
                    if (obj.getDevApp() != null) {
                        Saver.saveUnsigned(buffer, start + 3, start + 4, obj.getDevApp());
                    }

                    if (obj.getReserved() != null) {
                        Saver.save(buffer, start + 5, start + 6, obj.getReserved());
                    }

                    buffer[start] = Data.toUnsignedByte(length)[0];
                    buffer[start + 1] = Data.toUnsignedByte(151)[0];
                }

                case ResourceObjectInclude obj -> {
                    m.setTripletId(108);
                    length = 17;
                    if (obj.getObOrent() != null) {
                        length = 19;
                    }

                    if (obj.getObjType() != null) {
                        Saver.saveUnsigned(buffer, start + 2, start + 2, obj.getObjType());
                    }

                    if (obj.getObjName() != null) {
                        Saver.save(buffer, start + 3, start + 10, obj.getObjName(), charset);
                    }

                    if (obj.getXobjOset() != null) {
                        Saver.saveSigned(buffer, start + 11, start + 13, obj.getXobjOset());
                    }

                    if (obj.getYobjOset() != null) {
                        Saver.saveSigned(buffer, start + 14, start + 16, obj.getYobjOset());
                    }

                    if (obj.getObOrent() != null) {
                        Saver.saveUnsigned(buffer, start + 17, start + 18, obj.getObOrent());
                    }

                    buffer[start] = Data.toUnsignedByte(length)[0];
                    buffer[start + 1] = Data.toUnsignedByte(108)[0];
                }

                case PageOverlayConditionalProcessing obj -> {
                    m.setTripletId(70);
                    length = 3;
                    if (obj.getLevel() != null) {
                        length = 4;
                    }

                    if (obj.getPgOvType() != null) {
                        Saver.saveUnsigned(buffer, start + 2, start + 2, obj.getPgOvType());
                    }

                    if (obj.getLevel() != null) {
                        Saver.saveUnsigned(buffer, start + 3, start + 3, obj.getLevel());
                    }

                    buffer[start] = Data.toUnsignedByte(length)[0];
                    buffer[start + 1] = Data.toUnsignedByte(70)[0];
                }

                case ResourceUsageAttribute obj -> {
                    m.setTripletId(71);
                    length = 3;
                    if (obj.getFrequency() != null) {
                        Saver.saveUnsigned(buffer, start + 2, start + 2, obj.getFrequency());
                    }

                    buffer[start] = Data.toUnsignedByte(length)[0];
                    buffer[start + 1] = Data.toUnsignedByte(71)[0];
                }

                default -> throw new IllegalArgumentException("unknown triplet: " + m);
            }
            start += length;
        }

        return start - bstart;
    }

    int binary_sdf(byte[] buffer, int bstart, List<Triplet> triplets) {
        int start = bstart;
        for (Triplet m : triplets) {
            int length = 0;
            switch (m) {
                case BeginSegment obj -> {
                    m.setTripletId(112);
                    if (obj.getSEGNAME() != null) {
                        length = 6;
                    }

                    if (obj.getSEGNAME() != null) {
                        Saver.saveUnsigned(buffer, start + 2, start + 5, obj.getSEGNAME());
                    }

                    if (length == 0) length = 2;
                    buffer[start] = Data.toUnsignedByte(112)[0];
                    buffer[start + 1] = Data.toUnsignedByte(length - 2)[0];
                }

                case EndSegment obj -> {
                    m.setTripletId(113);
                    length = 2;
                    buffer[start] = Data.toUnsignedByte(113)[0];
                    buffer[start + 1] = Data.toUnsignedByte(length - 2)[0];
                }

                case BeginTile obj -> {
                    m.setTripletId(140);
                    length = 2;
                    buffer[start] = Data.toUnsignedByte(140)[0];
                    buffer[start + 1] = Data.toUnsignedByte(length - 2)[0];
                }

                case EndTile obj -> {
                    m.setTripletId(141);
                    length = 2;
                    buffer[start] = Data.toUnsignedByte(141)[0];
                    buffer[start + 1] = Data.toUnsignedByte(length - 2)[0];
                }

                case BeginTransparencyMask obj -> {
                    m.setTripletId(142);
                    length = 2;
                    buffer[start] = Data.toUnsignedByte(142)[0];
                    buffer[start + 1] = Data.toUnsignedByte(length - 2)[0];
                }

                case EndTransparencyMask obj -> {
                    m.setTripletId(143);
                    length = 2;
                    buffer[start] = Data.toUnsignedByte(143)[0];
                    buffer[start + 1] = Data.toUnsignedByte(length - 2)[0];
                }

                case BeginImage obj -> {
                    m.setTripletId(145);
                    length = 3;
                    if (obj.getOBJTYPE() != null) {
                        Saver.saveUnsigned(buffer, start + 2, start + 2, obj.getOBJTYPE());
                    }

                    buffer[start] = Data.toUnsignedByte(145)[0];
                    buffer[start + 1] = Data.toUnsignedByte(length - 2)[0];
                }

                case EndImage obj -> {
                    m.setTripletId(147);
                    length = 2;
                    buffer[start] = Data.toUnsignedByte(147)[0];
                    buffer[start + 1] = Data.toUnsignedByte(length - 2)[0];
                }

                case ImageSize obj -> {
                    m.setTripletId(148);
                    length = 11;
                    if (obj.getUNITBASE() != null) {
                        Saver.saveUnsigned(buffer, start + 2, start + 2, obj.getUNITBASE());
                    }

                    if (obj.getHRESOL() != null) {
                        Saver.saveUnsigned(buffer, start + 3, start + 4, obj.getHRESOL());
                    }

                    if (obj.getVRESOL() != null) {
                        Saver.saveUnsigned(buffer, start + 5, start + 6, obj.getVRESOL());
                    }

                    if (obj.getHSIZE() != null) {
                        Saver.saveUnsigned(buffer, start + 7, start + 8, obj.getHSIZE());
                    }

                    if (obj.getVSIZE() != null) {
                        Saver.saveUnsigned(buffer, start + 9, start + 10, obj.getVSIZE());
                    }

                    buffer[start] = Data.toUnsignedByte(148)[0];
                    buffer[start + 1] = Data.toUnsignedByte(length - 2)[0];
                }

                case ImageEncoding obj -> {
                    m.setTripletId(149);
                    length = 4;
                    if (obj.getBITORDR() != null) {
                        length = 5;
                    }

                    if (obj.getCOMPRID() != null) {
                        Saver.saveUnsigned(buffer, start + 2, start + 2, obj.getCOMPRID());
                    }

                    if (obj.getRECID() != null) {
                        Saver.saveUnsigned(buffer, start + 3, start + 3, obj.getRECID());
                    }

                    if (obj.getBITORDR() != null) {
                        Saver.saveUnsigned(buffer, start + 4, start + 4, obj.getBITORDR());
                    }

                    buffer[start] = Data.toUnsignedByte(149)[0];
                    buffer[start + 1] = Data.toUnsignedByte(length - 2)[0];
                }

                case IDESize obj -> {
                    m.setTripletId(150);
                    length = 3;
                    if (obj.getIDESZ() != null) {
                        Saver.saveUnsigned(buffer, start + 2, start + 2, obj.getIDESZ());
                    }

                    buffer[start] = Data.toUnsignedByte(150)[0];
                    buffer[start + 1] = Data.toUnsignedByte(length - 2)[0];
                }

                case ImageLUTID obj -> {
                    m.setTripletId(151);
                    length = 3;
                    if (obj.getLUTID() != null) {
                        Saver.saveUnsigned(buffer, start + 2, start + 2, obj.getLUTID());
                    }

                    buffer[start] = Data.toUnsignedByte(151)[0];
                    buffer[start + 1] = Data.toUnsignedByte(length - 2)[0];
                }

                case BandImage obj -> {
                    m.setTripletId(152);
                    length = 3;
                    {
                        int size = binary_BandImageRG(buffer, start + 3, obj.getRg());
                        length = Math.max(length, 3 + size);
                    }

                    if (obj.getBCOUNT() != null) {
                        Saver.saveUnsigned(buffer, start + 2, start + 2, obj.getBCOUNT());
                    }

                    buffer[start] = Data.toUnsignedByte(152)[0];
                    buffer[start + 1] = Data.toUnsignedByte(length - 2)[0];
                }

                case IDEStructure obj -> {
                    m.setTripletId(155);
                    length = 8;
                    if (obj.getSIZE2() != null) {
                        length = 9;
                    }

                    if (obj.getSIZE3() != null) {
                        length = 10;
                    }

                    if (obj.getSIZE4() != null) {
                        length = 11;
                    }

                    if (obj.getFLAGS() != null) {
                        Saver.saveUnsigned(buffer, start + 2, start + 2, obj.getFLAGS());
                    }

                    if (obj.getFORMAT() != null) {
                        Saver.saveUnsigned(buffer, start + 3, start + 3, obj.getFORMAT());
                    }

                    if (obj.getSIZE1() != null) {
                        Saver.saveUnsigned(buffer, start + 7, start + 7, obj.getSIZE1());
                    }

                    if (obj.getSIZE2() != null) {
                        Saver.saveUnsigned(buffer, start + 8, start + 8, obj.getSIZE2());
                    }

                    if (obj.getSIZE3() != null) {
                        Saver.saveUnsigned(buffer, start + 9, start + 9, obj.getSIZE3());

                    }

                    if (obj.getSIZE4() != null) {
                        Saver.saveUnsigned(buffer, start + 10, start + 10, obj.getSIZE4());

                    }

                    buffer[start] = Data.toUnsignedByte(155)[0];
                    buffer[start + 1] = Data.toUnsignedByte(length - 2)[0];
                }

                case ExternalAlgorithm obj -> {
                    m.setTripletId(159);
                    length = 3;
                    {
                        int size = binary_ExternalAlgorithmRG(buffer, start + 4, obj.getRg());
                        length = Math.max(length, 4 + size);
                    }

                    if (obj.getALGTYPE() != null) {
                        Saver.saveUnsigned(buffer, start + 2, start + 2, obj.getALGTYPE());
                    }

                    buffer[start] = Data.toUnsignedByte(159)[0];
                    buffer[start + 1] = Data.toUnsignedByte(length - 2)[0];
                }

                case TilePosition obj -> {
                    m.setTripletId(181);
                    length = 10;
                    if (obj.getXOFFSET() != null) {
                        Saver.saveUnsigned(buffer, start + 2, start + 5, obj.getXOFFSET());
                    }

                    if (obj.getYOFFSET() != null) {
                        Saver.saveUnsigned(buffer, start + 6, start + 9, obj.getYOFFSET());
                    }

                    buffer[start] = Data.toUnsignedByte(181)[0];
                    buffer[start + 1] = Data.toUnsignedByte(length - 2)[0];
                }

                case TileSize obj -> {
                    m.setTripletId(182);
                    length = 10;
                    if (obj.getRELRES() != null) {
                        length = 11;
                    }

                    if (obj.getTHSIZE() != null) {
                        Saver.saveUnsigned(buffer, start + 2, start + 5, obj.getTHSIZE());
                    }

                    if (obj.getTVSIZE() != null) {
                        Saver.saveUnsigned(buffer, start + 6, start + 9, obj.getTVSIZE());
                    }

                    if (obj.getRELRES() != null) {
                        Saver.saveUnsigned(buffer, start + 10, start + 10, obj.getRELRES());
                    }

                    buffer[start] = Data.toUnsignedByte(182)[0];
                    buffer[start + 1] = Data.toUnsignedByte(length - 2)[0];
                }

                case TileSetColor obj -> {
                    m.setTripletId(183);
                    length = 18;
                    if (obj.getCSPACE() != null) {
                        Saver.saveUnsigned(buffer, start + 2, start + 2, obj.getCSPACE());
                    }

                    if (obj.getRESERVED() != null) {
                        Saver.saveUnsigned(buffer, start + 3, start + 5, obj.getRESERVED());
                    }

                    if (obj.getSIZE1() != null) {
                        Saver.saveUnsigned(buffer, start + 6, start + 6, obj.getSIZE1());
                    }

                    if (obj.getSIZE2() != null) {
                        Saver.saveUnsigned(buffer, start + 7, start + 7, obj.getSIZE2());
                    }

                    if (obj.getSIZE3() != null) {
                        Saver.saveUnsigned(buffer, start + 8, start + 8, obj.getSIZE3());
                    }

                    if (obj.getSIZE4() != null) {
                        Saver.saveUnsigned(buffer, start + 9, start + 9, obj.getSIZE4());
                    }

                    if (obj.getCVAL1() != null) {
                        Saver.saveUnsigned(buffer, start + 10, start + 11, obj.getCVAL1());
                    }

                    if (obj.getCVAL2() != null) {
                        Saver.saveUnsigned(buffer, start + 12, start + 13, obj.getCVAL2());
                    }

                    if (obj.getCVAL3() != null) {
                        Saver.saveUnsigned(buffer, start + 14, start + 15, obj.getCVAL3());
                    }

                    if (obj.getCVAL4() != null) {
                        Saver.saveUnsigned(buffer, start + 16, start + 17, obj.getCVAL4());
                    }

                    buffer[start] = Data.toUnsignedByte(183)[0];
                    buffer[start + 1] = Data.toUnsignedByte(length - 2)[0];
                }

                case SetBiLevelImageColor obj -> {
                    m.setTripletId(246);
                    length = 6;
                    if (obj.getAREA() != null) {
                        Saver.saveUnsigned(buffer, start + 2, start + 2, obj.getAREA());
                    }

                    if (obj.getReserved() != null) {
                        {
                            int size = Saver.save(buffer, start + 3, obj.getReserved());
                            length = Math.max(length, 3 + size);
                        }
                    }

                    if (obj.getNAMECOLR() != null) {
                        Saver.saveUnsigned(buffer, start + 4, start + 5, obj.getNAMECOLR());
                    }

                    buffer[start] = Data.toUnsignedByte(246)[0];
                    buffer[start + 1] = Data.toUnsignedByte(length - 2)[0];
                }

                case IOCAFunctionSetIdentification obj -> {
                    m.setTripletId(247);
                    length = 4;
                    if (obj.getCATEGORY() != null) {
                        Saver.saveUnsigned(buffer, start + 2, start + 2, obj.getCATEGORY());
                    }

                    if (obj.getFCNSET() != null) {
                        Saver.saveUnsigned(buffer, start + 3, start + 3, obj.getFCNSET());
                    }

                    buffer[start] = Data.toUnsignedByte(247)[0];
                    buffer[start + 1] = Data.toUnsignedByte(length - 2)[0];
                }

                case ImageData obj -> {
                    m.setTripletId(65170);
                    if (obj.getDATA() != null) {
                        {
                            int size = Saver.save(buffer, start + 4, obj.getDATA());
                            length = Math.max(length, 4 + size);
                        }
                    }

                    if (length == 0) length = 4;
                    byte[] bId = Data.toUnsignedShort(65170);
                    byte[] bLength = Data.toUnsignedShort(length - 4);
                    buffer[start] = bId[0];
                    buffer[start + 1] = bId[1];
                    buffer[start + 2] = bLength[0];
                    buffer[start + 3] = bLength[1];
                }

                case BandImageData obj -> {
                    m.setTripletId(65180);
                    length = 7;

                    if (obj.getBANDNUM() != null) {
                        Saver.saveUnsigned(buffer, start + 4, start + 4, obj.getBANDNUM());
                    }

                    if (obj.getRESERVED() != null) {
                        Saver.saveUnsigned(buffer, start + 5, start + 6, obj.getRESERVED());
                    }

                    if (obj.getDATA() != null) {
                        {
                            int size = Saver.save(buffer, start + 7, obj.getDATA());
                            length = Math.max(length, 7 + size);
                        }
                    }

                    byte[] bId = Data.toUnsignedShort(65180);
                    byte[] bLength = Data.toUnsignedShort(length - 4);
                    buffer[start] = bId[0];
                    buffer[start + 1] = bId[1];
                    buffer[start + 2] = bLength[0];
                    buffer[start + 3] = bLength[1];
                }

                case IncludeTile obj -> {
                    m.setTripletId(65208);
                    length = 8;
                    if (obj.getTIRID() != null) {
                        Saver.saveUnsigned(buffer, start + 4, start + 7, obj.getTIRID());
                    }

                    byte[] bId = Data.toUnsignedShort(65208);
                    byte[] bLength = Data.toUnsignedShort(length - 4);
                    buffer[start] = bId[0];
                    buffer[start + 1] = bId[1];
                    buffer[start + 2] = bLength[0];
                    buffer[start + 3] = bLength[1];
                }

                case ImageSubsampling obj -> {
                    m.setTripletId(65230);
                    if (obj.getSdfs() != null && !obj.getSdfs().isEmpty()) {
                        {
                            int size = binary_sdf(buffer, start + 4, obj.getSdfs());
                            length = Math.max(length, 4 + size);
                        }
                    }

                    if (length == 0) length = 4;
                    byte[] bId = Data.toUnsignedShort(65230);
                    byte[] bLength = Data.toUnsignedShort(length - 4);
                    buffer[start] = bId[0];
                    buffer[start + 1] = bId[1];
                    buffer[start + 2] = bLength[0];
                    buffer[start + 3] = bLength[1];
                }

                case SamplingRatios obj -> {
                    m.setTripletId(1);
                    {
                        int size = binary_SamplingRatiosRG(buffer, start + 2, obj.getRg());
                        length = Math.max(length, 2 + size);
                    }

                    if (length == 0) length = 2;
                    buffer[start] = Data.toUnsignedByte(1)[0];
                    buffer[start + 1] = Data.toUnsignedByte(length - 2)[0];
                }

                case TileTOC obj -> {
                    m.setTripletId(65211);
                    length = 6;
                    if (obj.getRg() != null && !obj.getRg().isEmpty()) {
                        {
                            int size = binary_TileTOCRG(buffer, start + 6, obj.getRg());
                            length = Math.max(length, 6 + size);
                        }
                    }

                    buffer[start + 4] = 0;
                    buffer[start + 5] = 0;

                    byte[] bId = Data.toUnsignedShort(65211);
                    byte[] bLength = Data.toUnsignedShort(length - 4);
                    buffer[start] = bId[0];
                    buffer[start + 1] = bId[1];
                    buffer[start + 2] = bLength[0];
                    buffer[start + 3] = bLength[1];
                }

                default -> throw new IllegalArgumentException("unknown triplet: " + m);
            }
            start += length;
        }

        return start - bstart;
    }

    int binary_cmd(byte[] buffer, int bstart, List<Triplet> triplets) {
        int start = bstart;
        for (Triplet m : triplets) {
            int length = 0;
            switch (m) {
                case BeginSegmentCommand obj -> {
                    m.setTripletId(112);
                    length = 14;
                    if (obj.getLENGTH() != null) {
                        Saver.saveUnsigned(buffer, start + 1, start + 1, obj.getLENGTH());
                    }

                    if (obj.getNAME() != null) {
                        Saver.saveUnsigned(buffer, start + 2, start + 5, obj.getNAME());
                    }

                    if (obj.getFLAG1() != null) {
                        Saver.saveUnsigned(buffer, start + 6, start + 6, obj.getFLAG1());
                    }

                    if (obj.getFLAG2() != null) {
                        Saver.saveUnsigned(buffer, start + 7, start + 7, obj.getFLAG2());
                    }

                    if (obj.getSEGL() != null) {
                        Saver.saveUnsigned(buffer, start + 8, start + 9, obj.getSEGL());
                    }

                    if (obj.getPSNAME() != null) {
                        Saver.save(buffer, start + 10, start + 13, obj.getPSNAME(), charset);
                    }

                    buffer[start] = 112;
                    buffer[start + 1] = (byte) (length - 2);
                }

                case EndSegmentCommand obj -> {
                    m.setTripletId(113);
                    length = 2;
                    buffer[start] = 113;
                    buffer[start + 1] = (byte) (length - 2);
                }

                case GBAR obj -> {
                    m.setTripletId(104);
                    length = 2;
                    if (obj.getFLAGS() != null) {
                        Saver.saveUnsigned(buffer, start + 1, start + 1, obj.getFLAGS());
                    }

                    buffer[start] = 104;
                }

                case GBIMG obj -> {
                    m.setTripletId(209);
                    length = 12;
                    if (obj.getXPOS() != null) {
                        Saver.saveSigned(buffer, start + 2, start + 3, obj.getXPOS());
                    }

                    if (obj.getYPOS() != null) {
                        Saver.saveSigned(buffer, start + 4, start + 5, obj.getYPOS());
                    }

                    if (obj.getFORMAT() != null) {
                        Saver.saveUnsigned(buffer, start + 6, start + 6, obj.getFORMAT());
                    }

                    if (obj.getRES() != null) {
                        Saver.saveUnsigned(buffer, start + 7, start + 7, obj.getRES());
                    }

                    if (obj.getWIDTH() != null) {
                        Saver.saveUnsigned(buffer, start + 8, start + 9, obj.getWIDTH());
                    }

                    if (obj.getHEIGHT() != null) {
                        Saver.saveUnsigned(buffer, start + 10, start + 11, obj.getHEIGHT());
                    }

                    buffer[start] = (byte) 209;
                    buffer[start + 1] = (byte) (length - 2);
                }

                case GCBIMG obj -> {
                    m.setTripletId(145);
                    length = 8;
                    if (obj.getFORMAT() != null) {
                        Saver.saveUnsigned(buffer, start + 2, start + 2, obj.getFORMAT());
                    }

                    if (obj.getRES() != null) {
                        Saver.saveUnsigned(buffer, start + 3, start + 3, obj.getRES());
                    }

                    if (obj.getWIDTH() != null) {
                        Saver.saveUnsigned(buffer, start + 4, start + 5, obj.getWIDTH());
                    }

                    if (obj.getHEIGHT() != null) {
                        Saver.saveUnsigned(buffer, start + 6, start + 7, obj.getHEIGHT());
                    }

                    buffer[start] = (byte) 145;
                    buffer[start + 1] = (byte) (length - 2);
                }

                case GBOX obj -> {
                    m.setTripletId(192);
                    length = 12;
                    if (obj.getHAXIS() != null) {
                        length = 14;
                    }

                    if (obj.getVAXIS() != null) {
                        length = 16;
                    }

                    if (obj.getRES() != null) {
                        Saver.saveUnsigned(buffer, start + 2, start + 3, obj.getRES());
                    }

                    if (obj.getXPOS0() != null) {
                        Saver.saveSigned(buffer, start + 4, start + 5, obj.getXPOS0());
                    }

                    if (obj.getYPOS0() != null) {
                        Saver.saveSigned(buffer, start + 6, start + 7, obj.getYPOS0());
                    }

                    if (obj.getXPOS1() != null) {
                        Saver.saveSigned(buffer, start + 8, start + 9, obj.getXPOS1());
                    }

                    if (obj.getYPOS1() != null) {
                        Saver.saveSigned(buffer, start + 10, start + 11, obj.getYPOS1());
                    }

                    if (obj.getHAXIS() != null) {
                        Saver.saveUnsigned(buffer, start + 12, start + 13, obj.getHAXIS());
                    }

                    if (obj.getVAXIS() != null) {
                        Saver.saveUnsigned(buffer, start + 14, start + 15, obj.getVAXIS());

                    }

                    buffer[start] = (byte) 192;
                    buffer[start + 1] = (byte) (length - 2);
                }

                case GCBOX obj -> {
                    m.setTripletId(128);
                    length = 8;
                    if (obj.getHAXIS() != null) {
                        length = 10;
                    }

                    if (obj.getVAXIS() != null) {
                        length = 12;
                    }

                    if (obj.getRES() != null) {
                        Saver.saveUnsigned(buffer, start + 2, start + 3, obj.getRES());
                    }

                    if (obj.getXPOS1() != null) {
                        Saver.saveSigned(buffer, start + 4, start + 5, obj.getXPOS1());
                    }

                    if (obj.getYPOS1() != null) {
                        Saver.saveSigned(buffer, start + 6, start + 7, obj.getYPOS1());
                    }

                    if (obj.getHAXIS() != null) {
                        Saver.saveUnsigned(buffer, start + 8, start + 9, obj.getHAXIS());
                    }

                    if (obj.getVAXIS() != null) {
                        Saver.saveUnsigned(buffer, start + 10, start + 11, obj.getVAXIS());

                    }

                    buffer[start] = (byte) 128;
                    buffer[start + 1] = (byte) (length - 2);
                }

                case GCHST obj -> {
                    m.setTripletId(195);
                    length = 6;
                    if (obj.getXPOS() != null) {
                        Saver.saveSigned(buffer, start + 2, start + 3, obj.getXPOS());
                    }

                    if (obj.getYPOS() != null) {
                        Saver.saveSigned(buffer, start + 4, start + 5, obj.getYPOS());
                    }

                    if (obj.getCP() != null) {
                        {
                            int size = Saver.save(buffer, start + 6, obj.getCP(), charset);
                            length = Math.max(length, 6 + size);
                        }
                    }

                    buffer[start] = (byte) 195;
                    buffer[start + 1] = (byte) (length - 2);
                }

                case GCCHST obj -> {
                    m.setTripletId(131);
                    if (obj.getCP() != null) {
                        {
                            int size = Saver.save(buffer, start + 2, obj.getCP(), charset);
                            length = Math.max(length, 2 + size);
                        }
                    }

                    if (length == 0) length = 2;
                    buffer[start] = (byte) 131;
                    buffer[start + 1] = (byte) (length - 2);
                }

                case GCOMT obj -> {
                    m.setTripletId(1);

                    if (obj.getDATA() != null) {
                        {
                            int size = Saver.save(buffer, start + 2, obj.getDATA());
                            length = Math.max(length, 2 + size);
                        }
                    }

                    if (length == 0) length = 2;
                    buffer[start] = 1;
                    buffer[start + 1] = (byte) (length - 2);
                }

                case GEAR obj -> {
                    m.setTripletId(96);

                    if (obj.getDATA() != null) {
                        {
                            int size = Saver.save(buffer, start + 2, obj.getDATA());
                            length = Math.max(length, 2 + size);
                        }
                    }

                    if (length == 0) length = 2;
                    buffer[start] = 96;
                    buffer[start + 1] = (byte) (length - 2);
                }

                case GEIMG obj -> {
                    m.setTripletId(147);

                    if (obj.getDATA() != null) {
                        {
                            int size = Saver.save(buffer, start + 2, obj.getDATA());
                            length = Math.max(length, 2 + size);
                        }
                    }

                    if (length == 0) length = 2;
                    buffer[start] = (byte) 147;
                    buffer[start + 1] = (byte) (length - 2);
                }

                case GEPROL obj -> {
                    m.setTripletId(62);
                    length = 2;
                    if (obj.getRES() != null) {
                        Saver.saveUnsigned(buffer, start + 1, start + 1, obj.getRES());
                    }

                    buffer[start] = 62;
                }

                case GFLT obj -> {
                    m.setTripletId(197);
                    {
                        int size = binary_GFLTRG(buffer, start + 2, obj.getRg());
                        length = Math.max(length, 2 + size);
                    }

                    if (length == 0) length = 2;
                    buffer[start] = (byte) 197;
                    buffer[start + 1] = (byte) (length - 2);
                }

                case GCFLT obj -> {
                    m.setTripletId(133);
                    {
                        int size = binary_GCFLTRG(buffer, start + 2, obj.getRg());
                        length = Math.max(length, 2 + size);
                    }

                    if (length == 0) length = 2;
                    buffer[start] = (byte) 133;
                    buffer[start + 1] = (byte) (length - 2);
                }

                case GFARC obj -> {
                    m.setTripletId(199);
                    length = 8;
                    if (obj.getXPOS() != null) {
                        Saver.saveSigned(buffer, start + 2, start + 3, obj.getXPOS());
                    }

                    if (obj.getYPOS() != null) {
                        Saver.saveSigned(buffer, start + 4, start + 5, obj.getYPOS());
                    }

                    if (obj.getMH() != null) {
                        Saver.saveUnsigned(buffer, start + 6, start + 6, obj.getMH());
                    }

                    if (obj.getMFR() != null) {
                        Saver.saveUnsigned(buffer, start + 7, start + 7, obj.getMFR());
                    }

                    buffer[start] = (byte) 199;
                    buffer[start + 1] = (byte) (length - 2);
                }

                case GCFARC obj -> {
                    m.setTripletId(135);
                    length = 4;
                    if (obj.getMH() != null) {
                        Saver.saveUnsigned(buffer, start + 2, start + 2, obj.getMH());
                    }

                    if (obj.getMFR() != null) {
                        Saver.saveUnsigned(buffer, start + 3, start + 3, obj.getMFR());
                    }

                    buffer[start] = (byte) 135;
                    buffer[start + 1] = (byte) (length - 2);
                }

                case GIMD obj -> {
                    m.setTripletId(146);
                    if (obj.getDATA() != null) {
                        {
                            int size = Saver.save(buffer, start + 2, obj.getDATA());
                            length = Math.max(length, 2 + size);
                        }
                    }

                    if (length == 0) length = 2;
                    buffer[start] = (byte) 146;
                    buffer[start + 1] = (byte) (length - 2);
                }

                case GLINE obj -> {
                    m.setTripletId(193);
                    {
                        int size = binary_GLINERG(buffer, start + 2, obj.getRg());
                        length = Math.max(length, 2 + size);
                    }

                    if (length == 0) length = 2;
                    buffer[start] = (byte) 193;
                    buffer[start + 1] = (byte) (length - 2);
                }

                case GCLINE obj -> {
                    m.setTripletId(129);
                    {
                        int size = binary_GCLINERG(buffer, start + 2, obj.getRg());
                        length = Math.max(length, 2 + size);
                    }

                    if (length == 0) length = 2;
                    buffer[start] = (byte) 129;
                    buffer[start + 1] = (byte) (length - 2);
                }

                case GMRK obj -> {
                    m.setTripletId(194);
                    {
                        int size = binary_GMRKRG(buffer, start + 2, obj.getRg());
                        length = Math.max(length, 2 + size);
                    }

                    if (length == 0) length = 2;
                    buffer[start] = (byte) 194;
                    buffer[start + 1] = (byte) (length - 2);
                }

                case GCMRK obj -> {
                    m.setTripletId(130);
                    {
                        int size = binary_GCMRKRG(buffer, start + 2, obj.getRg());
                        length = Math.max(length, 2 + size);
                    }

                    if (length == 0) length = 2;
                    buffer[start] = (byte) 130;
                    buffer[start + 1] = (byte) (length - 2);
                }

                case GNOP1 obj -> {
                    m.setTripletId(0);
                    buffer[start] = 0;
                    length = 1;
                }

                case GPARC obj -> {
                    m.setTripletId(227);
                    length = 20;
                    if (obj.getXPOS() != null) {
                        Saver.saveSigned(buffer, start + 2, start + 3, obj.getXPOS());
                    }

                    if (obj.getYPOS() != null) {
                        Saver.saveSigned(buffer, start + 4, start + 5, obj.getYPOS());
                    }

                    if (obj.getXCENT() != null) {
                        Saver.saveSigned(buffer, start + 6, start + 7, obj.getXCENT());
                    }

                    if (obj.getYCENT() != null) {
                        Saver.saveSigned(buffer, start + 8, start + 9, obj.getYCENT());
                    }

                    if (obj.getMH() != null) {
                        Saver.saveUnsigned(buffer, start + 10, start + 10, obj.getMH());
                    }

                    if (obj.getMFR() != null) {
                        Saver.saveUnsigned(buffer, start + 11, start + 11, obj.getMFR());
                    }

                    if (obj.getSTART() != null) {
                        Saver.saveSigned(buffer, start + 12, start + 15, obj.getSTART());
                    }

                    if (obj.getSWEEP() != null) {
                        Saver.saveSigned(buffer, start + 16, start + 19, obj.getSWEEP());
                    }

                    buffer[start] = (byte) 227;
                    buffer[start + 1] = (byte) (length - 2);
                }

                case GCPARC obj -> {
                    m.setTripletId(163);
                    length = 16;
                    if (obj.getXCENT() != null) {
                        Saver.saveSigned(buffer, start + 2, start + 3, obj.getXCENT());
                    }

                    if (obj.getYCENT() != null) {
                        Saver.saveSigned(buffer, start + 4, start + 5, obj.getYCENT());
                    }

                    if (obj.getMH() != null) {
                        Saver.saveUnsigned(buffer, start + 6, start + 6, obj.getMH());
                    }

                    if (obj.getMFR() != null) {
                        Saver.saveUnsigned(buffer, start + 7, start + 7, obj.getMFR());
                    }

                    if (obj.getSTART() != null) {
                        Saver.saveSigned(buffer, start + 8, start + 11, obj.getSTART());
                    }

                    if (obj.getSWEEP() != null) {
                        Saver.saveSigned(buffer, start + 12, start + 15, obj.getSWEEP());
                    }

                    buffer[start] = (byte) 163;
                    buffer[start + 1] = (byte) (length - 2);
                }

                case GRLINE obj -> {
                    m.setTripletId(225);
                    length = 6;
                    {
                        int size = binary_GRLINERG(buffer, start + 6, obj.getRg());
                        length = Math.max(length, 6 + size);
                    }

                    if (obj.getXPOS() != null) {
                        Saver.saveSigned(buffer, start + 2, start + 3, obj.getXPOS());
                    }

                    if (obj.getYPOS() != null) {
                        Saver.saveSigned(buffer, start + 4, start + 5, obj.getYPOS());
                    }

                    buffer[start] = (byte) 225;
                    buffer[start + 1] = (byte) (length - 2);
                }

                case GCRLINE obj -> {
                    m.setTripletId(161);
                    {
                        int size = binary_GCRLINERG(buffer, start + 2, obj.getRg());
                        length = Math.max(length, 2 + size);
                    }

                    if (length == 0) length = 2;
                    buffer[start] = (byte) 161;
                    buffer[start + 1] = (byte) (length - 2);
                }

                case GSGCH obj -> {
                    m.setTripletId(4);
                    length = 2;
                    buffer[start] = 4;
                    buffer[start + 1] = (byte) (length - 2);
                }

                case GSAP obj -> {
                    m.setTripletId(34);
                    length = 10;
                    if (obj.getP() != null) {
                        Saver.saveSigned(buffer, start + 2, start + 3, obj.getP());
                    }

                    if (obj.getQ() != null) {
                        Saver.saveSigned(buffer, start + 4, start + 5, obj.getQ());
                    }

                    if (obj.getR() != null) {
                        Saver.saveSigned(buffer, start + 6, start + 7, obj.getR());
                    }

                    if (obj.getS() != null) {
                        Saver.saveSigned(buffer, start + 8, start + 9, obj.getS());
                    }

                    buffer[start] = 34;
                    buffer[start + 1] = (byte) (length - 2);
                }

                case GSBMX obj -> {
                    m.setTripletId(13);
                    length = 2;
                    if (obj.getMODE() != null) {
                        Saver.saveUnsigned(buffer, start + 1, start + 1, obj.getMODE());
                    }

                    buffer[start] = 13;
                }

                case GSCA obj -> {
                    m.setTripletId(52);
                    length = 6;
                    if (obj.getXPOS() != null) {
                        Saver.saveSigned(buffer, start + 2, start + 3, obj.getXPOS());
                    }

                    if (obj.getYPOS() != null) {
                        Saver.saveSigned(buffer, start + 4, start + 5, obj.getYPOS());
                    }

                    buffer[start] = 52;
                    buffer[start + 1] = (byte) (length - 2);
                }

                case GSCC obj -> {
                    m.setTripletId(51);
                    length = 6;
                    if (obj.getCELLWFR() != null) {
                        length = 8;
                    }

                    if (obj.getCELLHFR() != null) {
                        length = 10;
                    }

                    if (obj.getCELLWI() != null) {
                        Saver.saveSigned(buffer, start + 2, start + 3, obj.getCELLWI());
                    }

                    if (obj.getCELLHI() != null) {
                        Saver.saveSigned(buffer, start + 4, start + 5, obj.getCELLHI());
                    }

                    if (obj.getCELLWFR() != null) {
                        Saver.saveUnsigned(buffer, start + 6, start + 7, obj.getCELLWFR());
                    }

                    if (obj.getCELLHFR() != null) {
                        Saver.saveUnsigned(buffer, start + 8, start + 9, obj.getCELLHFR());

                    }

                    buffer[start] = 51;
                    buffer[start + 1] = (byte) (length - 2);
                }

                case GSCD obj -> {
                    m.setTripletId(58);
                    length = 2;
                    if (obj.getDIRECTION() != null) {
                        Saver.saveUnsigned(buffer, start + 1, start + 1, obj.getDIRECTION());
                    }

                    buffer[start] = 58;
                }

                case GSCR obj -> {
                    m.setTripletId(57);
                    length = 2;
                    if (obj.getPREC() != null) {
                        Saver.saveUnsigned(buffer, start + 1, start + 1, obj.getPREC());
                    }

                    buffer[start] = 57;
                }

                case GSCS obj -> {
                    m.setTripletId(56);
                    length = 2;
                    if (obj.getLCID() != null) {
                        Saver.saveUnsigned(buffer, start + 1, start + 1, obj.getLCID());
                    }

                    buffer[start] = 56;
                }

                case GSCH obj -> {
                    m.setTripletId(53);
                    length = 6;
                    if (obj.getHX() != null) {
                        Saver.saveSigned(buffer, start + 2, start + 3, obj.getHX());
                    }

                    if (obj.getHY() != null) {
                        Saver.saveSigned(buffer, start + 4, start + 5, obj.getHY());
                    }

                    buffer[start] = 53;
                    buffer[start + 1] = (byte) (length - 2);
                }

                case GSCOL obj -> {
                    m.setTripletId(10);
                    length = 2;
                    if (obj.getCOL() != null) {
                        Saver.saveUnsigned(buffer, start + 1, start + 1, obj.getCOL());
                    }

                    buffer[start] = 10;
                }

                case GSCP obj -> {
                    m.setTripletId(33);
                    length = 6;
                    if (obj.getXPOS() != null) {
                        Saver.saveSigned(buffer, start + 2, start + 3, obj.getXPOS());
                    }

                    if (obj.getYPOS() != null) {
                        Saver.saveSigned(buffer, start + 4, start + 5, obj.getYPOS());
                    }

                    buffer[start] = 33;
                    buffer[start + 1] = (byte) (length - 2);
                }

                case GSECOL obj -> {
                    m.setTripletId(38);
                    length = 4;
                    if (obj.getCOLOR() != null) {
                        Saver.saveUnsigned(buffer, start + 2, start + 3, obj.getCOLOR());
                    }

                    buffer[start] = 38;
                    buffer[start + 1] = (byte) (length - 2);
                }

                case GSFLW obj -> {
                    m.setTripletId(17);
                    length = 4;
                    if (obj.getMH() != null) {
                        Saver.saveUnsigned(buffer, start + 2, start + 2, obj.getMH());
                    }

                    if (obj.getMFR() != null) {
                        Saver.saveUnsigned(buffer, start + 3, start + 3, obj.getMFR());
                    }

                    buffer[start] = 17;
                    buffer[start + 1] = (byte) (length - 2);
                }

                case GSLT obj -> {
                    m.setTripletId(24);
                    length = 2;
                    if (obj.getLINETYPE() != null) {
                        Saver.saveUnsigned(buffer, start + 1, start + 1, obj.getLINETYPE());
                    }

                    buffer[start] = 24;
                }

                case GSLW obj -> {
                    m.setTripletId(25);
                    length = 2;
                    if (obj.getMH() != null) {
                        Saver.saveUnsigned(buffer, start + 1, start + 1, obj.getMH());
                    }

                    buffer[start] = 25;
                }

                case GSMC obj -> {
                    m.setTripletId(55);
                    length = 6;
                    if (obj.getCELLWI() != null) {
                        Saver.saveSigned(buffer, start + 2, start + 3, obj.getCELLWI());
                    }

                    if (obj.getCELLHI() != null) {
                        Saver.saveSigned(buffer, start + 4, start + 5, obj.getCELLHI());
                    }

                    buffer[start] = 55;
                    buffer[start + 1] = (byte) (length - 2);
                }

                case GSMP obj -> {
                    m.setTripletId(59);
                    length = 2;
                    if (obj.getPREC() != null) {
                        Saver.saveUnsigned(buffer, start + 1, start + 1, obj.getPREC());
                    }

                    buffer[start] = 59;
                }

                case GSMS obj -> {
                    m.setTripletId(60);
                    length = 2;
                    if (obj.getLCID() != null) {
                        Saver.saveUnsigned(buffer, start + 1, start + 1, obj.getLCID());
                    }

                    buffer[start] = 60;
                }

                case GSMT obj -> {
                    m.setTripletId(41);
                    length = 2;
                    if (obj.getMCPT() != null) {
                        Saver.saveUnsigned(buffer, start + 1, start + 1, obj.getMCPT());
                    }

                    buffer[start] = 41;
                }

                case GSMX obj -> {
                    m.setTripletId(12);
                    length = 2;
                    if (obj.getMODE() != null) {
                        Saver.saveUnsigned(buffer, start + 1, start + 1, obj.getMODE());
                    }

                    buffer[start] = 12;
                }

                case GSPS obj -> {
                    m.setTripletId(8);
                    length = 2;
                    if (obj.getLCID() != null) {
                        Saver.saveUnsigned(buffer, start + 1, start + 1, obj.getLCID());
                    }

                    buffer[start] = 8;
                }

                case GSPT obj -> {
                    m.setTripletId(40);
                    length = 2;
                    if (obj.getPATT() != null) {
                        Saver.saveUnsigned(buffer, start + 1, start + 1, obj.getPATT());
                    }

                    buffer[start] = 40;
                }

                case GSPCOL obj -> {
                    m.setTripletId(178);
                    length = 12;
                    if (obj.getRES1() != null) {
                        Saver.saveUnsigned(buffer, start + 2, start + 2, obj.getRES1());
                    }

                    if (obj.getCOLSPCE() != null) {
                        Saver.saveUnsigned(buffer, start + 3, start + 3, obj.getCOLSPCE());
                    }

                    if (obj.getRES2() != null) {
                        Saver.saveUnsigned(buffer, start + 4, start + 7, obj.getRES2());
                    }

                    if (obj.getCOLSIZE1() != null) {
                        Saver.saveUnsigned(buffer, start + 8, start + 8, obj.getCOLSIZE1());
                    }

                    if (obj.getCOLSIZE2() != null) {
                        Saver.saveUnsigned(buffer, start + 9, start + 9, obj.getCOLSIZE2());
                    }

                    if (obj.getCOLSIZE3() != null) {
                        Saver.saveUnsigned(buffer, start + 10, start + 10, obj.getCOLSIZE3());
                    }

                    if (obj.getCOLSIZE4() != null) {
                        Saver.saveUnsigned(buffer, start + 11, start + 11, obj.getCOLSIZE4());
                    }

                    if (obj.getCOLVALUE() != null) {
                        {
                            int size = Saver.save(buffer, start + 12, obj.getCOLVALUE());
                            length = Math.max(length, 12 + size);
                        }
                    }

                    buffer[start] = (byte) 178;
                    buffer[start + 1] = (byte) (length - 2);
                }

                case GSLE obj -> {
                    m.setTripletId(26);
                    length = 2;
                    if (obj.getLINEEND() != null) {
                        Saver.saveUnsigned(buffer, start + 1, start + 1, obj.getLINEEND());
                    }

                    buffer[start] = 26;
                }

                case GSLJ obj -> {
                    m.setTripletId(27);
                    length = 2;
                    if (obj.getLINEJOIN() != null) {
                        Saver.saveUnsigned(buffer, start + 1, start + 1, obj.getLINEJOIN());
                    }

                    buffer[start] = 27;
                }

                case GCBEZ obj -> {
                    m.setTripletId(229);
                    {
                        int size = binary_GCBEZRG(buffer, start + 2, obj.getRg());
                        length = Math.max(length, 2 + size);
                    }

                    if (length == 0) length = 2;
                    buffer[start] = (byte) 229;
                    buffer[start + 1] = (byte) (length - 2);
                }

                case GCCBEZ obj -> {
                    m.setTripletId(165);
                    {
                        int size = binary_GCCBEZRG(buffer, start + 2, obj.getRg());
                        length = Math.max(length, 2 + size);
                    }

                    if (length == 0) length = 2;
                    buffer[start] = (byte) 165;
                    buffer[start + 1] = (byte) (length - 2);
                }

                case WindowSpecification obj -> {
                    m.setTripletId(246);
                    length = 20;
                    if (obj.getFLAGS() != null) {
                        Saver.saveUnsigned(buffer, start + 2, start + 2, obj.getFLAGS());
                    }

                    if (obj.getRES3() != null) {
                        Saver.saveUnsigned(buffer, start + 3, start + 3, obj.getRES3());
                    }

                    if (obj.getCFORMAT() != null) {
                        Saver.saveUnsigned(buffer, start + 4, start + 4, obj.getCFORMAT());
                    }

                    if (obj.getUBASE() != null) {
                        Saver.saveUnsigned(buffer, start + 5, start + 5, obj.getUBASE());
                    }

                    if (obj.getXRESOL() != null) {
                        Saver.saveUnsigned(buffer, start + 6, start + 7, obj.getXRESOL());
                    }

                    if (obj.getYRESOL() != null) {
                        Saver.saveUnsigned(buffer, start + 8, start + 9, obj.getYRESOL());
                    }

                    if (obj.getIMGXYRES() != null) {
                        Saver.saveUnsigned(buffer, start + 10, start + 11, obj.getIMGXYRES());
                    }

                    if (obj.getXLWIND() != null) {
                        Saver.saveSigned(buffer, start + 12, start + 13, obj.getXLWIND());
                    }

                    if (obj.getXRWIND() != null) {
                        Saver.saveSigned(buffer, start + 14, start + 15, obj.getXRWIND());
                    }

                    if (obj.getYBWIND() != null) {
                        Saver.saveSigned(buffer, start + 16, start + 17, obj.getYBWIND());
                    }

                    if (obj.getYTWIND() != null) {
                        Saver.saveSigned(buffer, start + 18, start + 19, obj.getYTWIND());
                    }

                    buffer[start] = (byte) 246;
                    buffer[start + 1] = (byte) (length - 2);
                }

                case DrawingOrderSubset obj -> {
                    m.setTripletId(247);
                    length = 2;
                    buffer[start] = (byte) 247;
                    buffer[start + 1] = (byte) (length - 2);
                }

                default -> throw new IllegalArgumentException("unknown triplet: " + m);
            }
            start += length;
        }

        return start - bstart;
    }

    int binary_GFLTRG(byte[] buffer, int bstart, List<GFLTRG> triplets) {
        int start = bstart;
        for (GFLTRG obj : triplets) {
            int length = _GFLTRG(obj, buffer, start);
            start += length;
        }

        return start - bstart;
    }

    int binary_GCFLTRG(byte[] buffer, int bstart, List<GCFLTRG> triplets) {
        int start = bstart;
        for (GCFLTRG obj : triplets) {
            int length = _GCFLTRG(obj, buffer, start);
            start += length;
        }

        return start - bstart;
    }

    int binary_GLINERG(byte[] buffer, int bstart, List<GLINERG> triplets) {
        int start = bstart;
        for (GLINERG obj : triplets) {
            int length = _GLINERG(obj, buffer, start);
            start += length;
        }

        return start - bstart;
    }

    int binary_GCLINERG(byte[] buffer, int bstart, List<GCLINERG> triplets) {
        int start = bstart;
        for (GCLINERG obj : triplets) {
            int length = _GCLINERG(obj, buffer, start);
            start += length;
        }

        return start - bstart;
    }

    int binary_GMRKRG(byte[] buffer, int bstart, List<GMRKRG> triplets) {
        int start = bstart;
        for (GMRKRG obj : triplets) {
            int length = _GMRKRG(obj, buffer, start);
            start += length;
        }

        return start - bstart;
    }

    int binary_GCMRKRG(byte[] buffer, int bstart, List<GCMRKRG> triplets) {
        int start = bstart;
        for (GCMRKRG obj : triplets) {
            int length = _GCMRKRG(obj, buffer, start);
            start += length;
        }

        return start - bstart;
    }

    int binary_GRLINERG(byte[] buffer, int bstart, List<GRLINERG> triplets) {
        int start = bstart;
        for (GRLINERG obj : triplets) {
            int length = _GRLINERG(obj, buffer, start);
            start += length;
        }

        return start - bstart;
    }

    int binary_GCRLINERG(byte[] buffer, int bstart, List<GCRLINERG> triplets) {
        int start = bstart;
        for (GCRLINERG obj : triplets) {
            int length = _GCRLINERG(obj, buffer, start);
            start += length;
        }

        return start - bstart;
    }

    int binary_GCBEZRG(byte[] buffer, int bstart, List<GCBEZRG> triplets) {
        int start = bstart;
        for (GCBEZRG obj : triplets) {
            int length = _GCBEZRG(obj, buffer, start);
            start += length;
        }

        return start - bstart;
    }

    int binary_GCCBEZRG(byte[] buffer, int bstart, List<GCCBEZRG> triplets) {
        int start = bstart;
        for (GCCBEZRG obj : triplets) {
            int length = _GCCBEZRG(obj, buffer, start);
            start += length;
        }

        return start - bstart;
    }

    int _GFLTRG(GFLTRG obj, byte[] buffer, int start) {
        if (obj.getXPOS() != null) {
            Saver.saveSigned(buffer, start, start + 1, obj.getXPOS());
        }

        if (obj.getYPOS() != null) {
            Saver.saveSigned(buffer, start + 2, start + 3, obj.getYPOS());
        }

        return 4;
    }

    int _GCFLTRG(GCFLTRG obj, byte[] buffer, int start) {
        if (obj.getXPOS() != null) {
            Saver.saveSigned(buffer, start, start + 1, obj.getXPOS());
        }

        if (obj.getYPOS() != null) {
            Saver.saveSigned(buffer, start + 2, start + 3, obj.getYPOS());
        }

        return 4;
    }

    int _GLINERG(GLINERG obj, byte[] buffer, int start) {
        if (obj.getXPOS() != null) {
            Saver.saveSigned(buffer, start, start + 1, obj.getXPOS());
        }

        if (obj.getYPOS() != null) {
            Saver.saveSigned(buffer, start + 2, start + 3, obj.getYPOS());
        }

        return 4;
    }

    int _GCLINERG(GCLINERG obj, byte[] buffer, int start) {
        if (obj.getXPOS() != null) {
            Saver.saveSigned(buffer, start, start + 1, obj.getXPOS());
        }

        if (obj.getYPOS() != null) {
            Saver.saveSigned(buffer, start + 2, start + 3, obj.getYPOS());
        }

        return 4;
    }

    int _GMRKRG(GMRKRG obj, byte[] buffer, int start) {
        if (obj.getXPOS() != null) {
            Saver.saveSigned(buffer, start, start + 1, obj.getXPOS());
        }

        if (obj.getYPOS() != null) {
            Saver.saveSigned(buffer, start + 2, start + 3, obj.getYPOS());
        }

        return 4;
    }

    int _GCMRKRG(GCMRKRG obj, byte[] buffer, int start) {
        if (obj.getXPOS() != null) {
            Saver.saveSigned(buffer, start, start + 1, obj.getXPOS());
        }

        if (obj.getYPOS() != null) {
            Saver.saveSigned(buffer, start + 2, start + 3, obj.getYPOS());
        }

        return 4;
    }

    int _GRLINERG(GRLINERG obj, byte[] buffer, int start) {
        if (obj.getXOSSF() != null) {
            Saver.saveSigned(buffer, start, start, obj.getXOSSF());
        }

        if (obj.getYOFFS() != null) {
            Saver.saveSigned(buffer, start + 1, start + 1, obj.getYOFFS());
        }

        return 2;
    }

    int _GCRLINERG(GCRLINERG obj, byte[] buffer, int start) {
        if (obj.getXOSSF() != null) {
            Saver.saveSigned(buffer, start, start, obj.getXOSSF());
        }

        if (obj.getYOFFS() != null) {
            Saver.saveSigned(buffer, start + 1, start + 1, obj.getYOFFS());
        }

        return 2;
    }

    int _GCBEZRG(GCBEZRG obj, byte[] buffer, int start) {
        if (obj.getXPOS() != null) {
            Saver.saveSigned(buffer, start, start + 1, obj.getXPOS());
        }

        if (obj.getYPOS() != null) {
            Saver.saveSigned(buffer, start + 2, start + 3, obj.getYPOS());
        }

        return 4;
    }

    int _GCCBEZRG(GCCBEZRG obj, byte[] buffer, int start) {
        if (obj.getXPOS() != null) {
            Saver.saveSigned(buffer, start, start + 1, obj.getXPOS());
        }

        if (obj.getYPOS() != null) {
            Saver.saveSigned(buffer, start + 2, start + 3, obj.getYPOS());
        }

        return 4;
    }

    int binary_cs(byte[] buffer, int bstart, List<Triplet> triplets) {
        int start = bstart;
        boolean nextCSisUnChained = true;
        Triplet lastTriplet = triplets.isEmpty() ? null : triplets.getLast();
        for (Triplet m : triplets) {
            int length = 0;
            if (nextCSisUnChained) {
                buffer[start] = 0x2b;
                buffer[start + 1] = (byte) 0xd3;
                start += 2;
                nextCSisUnChained = false;
            }
            start++; // length is not considered to be part of cs -> model error
            switch (m) {
                case AMB obj -> {
                    m.setTripletId(210);
                    length = 3;
                    if (obj.getDSPLCMNT() != null) {
                        Saver.saveSigned(buffer, start + 1, start + 2, obj.getDSPLCMNT());
                    }

                    buffer[start - 1] = Data.toUnsignedByte(length + 1)[0]; // include type
                    if (lastTriplet.equals(m)) {
                        buffer[start] = Data.toUnsignedByte(210 & 0xfe)[0]; // unchain it
                        nextCSisUnChained = true;
                    } else {
                        buffer[start] = Data.toUnsignedByte(210 | 0x01)[0]; // chain it
                    }
                }

                case AMI obj -> {
                    m.setTripletId(198);
                    length = 3;
                    if (obj.getDSPLCMNT() != null) {
                        Saver.saveSigned(buffer, start + 1, start + 2, obj.getDSPLCMNT());
                    }

                    buffer[start - 1] = Data.toUnsignedByte(length + 1)[0]; // include type
                    if (lastTriplet.equals(m)) {
                        buffer[start] = Data.toUnsignedByte(198 & 0xfe)[0]; // unchain it
                        nextCSisUnChained = true;
                    } else {
                        buffer[start] = Data.toUnsignedByte(198 | 0x01)[0]; // chain it
                    }
                }

                case BLN obj -> {
                    m.setTripletId(216);
                    length = 1;
                    buffer[start - 1] = Data.toUnsignedByte(length + 1)[0]; // include type
                    if (lastTriplet.equals(m)) {
                        buffer[start] = Data.toUnsignedByte(216 & 0xfe)[0]; // unchain it
                        nextCSisUnChained = true;
                    } else {
                        buffer[start] = Data.toUnsignedByte(216 | 0x01)[0]; // chain it
                    }
                }

                case BSU obj -> {
                    m.setTripletId(242);
                    length = 2;
                    if (obj.getLID() != null) {
                        Saver.saveUnsigned(buffer, start + 1, start + 1, obj.getLID());
                    }

                    buffer[start - 1] = Data.toUnsignedByte(length + 1)[0]; // include type
                    if (lastTriplet.equals(m)) {
                        buffer[start] = Data.toUnsignedByte(242 & 0xfe)[0]; // unchain it
                        nextCSisUnChained = true;
                    } else {
                        buffer[start] = Data.toUnsignedByte(242 | 0x01)[0]; // chain it
                    }
                }

                case DBR obj -> {
                    m.setTripletId(230);
                    length = 3;
                    if (obj.getRWIDTH() != null) {
                        length = 5;
                    }

                    if (obj.getRWIDTHFRACTION() != null) {
                        length = 6;
                    }

                    if (obj.getRLENGTH() != null) {
                        Saver.saveSigned(buffer, start + 1, start + 2, obj.getRLENGTH());
                    }

                    if (obj.getRWIDTH() != null) {
                        Saver.saveSigned(buffer, start + 3, start + 4, obj.getRWIDTH());
                    }

                    if (obj.getRWIDTHFRACTION() != null) {
                        Saver.saveSigned(buffer, start + 5, start + 5, obj.getRWIDTHFRACTION());


                    }

                    buffer[start - 1] = Data.toUnsignedByte(length + 1)[0]; // include type
                    if (lastTriplet.equals(m)) {
                        buffer[start] = Data.toUnsignedByte(230 & 0xfe)[0]; // unchain it
                        nextCSisUnChained = true;
                    } else {
                        buffer[start] = Data.toUnsignedByte(230 | 0x01)[0]; // chain it
                    }
                }

                case DIR obj -> {
                    m.setTripletId(228);
                    length = 3;
                    if (obj.getRWIDTH() != null) {
                        length = 5;
                    }

                    if (obj.getRWIDTHFRACTION() != null) {
                        length = 6;
                    }

                    if (obj.getRLENGTH() != null) {
                        Saver.saveSigned(buffer, start + 1, start + 2, obj.getRLENGTH());
                    }

                    if (obj.getRWIDTH() != null) {
                        Saver.saveSigned(buffer, start + 3, start + 4, obj.getRWIDTH());
                    }

                    if (obj.getRWIDTHFRACTION() != null) {
                        Saver.saveSigned(buffer, start + 5, start + 5, obj.getRWIDTHFRACTION());


                    }

                    buffer[start - 1] = Data.toUnsignedByte(length + 1)[0]; // include type
                    if (lastTriplet.equals(m)) {
                        buffer[start] = Data.toUnsignedByte(228 & 0xfe)[0]; // unchain it
                        nextCSisUnChained = true;
                    } else {
                        buffer[start] = Data.toUnsignedByte(228 | 0x01)[0]; // chain it
                    }
                }

                case ESU obj -> {
                    m.setTripletId(244);
                    length = 2;
                    if (obj.getLID() != null) {
                        Saver.saveUnsigned(buffer, start + 1, start + 1, obj.getLID());
                    }

                    buffer[start - 1] = Data.toUnsignedByte(length + 1)[0]; // include type
                    if (lastTriplet.equals(m)) {
                        buffer[start] = Data.toUnsignedByte(244 & 0xfe)[0]; // unchain it
                        nextCSisUnChained = true;
                    } else {
                        buffer[start] = Data.toUnsignedByte(244 | 0x01)[0]; // chain it
                    }
                }

                case NOPCS obj -> {
                    m.setTripletId(248);

                    if (obj.getIGNDATA() != null) {
                        {
                            int size = Saver.save(buffer, start + 1, obj.getIGNDATA());
                            length = Math.max(length, 1 + size);
                        }
                    }

                    if (length == 0) length = 1;
                    buffer[start - 1] = Data.toUnsignedByte(length + 1)[0]; // include type
                    if (lastTriplet.equals(m)) {
                        buffer[start] = Data.toUnsignedByte(248 & 0xfe)[0]; // unchain it
                        nextCSisUnChained = true;
                    } else {
                        buffer[start] = Data.toUnsignedByte(248 | 0x01)[0]; // chain it
                    }
                }

                case OVS obj -> {
                    m.setTripletId(114);
                    length = 4;
                    if (obj.getBYPSIDEN() != null) {
                        Saver.saveUnsigned(buffer, start + 1, start + 1, obj.getBYPSIDEN());
                    }

                    if (obj.getOVERCHAR() != null) {
                        Saver.saveUnsigned(buffer, start + 2, start + 3, obj.getOVERCHAR());
                    }

                    buffer[start - 1] = Data.toUnsignedByte(length + 1)[0]; // include type
                    if (lastTriplet.equals(m)) {
                        buffer[start] = Data.toUnsignedByte(114 & 0xfe)[0]; // unchain it
                        nextCSisUnChained = true;
                    } else {
                        buffer[start] = Data.toUnsignedByte(114 | 0x01)[0]; // chain it
                    }
                }

                case RMB obj -> {
                    m.setTripletId(212);
                    length = 3;
                    if (obj.getINCRMENT() != null) {
                        Saver.saveSigned(buffer, start + 1, start + 2, obj.getINCRMENT());
                    }

                    buffer[start - 1] = Data.toUnsignedByte(length + 1)[0]; // include type
                    if (lastTriplet.equals(m)) {
                        buffer[start] = Data.toUnsignedByte(212 & 0xfe)[0]; // unchain it
                        nextCSisUnChained = true;
                    } else {
                        buffer[start] = Data.toUnsignedByte(212 | 0x01)[0]; // chain it
                    }
                }

                case RMI obj -> {
                    m.setTripletId(200);
                    length = 3;
                    if (obj.getINCRMENT() != null) {
                        Saver.saveSigned(buffer, start + 1, start + 2, obj.getINCRMENT());
                    }

                    buffer[start - 1] = Data.toUnsignedByte(length + 1)[0]; // include type
                    if (lastTriplet.equals(m)) {
                        buffer[start] = Data.toUnsignedByte(200 & 0xfe)[0]; // unchain it
                        nextCSisUnChained = true;
                    } else {
                        buffer[start] = Data.toUnsignedByte(200 | 0x01)[0]; // chain it
                    }
                }

                case RPS obj -> {
                    m.setTripletId(238);
                    length = 3;

                    if (obj.getRLENGTH() != null) {
                        Saver.saveUnsigned(buffer, start + 1, start + 2, obj.getRLENGTH());
                    }

                    if (obj.getRPTDATA() != null) {
                        {
                            int size = Saver.save(buffer, start + 3, obj.getRPTDATA(), charset);
                            length = Math.max(length, 3 + size);
                        }
                    }

                    buffer[start - 1] = Data.toUnsignedByte(length + 1)[0]; // include type
                    if (lastTriplet.equals(m)) {
                        buffer[start] = Data.toUnsignedByte(238 & 0xfe)[0]; // unchain it
                        nextCSisUnChained = true;
                    } else {
                        buffer[start] = Data.toUnsignedByte(238 | 0x01)[0]; // chain it
                    }
                }

                case SBI obj -> {
                    m.setTripletId(208);
                    length = 3;
                    if (obj.getINCRMENT() != null) {
                        Saver.saveSigned(buffer, start + 1, start + 2, obj.getINCRMENT());
                    }

                    buffer[start - 1] = Data.toUnsignedByte(length + 1)[0]; // include type
                    if (lastTriplet.equals(m)) {
                        buffer[start] = Data.toUnsignedByte(208 & 0xfe)[0]; // unchain it
                        nextCSisUnChained = true;
                    } else {
                        buffer[start] = Data.toUnsignedByte(208 | 0x01)[0]; // chain it
                    }
                }

                case SCFL obj -> {
                    m.setTripletId(240);
                    length = 2;
                    if (obj.getLID() != null) {
                        Saver.saveUnsigned(buffer, start + 1, start + 1, obj.getLID());
                    }

                    buffer[start - 1] = Data.toUnsignedByte(length + 1)[0]; // include type
                    if (lastTriplet.equals(m)) {
                        buffer[start] = Data.toUnsignedByte(240 & 0xfe)[0]; // unchain it
                        nextCSisUnChained = true;
                    } else {
                        buffer[start] = Data.toUnsignedByte(240 | 0x01)[0]; // chain it
                    }
                }

                case SEC obj -> {
                    m.setTripletId(128);
                    length = 11;

                    if (obj.getRESERVED() != null) {
                        Saver.saveUnsigned(buffer, start + 1, start + 1, obj.getRESERVED());
                    }

                    if (obj.getCOLSPCE() != null) {
                        Saver.saveUnsigned(buffer, start + 2, start + 2, obj.getCOLSPCE());
                    }

                    if (obj.getCOLSIZE1() != null) {
                        Saver.saveUnsigned(buffer, start + 7, start + 7, obj.getCOLSIZE1());
                    }

                    if (obj.getCOLSIZE2() != null) {
                        Saver.saveUnsigned(buffer, start + 8, start + 8, obj.getCOLSIZE2());
                    }

                    if (obj.getCOLSIZE3() != null) {
                        Saver.saveUnsigned(buffer, start + 9, start + 9, obj.getCOLSIZE3());
                    }

                    if (obj.getCOLSIZE4() != null) {
                        Saver.saveUnsigned(buffer, start + 10, start + 10, obj.getCOLSIZE4());
                    }

                    if (obj.getCOLVALUE() != null) {
                        {
                            int size = Saver.save(buffer, start + 11, obj.getCOLVALUE());
                            length = Math.max(length, 11 + size);
                        }
                    }

                    buffer[start - 1] = Data.toUnsignedByte(length + 1)[0]; // include type
                    if (lastTriplet.equals(m)) {
                        buffer[start] = Data.toUnsignedByte(128 & 0xfe)[0]; // unchain it
                        nextCSisUnChained = true;
                    } else {
                        buffer[start] = Data.toUnsignedByte(128 | 0x01)[0]; // chain it
                    }
                }

                case SIA obj -> {
                    m.setTripletId(194);
                    length = 3;
                    if (obj.getDIRCTION() != null) {
                        length = 4;
                    }

                    if (obj.getADJSTMNT() != null) {
                        Saver.saveSigned(buffer, start + 1, start + 2, obj.getADJSTMNT());
                    }

                    if (obj.getDIRCTION() != null) {
                        Saver.saveUnsigned(buffer, start + 3, start + 3, obj.getDIRCTION());
                    }

                    buffer[start - 1] = Data.toUnsignedByte(length + 1)[0]; // include type
                    if (lastTriplet.equals(m)) {
                        buffer[start] = Data.toUnsignedByte(194 & 0xfe)[0]; // unchain it
                        nextCSisUnChained = true;
                    } else {
                        buffer[start] = Data.toUnsignedByte(194 | 0x01)[0]; // chain it
                    }
                }

                case SIM obj -> {
                    m.setTripletId(192);
                    length = 3;
                    if (obj.getDSPLCMNT() != null) {
                        Saver.saveSigned(buffer, start + 1, start + 2, obj.getDSPLCMNT());
                    }

                    buffer[start - 1] = Data.toUnsignedByte(length + 1)[0]; // include type
                    if (lastTriplet.equals(m)) {
                        buffer[start] = Data.toUnsignedByte(192 & 0xfe)[0]; // unchain it
                        nextCSisUnChained = true;
                    } else {
                        buffer[start] = Data.toUnsignedByte(192 | 0x01)[0]; // chain it
                    }
                }

                case STC obj -> {
                    m.setTripletId(116);
                    length = 3;
                    if (obj.getPRECSION() != null) {
                        length = 4;
                    }

                    if (obj.getFRGCOLOR() != null) {
                        Saver.saveUnsigned(buffer, start + 1, start + 2, obj.getFRGCOLOR());
                    }

                    if (obj.getPRECSION() != null) {
                        Saver.saveUnsigned(buffer, start + 3, start + 3, obj.getPRECSION());
                    }

                    buffer[start - 1] = Data.toUnsignedByte(length + 1)[0]; // include type
                    if (lastTriplet.equals(m)) {
                        buffer[start] = Data.toUnsignedByte(116 & 0xfe)[0]; // unchain it
                        nextCSisUnChained = true;
                    } else {
                        buffer[start] = Data.toUnsignedByte(116 | 0x01)[0]; // chain it
                    }
                }

                case STO obj -> {
                    m.setTripletId(246);
                    length = 5;
                    if (obj.getIORNTION() != null) {
                        Saver.saveUnsigned(buffer, start + 1, start + 2, obj.getIORNTION());
                    }

                    if (obj.getBORNTION() != null) {
                        Saver.saveUnsigned(buffer, start + 3, start + 4, obj.getBORNTION());
                    }

                    buffer[start - 1] = Data.toUnsignedByte(length + 1)[0]; // include type
                    if (lastTriplet.equals(m)) {
                        buffer[start] = Data.toUnsignedByte(246 & 0xfe)[0]; // unchain it
                        nextCSisUnChained = true;
                    } else {
                        buffer[start] = Data.toUnsignedByte(246 | 0x01)[0]; // chain it
                    }
                }

                case SVI obj -> {
                    m.setTripletId(196);
                    length = 3;
                    if (obj.getINCRMENT() != null) {
                        Saver.saveSigned(buffer, start + 1, start + 2, obj.getINCRMENT());
                    }

                    buffer[start - 1] = Data.toUnsignedByte(length + 1)[0]; // include type
                    if (lastTriplet.equals(m)) {
                        buffer[start] = Data.toUnsignedByte(196 & 0xfe)[0]; // unchain it
                        nextCSisUnChained = true;
                    } else {
                        buffer[start] = Data.toUnsignedByte(196 | 0x01)[0]; // chain it
                    }
                }

                case TBM obj -> {
                    m.setTripletId(120);
                    length = 2;
                    if (obj.getPRECSION() != null) {
                        length = 3;
                    }

                    if (obj.getINCRMENT() != null) {
                        length = 5;
                    }

                    if (obj.getDIRCTION() != null) {
                        Saver.saveUnsigned(buffer, start + 1, start + 1, obj.getDIRCTION());
                    }

                    if (obj.getPRECSION() != null) {
                        Saver.saveUnsigned(buffer, start + 2, start + 2, obj.getPRECSION());
                    }

                    if (obj.getINCRMENT() != null) {
                        Saver.saveSigned(buffer, start + 3, start + 4, obj.getINCRMENT());


                    }

                    buffer[start - 1] = Data.toUnsignedByte(length + 1)[0]; // include type
                    if (lastTriplet.equals(m)) {
                        buffer[start] = Data.toUnsignedByte(120 & 0xfe)[0]; // unchain it
                        nextCSisUnChained = true;
                    } else {
                        buffer[start] = Data.toUnsignedByte(120 | 0x01)[0]; // chain it
                    }
                }

                case TRN obj -> {
                    m.setTripletId(218);
                    if (obj.getTRNDATA() != null) {
                        {
                            int size = Saver.save(buffer, start + 1, obj.getTRNDATA());
                            length = Math.max(length, 1 + size);
                        }
                    }

                    if (length == 0) length = 1;
                    buffer[start - 1] = Data.toUnsignedByte(length + 1)[0]; // include type
                    if (lastTriplet.equals(m)) {
                        buffer[start] = Data.toUnsignedByte(218 & 0xfe)[0]; // unchain it
                        nextCSisUnChained = true;
                    } else {
                        buffer[start] = Data.toUnsignedByte(218 | 0x01)[0]; // chain it
                    }
                }

                case USC obj -> {
                    m.setTripletId(118);
                    length = 2;
                    if (obj.getBYPSIDEN() != null) {
                        Saver.saveUnsigned(buffer, start + 1, start + 1, obj.getBYPSIDEN());
                    }

                    buffer[start - 1] = Data.toUnsignedByte(length + 1)[0]; // include type
                    if (lastTriplet.equals(m)) {
                        buffer[start] = Data.toUnsignedByte(118 & 0xfe)[0]; // unchain it
                        nextCSisUnChained = true;
                    } else {
                        buffer[start] = Data.toUnsignedByte(118 | 0x01)[0]; // chain it
                    }
                }

                default -> throw new IllegalArgumentException("unknown triplet: " + m);
            }
            start += length;
        }

        return start - bstart;
    }

    public int binary(byte[] buffer, int start, SF sf) {
        int length = 9;
        if (sf instanceof UNKNSF) {
            System.arraycopy(sf.getRawData(), 0, buffer, start, sf.getRawData().length);
            length = sf.getRawData().length - 2;
            return length;
        }
        switch (sf) {
            case BAG obj -> {
                sf.setId(SFName.BAG.getValue());
                charsets.push(charset);
                charset = CodepageHelper.CHARSET_IBM500;
                if (obj.getAEGName() != null) {
                    length = 17;
                }

                if (obj.getTriplets() != null && !obj.getTriplets().isEmpty()) {
                    {
                        int size = binary_triplets(buffer, start + 17, obj.getTriplets());
                        length = Math.max(length, 17 + size);
                    }
                }

                if (obj.getAEGName() != null) {
                    Saver.save(
                            buffer,
                            start + 9,
                            start + 16,
                            obj.getAEGName(),
                            Charset.forName("IBM500"));


                }

                return length;
            }

            case BBC obj -> {
                sf.setId(SFName.BBC.getValue());
                charsets.push(charset);
                charset = CodepageHelper.CHARSET_IBM500;
                if (obj.getBCdoName() != null) {
                    length = 17;
                }

                if (obj.getTriplets() != null && !obj.getTriplets().isEmpty()) {
                    {
                        int size = binary_triplets(buffer, start + 17, obj.getTriplets());
                        length = Math.max(length, 17 + size);
                    }
                }

                if (obj.getBCdoName() != null) {
                    Saver.save(
                            buffer,
                            start + 9,
                            start + 16,
                            obj.getBCdoName(),
                            Charset.forName("IBM500"));


                }

                return length;
            }

            case BCA obj -> {
                sf.setId(SFName.BCA.getValue());
                charsets.push(charset);
                charset = CodepageHelper.CHARSET_IBM500;
                length = 17;
                if (obj.getTriplets() != null && !obj.getTriplets().isEmpty()) {
                    {
                        int size = binary_triplets(buffer, start + 17, obj.getTriplets());
                        length = Math.max(length, 17 + size);
                    }
                }

                if (obj.getCATName() != null) {
                    Saver.save(
                            buffer,
                            start + 9,
                            start + 16,
                            obj.getCATName(),
                            Charset.forName("IBM500"));
                }

                return length;
            }

            case BCF obj -> {
                sf.setId(SFName.BCF.getValue());
                charsets.push(charset);
                charset = CodepageHelper.CHARSET_IBM500;
                if (obj.getRSName() != null) {
                    length = 17;
                }

                if (obj.getRSName() != null) {
                    Saver.save(
                            buffer,
                            start + 9,
                            start + 16,
                            obj.getRSName(),
                            Charset.forName("IBM500"));
                }

                return length;
            }

            case BCP obj -> {
                sf.setId(SFName.BCP.getValue());
                cpiFormat = CPCCPIRGLen.CONST_SINGLE_BYTE_VALUE;
                charsets.push(charset);
                charset = CodepageHelper.CHARSET_IBM500;
                if (obj.getRSName() != null) {
                    length = 17;
                }

                if (obj.getTriplets() != null && !obj.getTriplets().isEmpty()) {
                    {
                        int size = binary_triplets(buffer, start + 17, obj.getTriplets());
                        length = Math.max(length, 17 + size);
                    }
                }

                if (obj.getRSName() != null) {
                    Saver.save(
                            buffer,
                            start + 9,
                            start + 16,
                            obj.getRSName(),
                            Charset.forName("IBM500"));


                }

                return length;
            }

            case BDA obj -> {
                sf.setId(SFName.BDA.getValue());
                length = 14;
                if (obj.getFlags() != null) {
                    Saver.saveUnsigned(buffer, start + 9, start + 9, obj.getFlags());
                }

                if (obj.getXoffset() != null) {
                    Saver.saveUnsigned(buffer, start + 10, start + 11, obj.getXoffset());
                }

                if (obj.getYoffset() != null) {
                    Saver.saveUnsigned(buffer, start + 12, start + 13, obj.getYoffset());
                }

                if (obj.getData() != null) {
                    {
                        int size = Saver.save(buffer, start + 14, obj.getData());
                        length = Math.max(length, 14 + size);
                    }
                }

                return length;
            }

            case BDD obj -> {
                sf.setId(SFName.BDD.getValue());
                length = 32;
                if (obj.getTriplets() != null && !obj.getTriplets().isEmpty()) {
                    {
                        int size = binary_triplets(buffer, start + 32, obj.getTriplets());
                        length = Math.max(length, 32 + size);
                    }
                }

                if (obj.getUBASE() != null) {
                    Saver.saveUnsigned(buffer, start + 9, start + 9, obj.getUBASE());
                }

                if (obj.getReserved() != null) {
                    Saver.saveUnsigned(buffer, start + 10, start + 10, obj.getReserved());
                }

                if (obj.getXUPUB() != null) {
                    Saver.saveUnsigned(buffer, start + 11, start + 12, obj.getXUPUB());
                }

                if (obj.getYUPUB() != null) {
                    Saver.saveUnsigned(buffer, start + 13, start + 14, obj.getYUPUB());
                }

                if (obj.getXEXTENT() != null) {
                    Saver.saveUnsigned(buffer, start + 15, start + 16, obj.getXEXTENT());
                }

                if (obj.getYEXTENT() != null) {
                    Saver.saveUnsigned(buffer, start + 17, start + 18, obj.getYEXTENT());
                }

                if (obj.getReserved2() != null) {
                    Saver.saveUnsigned(buffer, start + 19, start + 20, obj.getReserved2());
                }

                if (obj.getTYPE() != null) {
                    Saver.saveUnsigned(buffer, start + 21, start + 21, obj.getTYPE());
                }

                if (obj.getMOD() != null) {
                    Saver.saveUnsigned(buffer, start + 22, start + 22, obj.getMOD());
                }

                if (obj.getLID() != null) {
                    Saver.saveUnsigned(buffer, start + 23, start + 23, obj.getLID());
                }

                if (obj.getCOLOR() != null) {
                    Saver.saveUnsigned(buffer, start + 24, start + 25, obj.getCOLOR());
                }

                if (obj.getMODULEWIDTH() != null) {
                    Saver.saveUnsigned(buffer, start + 26, start + 26, obj.getMODULEWIDTH());
                }

                if (obj.getELEMENTHEIGHT() != null) {
                    Saver.saveUnsigned(buffer, start + 27, start + 28, obj.getELEMENTHEIGHT());
                }

                if (obj.getMULT() != null) {
                    Saver.saveUnsigned(buffer, start + 29, start + 29, obj.getMULT());
                }

                if (obj.getWENE() != null) {
                    Saver.saveUnsigned(buffer, start + 30, start + 31, obj.getWENE());
                }

                return length;
            }

            case BDG obj -> {
                sf.setId(SFName.BDG.getValue());
                charsets.push(charset);
                charset = CodepageHelper.CHARSET_IBM500;
                if (obj.getDEGName() != null) {
                    length = 17;
                }

                if (obj.getTriplets() != null && !obj.getTriplets().isEmpty()) {
                    {
                        int size = binary_triplets(buffer, start + 17, obj.getTriplets());
                        length = Math.max(length, 17 + size);
                    }
                }

                if (obj.getDEGName() != null) {
                    Saver.save(
                            buffer,
                            start + 9,
                            start + 16,
                            obj.getDEGName(),
                            Charset.forName("IBM500"));


                }

                return length;
            }

            case BDI obj -> {
                sf.setId(SFName.BDI.getValue());
                charsets.push(charset);
                charset = CodepageHelper.CHARSET_IBM500;
                if (obj.getIndxName() != null) {
                    length = 17;
                }

                if (obj.getTriplets() != null && !obj.getTriplets().isEmpty()) {
                    {
                        int size = binary_triplets(buffer, start + 17, obj.getTriplets());
                        length = Math.max(length, 17 + size);
                    }
                }

                if (obj.getIndxName() != null) {
                    Saver.save(
                            buffer,
                            start + 9,
                            start + 16,
                            obj.getIndxName(),
                            Charset.forName("IBM500"));


                }

                return length;
            }

            case BDM obj -> {
                sf.setId(SFName.BDM.getValue());
                charsets.push(charset);
                charset = CodepageHelper.CHARSET_IBM500;
                length = 18;
                if (obj.getTriplets() != null && !obj.getTriplets().isEmpty()) {
                    {
                        int size = binary_triplets(buffer, start + 18, obj.getTriplets());
                        length = Math.max(length, 18 + size);
                    }
                }

                if (obj.getDMName() != null) {
                    Saver.save(
                            buffer,
                            start + 9,
                            start + 16,
                            obj.getDMName(),
                            Charset.forName("IBM500"));
                }

                if (obj.getDatFmt() != null) {
                    Saver.saveUnsigned(buffer, start + 17, start + 17, obj.getDatFmt());
                }

                return length;
            }

            case BDT obj -> {
                sf.setId(SFName.BDT.getValue());
                charsets.push(charset);
                charset = CodepageHelper.CHARSET_IBM500;
                length = 19;
                if (obj.getTriplets() != null && !obj.getTriplets().isEmpty()) {
                    {
                        int size = binary_triplets(buffer, start + 19, obj.getTriplets());
                        length = Math.max(length, 19 + size);
                    }
                }

                if (obj.getDocName() != null) {
                    Saver.save(
                            buffer,
                            start + 9,
                            start + 16,
                            obj.getDocName(),
                            Charset.forName("IBM500"));
                }

                if (obj.getReserved() != null) {
                    Saver.saveUnsigned(buffer, start + 17, start + 18, obj.getReserved());
                }

                return length;
            }

            case BDX obj -> {
                sf.setId(SFName.BDX.getValue());
                charsets.push(charset);
                charset = CodepageHelper.CHARSET_IBM500;
                length = 17;
                if (obj.getDMXName() != null) {
                    Saver.save(
                            buffer,
                            start + 9,
                            start + 16,
                            obj.getDMXName(),
                            Charset.forName("IBM500"));
                }

                return length;
            }

            case BFG obj -> {
                sf.setId(SFName.BFG.getValue());
                charsets.push(charset);
                charset = CodepageHelper.CHARSET_IBM500;
                if (obj.getFEGName() != null) {
                    length = 17;
                }

                if (obj.getFEGName() != null) {
                    Saver.save(
                            buffer,
                            start + 9,
                            start + 16,
                            obj.getFEGName(),
                            Charset.forName("IBM500"));
                }

                return length;
            }

            case BFM obj -> {
                sf.setId(SFName.BFM.getValue());
                charsets.push(charset);
                charset = CodepageHelper.CHARSET_IBM500;
                if (obj.getFMName() != null) {
                    length = 17;
                }

                if (obj.getTriplets() != null && !obj.getTriplets().isEmpty()) {
                    {
                        int size = binary_triplets(buffer, start + 17, obj.getTriplets());
                        length = Math.max(length, 17 + size);
                    }
                }

                if (obj.getFMName() != null) {
                    Saver.save(
                            buffer,
                            start + 9,
                            start + 16,
                            obj.getFMName(),
                            Charset.forName("IBM500"));


                }

                return length;
            }

            case BFN obj -> {
                sf.setId(SFName.BFN.getValue());
                fniGroupLength = FNI_LONG_GROUP_LENGTH;
                charsets.push(charset);
                charset = CodepageHelper.CHARSET_IBM500;
                if (obj.getRSName() != null) {
                    length = 17;
                }

                if (obj.getTriplets() != null && !obj.getTriplets().isEmpty()) {
                    {
                        int size = binary_triplets(buffer, start + 17, obj.getTriplets());
                        length = Math.max(length, 17 + size);
                    }
                }

                if (obj.getRSName() != null) {
                    Saver.save(
                            buffer,
                            start + 9,
                            start + 16,
                            obj.getRSName(),
                            Charset.forName("IBM500"));


                }

                return length;
            }

            case BGR obj -> {
                sf.setId(SFName.BGR.getValue());
                charsets.push(charset);
                charset = CodepageHelper.CHARSET_IBM500;
                if (obj.getGdoName() != null) {
                    length = 17;
                }

                if (obj.getTriplets() != null && !obj.getTriplets().isEmpty()) {
                    {
                        int size = binary_triplets(buffer, start + 17, obj.getTriplets());
                        length = Math.max(length, 17 + size);
                    }
                }

                if (obj.getGdoName() != null) {
                    Saver.save(
                            buffer,
                            start + 9,
                            start + 16,
                            obj.getGdoName(),
                            Charset.forName("IBM500"));


                }

                return length;
            }

            case BII obj -> {
                sf.setId(SFName.BII.getValue());
                charsets.push(charset);
                charset = CodepageHelper.CHARSET_IBM500;
                if (obj.getImoName() != null) {
                    length = 17;
                }

                if (obj.getImoName() != null) {
                    Saver.save(
                            buffer,
                            start + 9,
                            start + 16,
                            obj.getImoName(),
                            Charset.forName("IBM500"));
                }

                return length;
            }

            case BIM obj -> {
                sf.setId(SFName.BIM.getValue());
                charsets.push(charset);
                charset = CodepageHelper.CHARSET_IBM500;
                if (obj.getIdoName() != null) {
                    length = 17;
                }

                if (obj.getTriplets() != null && !obj.getTriplets().isEmpty()) {
                    {
                        int size = binary_triplets(buffer, start + 17, obj.getTriplets());
                        length = Math.max(length, 17 + size);
                    }
                }

                if (obj.getIdoName() != null) {
                    Saver.save(
                            buffer,
                            start + 9,
                            start + 16,
                            obj.getIdoName(),
                            Charset.forName("IBM500"));


                }

                return length;
            }

            case BMM obj -> {
                sf.setId(SFName.BMM.getValue());
                charsets.push(charset);
                charset = CodepageHelper.CHARSET_IBM500;
                length = 17;
                if (obj.getTriplets() != null && !obj.getTriplets().isEmpty()) {
                    {
                        int size = binary_triplets(buffer, start + 17, obj.getTriplets());
                        length = Math.max(length, 17 + size);
                    }
                }

                if (obj.getMMName() != null) {
                    Saver.save(
                            buffer,
                            start + 9,
                            start + 16,
                            obj.getMMName(),
                            Charset.forName("IBM500"));
                }

                return length;
            }

            case BMO obj -> {
                sf.setId(SFName.BMO.getValue());
                charsets.push(charset);
                charset = CodepageHelper.CHARSET_IBM500;
                length = 17;
                if (obj.getTriplets() != null && !obj.getTriplets().isEmpty()) {
                    {
                        int size = binary_triplets(buffer, start + 17, obj.getTriplets());
                        length = Math.max(length, 17 + size);
                    }
                }

                if (obj.getOvlyName() != null) {
                    Saver.save(
                            buffer,
                            start + 9,
                            start + 16,
                            obj.getOvlyName(),
                            Charset.forName("IBM500"));
                }

                return length;
            }

            case BNG obj -> {
                sf.setId(SFName.BNG.getValue());
                charsets.push(charset);
                charset = CodepageHelper.CHARSET_IBM500;
                length = 17;
                if (obj.getTriplets() != null && !obj.getTriplets().isEmpty()) {
                    {
                        int size = binary_triplets(buffer, start + 17, obj.getTriplets());
                        length = Math.max(length, 17 + size);
                    }
                }

                if (obj.getPGrpName() != null) {
                    Saver.save(
                            buffer,
                            start + 9,
                            start + 16,
                            obj.getPGrpName(),
                            Charset.forName("IBM500"));
                }

                return length;
            }

            case BOC obj -> {
                sf.setId(SFName.BOC.getValue());
                charsets.push(charset);
                charset = CodepageHelper.CHARSET_IBM500;
                length = 17;
                {
                    int size = binary_triplets(buffer, start + 17, obj.getTriplets());
                    length = Math.max(length, 17 + size);
                }

                if (obj.getObjCName() != null) {
                    Saver.save(
                            buffer,
                            start + 9,
                            start + 16,
                            obj.getObjCName(),
                            Charset.forName("IBM500"));
                }

                return length;
            }

            case BOG obj -> {
                sf.setId(SFName.BOG.getValue());
                charsets.push(charset);
                charset = CodepageHelper.CHARSET_IBM500;
                if (obj.getOEGName() != null) {
                    length = 17;
                }

                if (obj.getTriplets() != null && !obj.getTriplets().isEmpty()) {
                    {
                        int size = binary_triplets(buffer, start + 17, obj.getTriplets());
                        length = Math.max(length, 17 + size);
                    }
                }

                if (obj.getOEGName() != null) {
                    Saver.save(
                            buffer,
                            start + 9,
                            start + 16,
                            obj.getOEGName(),
                            Charset.forName("IBM500"));


                }

                return length;
            }

            case BPF obj -> {
                sf.setId(SFName.BPF.getValue());
                charsets.push(charset);
                charset = CodepageHelper.CHARSET_IBM500;
                if (obj.getPFName() != null) {
                    length = 17;
                }

                if (obj.getTriplets() != null && !obj.getTriplets().isEmpty()) {
                    {
                        int size = binary_triplets(buffer, start + 17, obj.getTriplets());
                        length = Math.max(length, 17 + size);
                    }
                }

                if (obj.getPFName() != null) {
                    Saver.save(
                            buffer,
                            start + 9,
                            start + 16,
                            obj.getPFName(),
                            Charset.forName("IBM500"));


                }

                return length;
            }

            case BPG obj -> {
                sf.setId(SFName.BPG.getValue());
                charsets.push(charset);
                charset = CodepageHelper.CHARSET_IBM500;
                if (obj.getPageName() != null) {
                    length = 17;
                }

                if (obj.getTriplets() != null && !obj.getTriplets().isEmpty()) {
                    {
                        int size = binary_triplets(buffer, start + 17, obj.getTriplets());
                        length = Math.max(length, 17 + size);
                    }
                }

                if (obj.getPageName() != null) {
                    Saver.save(
                            buffer,
                            start + 9,
                            start + 16,
                            obj.getPageName(),
                            Charset.forName("IBM500"));


                }

                return length;
            }

            case BPM obj -> {
                sf.setId(SFName.BPM.getValue());
                charsets.push(charset);
                charset = CodepageHelper.CHARSET_IBM500;
                length = 17;
                if (obj.getPMName() != null) {
                    Saver.save(
                            buffer,
                            start + 9,
                            start + 16,
                            obj.getPMName(),
                            Charset.forName("IBM500"));
                }

                return length;
            }

            case BPS obj -> {
                sf.setId(SFName.BPS.getValue());
                charsets.push(charset);
                charset = CodepageHelper.CHARSET_IBM500;
                length = 17;
                if (obj.getTriplets() != null && !obj.getTriplets().isEmpty()) {
                    {
                        int size = binary_triplets(buffer, start + 17, obj.getTriplets());
                        length = Math.max(length, 17 + size);
                    }
                }

                if (obj.getPsegName() != null) {
                    Saver.save(
                            buffer,
                            start + 9,
                            start + 16,
                            obj.getPsegName(),
                            Charset.forName("IBM500"));
                }

                return length;
            }

            case BPT obj -> {
                sf.setId(SFName.BPT.getValue());
                charsets.push(charset);
                charset = CodepageHelper.CHARSET_IBM500;
                if (obj.getPTdoName() != null) {
                    length = 17;
                }

                if (obj.getTriplets() != null && !obj.getTriplets().isEmpty()) {
                    {
                        int size = binary_triplets(buffer, start + 17, obj.getTriplets());
                        length = Math.max(length, 17 + size);
                    }
                }

                if (obj.getPTdoName() != null) {
                    Saver.save(
                            buffer,
                            start + 9,
                            start + 16,
                            obj.getPTdoName(),
                            Charset.forName("IBM500"));


                }

                return length;
            }

            case BRG obj -> {
                sf.setId(SFName.BRG.getValue());
                charsets.push(charset);
                charset = CodepageHelper.CHARSET_IBM500;
                if (obj.getRGrpName() != null) {
                    length = 17;
                }

                if (obj.getTriplets() != null && !obj.getTriplets().isEmpty()) {
                    int size = binary_triplets(buffer, start + 17, obj.getTriplets());
                    length = Math.max(length, 17 + size);
                }

                if (obj.getRGrpName() != null) {
                    Saver.save(
                            buffer,
                            start + 9,
                            start + 16,
                            obj.getRGrpName(),
                            Charset.forName("IBM500"));


                }

                return length;
            }

            case BRS obj -> {
                sf.setId(SFName.BRS.getValue());
                charsets.push(charset);
                charset = CodepageHelper.CHARSET_IBM500;
                length = 17;
                {
                    int size = binary_triplets(buffer, start + 19, obj.getTriplets());
                    length = Math.max(length, 19 + size);
                }

                if (obj.getRSName() != null) {
                    Saver.save(
                            buffer,
                            start + 9,
                            start + 16,
                            obj.getRSName(),
                            Charset.forName("IBM500"));
                }

                return length;
            }

            case BSG obj -> {
                sf.setId(SFName.BSG.getValue());
                charsets.push(charset);
                charset = CodepageHelper.CHARSET_IBM500;
                if (obj.getREGName() != null) {
                    length = 17;
                }

                if (obj.getTriplets() != null && !obj.getTriplets().isEmpty()) {
                    {
                        int size = binary_triplets(buffer, start + 17, obj.getTriplets());
                        length = Math.max(length, 17 + size);
                    }
                }

                if (obj.getREGName() != null) {
                    Saver.save(
                            buffer,
                            start + 9,
                            start + 16,
                            obj.getREGName(),
                            Charset.forName("IBM500"));


                }

                return length;
            }

            case CAT obj -> {
                sf.setId(SFName.CAT.getValue());

                if (obj.getCATData() != null) {
                    {
                        int size = Saver.save(buffer, start + 9, obj.getCATData());
                        length = Math.max(length, 9 + size);
                    }
                }

                return length;
            }

            case CDD obj -> {
                sf.setId(SFName.CDD.getValue());
                length = 21;
                if (obj.getTriplets() != null && !obj.getTriplets().isEmpty()) {
                    {
                        int size = binary_triplets(buffer, start + 21, obj.getTriplets());
                        length = Math.max(length, 21 + size);
                    }
                }

                if (obj.getXocBase() != null) {
                    Saver.saveUnsigned(buffer, start + 9, start + 9, obj.getXocBase());
                }

                if (obj.getYocBase() != null) {
                    Saver.saveUnsigned(buffer, start + 10, start + 10, obj.getYocBase());
                }

                if (obj.getXocUnits() != null) {
                    Saver.saveUnsigned(buffer, start + 11, start + 12, obj.getXocUnits());
                }

                if (obj.getYocUnits() != null) {
                    Saver.saveUnsigned(buffer, start + 13, start + 14, obj.getYocUnits());
                }

                if (obj.getXocSize() != null) {
                    Saver.saveUnsigned(buffer, start + 15, start + 17, obj.getXocSize());
                }

                if (obj.getYocSize() != null) {
                    Saver.saveUnsigned(buffer, start + 18, start + 20, obj.getYocSize());
                }

                return length;
            }

            case CFC obj -> {
                sf.setId(SFName.CFC.getValue());
                length = 11;
                if (obj.getTriplets() != null && !obj.getTriplets().isEmpty()) {
                    {
                        int size = binary_triplets(buffer, start + 11, obj.getTriplets());
                        length = Math.max(length, 11 + size);
                    }
                }

                buffer[start + 9] = CFI_GROUP_LENGTH;
                buffer[start + 10] = 1;

                return length;
            }

            case CFI obj -> {
                sf.setId(SFName.CFI.getValue());
                {
                    int size = binary_CFIRG(buffer, start + 9, obj.getFixedLengthRG());
                    length = Math.max(length, 9 + size);
                }

                return length;
            }

            case CPC obj -> {
                sf.setId(SFName.CPC.getValue());
                cpiFormat = supportedCpiFormat(obj.getCPIRGLen());
                length = 22;
                if (obj.getDefCharID() != null) {
                    Saver.save(
                            buffer,
                            start + 9,
                            start + 16,
                            obj.getDefCharID(),
                            Charset.forName("IBM500"));
                }

                if (obj.getPrtFlags() != null) {
                    Saver.saveUnsigned(buffer, start + 17, start + 17, obj.getPrtFlags());
                }

                buffer[start + 18] = (byte) cpiFormat;

                if (obj.getVSCharSN() != null) {
                    Saver.saveUnsigned(buffer, start + 19, start + 19, obj.getVSCharSN());
                }

                if (obj.getVSChar() != null) {
                    Saver.saveUnsigned(buffer, start + 20, start + 20, obj.getVSChar());
                }

                if (obj.getVSFlags() != null) {
                    Saver.saveUnsigned(buffer, start + 21, start + 21, obj.getVSFlags());
                }

                if (cpiHasUnicodeMapping() && obj.getDefaultUnicodeScalar() != null) {
                    Saver.saveUnsigned(buffer, start + 22, start + 25, obj.getDefaultUnicodeScalar());
                    length = 26;
                }

                return length;
            }

            case CPD obj -> {
                sf.setId(SFName.CPD.getValue());
                length = 51;
                if (obj.getEncScheme() != null) {
                    length = 53;
                }

                if (obj.getCPDesc() != null) {
                    Saver.save(
                            buffer,
                            start + 9,
                            start + 40,
                            obj.getCPDesc(),
                            Charset.forName("IBM500"));
                }

                if (obj.getGCGIDLen() != null) {
                    Saver.saveUnsigned(buffer, start + 41, start + 42, obj.getGCGIDLen());
                }

                if (obj.getNumCdPts() != null) {
                    Saver.saveUnsigned(buffer, start + 43, start + 46, obj.getNumCdPts());
                }

                if (obj.getGCSGID() != null) {
                    Saver.saveUnsigned(buffer, start + 47, start + 48, obj.getGCSGID());
                }

                if (obj.getCPGID() != null) {
                    Saver.saveUnsigned(buffer, start + 49, start + 50, obj.getCPGID());
                }

                if (obj.getEncScheme() != null) {
                    Saver.saveUnsigned(buffer, start + 51, start + 52, obj.getEncScheme());
                }

                return length;
            }

            case CPI obj -> {
                sf.setId(SFName.CPI.getValue());
                {
                    int size = binary_CPIRG(buffer, start + 9, obj.getRg());
                    length = Math.max(length, 9 + size);
                }

                return length;
            }

            case CTC obj -> {
                sf.setId(SFName.CTC.getValue());
                length = 19;
                if (obj.getConData() != null) {
                    Saver.save(buffer, start + 9, start + 18, obj.getConData());
                }

                return length;
            }

            case DXD obj -> {
                sf.setId(SFName.DXD.getValue());
                return length;
            }

            case EAG obj -> {
                sf.setId(SFName.EAG.getValue());
                if (!charsets.isEmpty()) charset = charsets.pop();
                else charset = CodepageHelper.CHARSET_IBM500;
                if (obj.getAEGName() != null) {
                    length = 17;
                }

                if (obj.getAEGName() != null) {
                    Saver.save(
                            buffer,
                            start + 9,
                            start + 16,
                            obj.getAEGName(),
                            Charset.forName("IBM500"));
                }

                return length;
            }

            case EBC obj -> {
                sf.setId(SFName.EBC.getValue());
                if (!charsets.isEmpty()) charset = charsets.pop();
                else charset = CodepageHelper.CHARSET_IBM500;
                if (obj.getBCdoName() != null) {
                    length = 17;
                }

                if (obj.getTriplets() != null && !obj.getTriplets().isEmpty()) {
                    {
                        int size = binary_triplets(buffer, start + 17, obj.getTriplets());
                        length = Math.max(length, 17 + size);
                    }
                }

                if (obj.getBCdoName() != null) {
                    Saver.save(
                            buffer,
                            start + 9,
                            start + 16,
                            obj.getBCdoName(),
                            Charset.forName("IBM500"));


                }

                return length;
            }

            case ECA obj -> {
                sf.setId(SFName.ECA.getValue());
                if (!charsets.isEmpty()) charset = charsets.pop();
                else charset = CodepageHelper.CHARSET_IBM500;
                if (obj.getCATName() != null) {
                    length = 17;
                }

                if (obj.getTriplets() != null && !obj.getTriplets().isEmpty()) {
                    {
                        int size = binary_triplets(buffer, start + 17, obj.getTriplets());
                        length = Math.max(length, 17 + size);
                    }
                }

                if (obj.getCATName() != null) {
                    Saver.save(
                            buffer,
                            start + 9,
                            start + 16,
                            obj.getCATName(),
                            Charset.forName("IBM500"));


                }

                return length;
            }

            case ECF obj -> {
                sf.setId(SFName.ECF.getValue());
                if (!charsets.isEmpty()) charset = charsets.pop();
                else charset = CodepageHelper.CHARSET_IBM500;
                if (obj.getRSName() != null) {
                    length = 17;
                }

                if (obj.getRSName() != null) {
                    Saver.save(
                            buffer,
                            start + 9,
                            start + 16,
                            obj.getRSName(),
                            Charset.forName("IBM500"));
                }

                return length;
            }

            case ECP obj -> {
                sf.setId(SFName.ECP.getValue());
                if (!charsets.isEmpty()) charset = charsets.pop();
                else charset = CodepageHelper.CHARSET_IBM500;
                if (obj.getRSName() != null) {
                    length = 17;
                }

                if (obj.getRSName() != null) {
                    Saver.save(
                            buffer,
                            start + 9,
                            start + 16,
                            obj.getRSName(),
                            Charset.forName("IBM500"));
                }

                return length;
            }

            case EDG obj -> {
                sf.setId(SFName.EDG.getValue());
                if (!charsets.isEmpty()) charset = charsets.pop();
                else charset = CodepageHelper.CHARSET_IBM500;
                if (obj.getDEGName() != null) {
                    length = 17;
                }

                if (obj.getDEGName() != null) {
                    Saver.save(
                            buffer,
                            start + 9,
                            start + 16,
                            obj.getDEGName(),
                            Charset.forName("IBM500"));
                }

                return length;
            }

            case EDI obj -> {
                sf.setId(SFName.EDI.getValue());
                if (!charsets.isEmpty()) charset = charsets.pop();
                else charset = CodepageHelper.CHARSET_IBM500;
                if (obj.getIndxName() != null) {
                    length = 17;
                }

                if (obj.getTriplets() != null && !obj.getTriplets().isEmpty()) {
                    {
                        int size = binary_triplets(buffer, start + 17, obj.getTriplets());
                        length = Math.max(length, 17 + size);
                    }
                }

                if (obj.getIndxName() != null) {
                    Saver.save(
                            buffer,
                            start + 9,
                            start + 16,
                            obj.getIndxName(),
                            Charset.forName("IBM500"));


                }

                return length;
            }

            case EDM obj -> {
                sf.setId(SFName.EDM.getValue());
                if (!charsets.isEmpty()) charset = charsets.pop();
                else charset = CodepageHelper.CHARSET_IBM500;
                length = 17;
                if (obj.getDMName() != null) {
                    Saver.save(
                            buffer,
                            start + 9,
                            start + 16,
                            obj.getDMName(),
                            Charset.forName("IBM500"));
                }

                return length;
            }

            case EDT obj -> {
                sf.setId(SFName.EDT.getValue());
                if (!charsets.isEmpty()) charset = charsets.pop();
                else charset = CodepageHelper.CHARSET_IBM500;
                if (obj.getDocName() != null) {
                    length = 17;
                }

                if (obj.getTriplets() != null && !obj.getTriplets().isEmpty()) {
                    {
                        int size = binary_triplets(buffer, start + 17, obj.getTriplets());
                        length = Math.max(length, 17 + size);
                    }
                }

                if (obj.getDocName() != null) {
                    Saver.save(
                            buffer,
                            start + 9,
                            start + 16,
                            obj.getDocName(),
                            Charset.forName("IBM500"));


                }

                return length;
            }

            case EDX obj -> {
                sf.setId(SFName.EDX.getValue());
                if (!charsets.isEmpty()) charset = charsets.pop();
                else charset = CodepageHelper.CHARSET_IBM500;
                length = 17;
                if (obj.getDMXName() != null) {
                    Saver.save(
                            buffer,
                            start + 9,
                            start + 16,
                            obj.getDMXName(),
                            Charset.forName("IBM500"));
                }

                return length;
            }

            case EFG obj -> {
                sf.setId(SFName.EFG.getValue());
                if (!charsets.isEmpty()) charset = charsets.pop();
                else charset = CodepageHelper.CHARSET_IBM500;
                if (obj.getFEGName() != null) {
                    length = 17;
                }

                if (obj.getFEGName() != null) {
                    Saver.save(
                            buffer,
                            start + 9,
                            start + 16,
                            obj.getFEGName(),
                            Charset.forName("IBM500"));
                }

                return length;
            }

            case EFM obj -> {
                sf.setId(SFName.EFM.getValue());
                if (!charsets.isEmpty()) charset = charsets.pop();
                else charset = CodepageHelper.CHARSET_IBM500;
                if (obj.getFMName() != null) {
                    length = 17;
                }

                if (obj.getFMName() != null) {
                    Saver.save(
                            buffer,
                            start + 9,
                            start + 16,
                            obj.getFMName(),
                            Charset.forName("IBM500"));
                }

                return length;
            }

            case EFN obj -> {
                sf.setId(SFName.EFN.getValue());
                fniGroupLength = FNI_LONG_GROUP_LENGTH;
                if (!charsets.isEmpty()) charset = charsets.pop();
                else charset = CodepageHelper.CHARSET_IBM500;
                if (obj.getRSName() != null) {
                    length = 17;
                }

                if (obj.getRSName() != null) {
                    Saver.save(
                            buffer,
                            start + 9,
                            start + 16,
                            obj.getRSName(),
                            Charset.forName("IBM500"));
                }

                return length;
            }

            case EGR obj -> {
                sf.setId(SFName.EGR.getValue());
                if (!charsets.isEmpty()) charset = charsets.pop();
                else charset = CodepageHelper.CHARSET_IBM500;
                if (obj.getGdoName() != null) {
                    length = 17;
                }

                if (obj.getTriplets() != null && !obj.getTriplets().isEmpty()) {
                    {
                        int size = binary_triplets(buffer, start + 17, obj.getTriplets());
                        length = Math.max(length, 17 + size);
                    }
                }

                if (obj.getGdoName() != null) {
                    Saver.save(
                            buffer,
                            start + 9,
                            start + 16,
                            obj.getGdoName(),
                            Charset.forName("IBM500"));


                }

                return length;
            }

            case EII obj -> {
                sf.setId(SFName.EII.getValue());
                if (!charsets.isEmpty()) charset = charsets.pop();
                else charset = CodepageHelper.CHARSET_IBM500;
                if (obj.getImoName() != null) {
                    length = 17;
                }

                if (obj.getImoName() != null) {
                    Saver.save(
                            buffer,
                            start + 9,
                            start + 16,
                            obj.getImoName(),
                            Charset.forName("IBM500"));
                }

                return length;
            }

            case EIM obj -> {
                sf.setId(SFName.EIM.getValue());
                if (!charsets.isEmpty()) charset = charsets.pop();
                else charset = CodepageHelper.CHARSET_IBM500;
                if (obj.getIdoName() != null) {
                    length = 17;
                }

                if (obj.getTriplets() != null && !obj.getTriplets().isEmpty()) {
                    {
                        int size = binary_triplets(buffer, start + 17, obj.getTriplets());
                        length = Math.max(length, 17 + size);
                    }
                }

                if (obj.getIdoName() != null) {
                    Saver.save(
                            buffer,
                            start + 9,
                            start + 16,
                            obj.getIdoName(),
                            Charset.forName("IBM500"));


                }

                return length;
            }

            case EMM obj -> {
                sf.setId(SFName.EMM.getValue());
                if (!charsets.isEmpty()) charset = charsets.pop();
                else charset = CodepageHelper.CHARSET_IBM500;
                if (obj.getMMName() != null) {
                    length = 17;
                }

                if (obj.getMMName() != null) {
                    Saver.save(
                            buffer,
                            start + 9,
                            start + 16,
                            obj.getMMName(),
                            Charset.forName("IBM500"));
                }

                return length;
            }

            case EMO obj -> {
                sf.setId(SFName.EMO.getValue());
                if (!charsets.isEmpty()) charset = charsets.pop();
                else charset = CodepageHelper.CHARSET_IBM500;
                if (obj.getOvlyName() != null) {
                    length = 17;
                }

                if (obj.getTriplets() != null && !obj.getTriplets().isEmpty()) {
                    {
                        int size = binary_triplets(buffer, start + 17, obj.getTriplets());
                        length = Math.max(length, 17 + size);
                    }
                }

                if (obj.getOvlyName() != null) {
                    Saver.save(
                            buffer,
                            start + 9,
                            start + 16,
                            obj.getOvlyName(),
                            Charset.forName("IBM500"));


                }

                return length;
            }

            case ENG obj -> {
                sf.setId(SFName.ENG.getValue());
                if (!charsets.isEmpty()) charset = charsets.pop();
                else charset = CodepageHelper.CHARSET_IBM500;
                if (obj.getPGrpName() != null) {
                    length = 17;
                }

                if (obj.getTriplets() != null && !obj.getTriplets().isEmpty()) {
                    {
                        int size = binary_triplets(buffer, start + 17, obj.getTriplets());
                        length = Math.max(length, 17 + size);
                    }
                }

                if (obj.getPGrpName() != null) {
                    Saver.save(
                            buffer,
                            start + 9,
                            start + 16,
                            obj.getPGrpName(),
                            Charset.forName("IBM500"));


                }

                return length;
            }

            case EOC obj -> {
                sf.setId(SFName.EOC.getValue());
                if (!charsets.isEmpty()) charset = charsets.pop();
                else charset = CodepageHelper.CHARSET_IBM500;
                if (obj.getObjCName() != null) {
                    length = 17;
                }

                if (obj.getTriplets() != null && !obj.getTriplets().isEmpty()) {
                    {
                        int size = binary_triplets(buffer, start + 17, obj.getTriplets());
                        length = Math.max(length, 17 + size);
                    }
                }

                if (obj.getObjCName() != null) {
                    Saver.save(
                            buffer,
                            start + 9,
                            start + 16,
                            obj.getObjCName(),
                            Charset.forName("IBM500"));


                }

                return length;
            }

            case EOG obj -> {
                sf.setId(SFName.EOG.getValue());
                if (!charsets.isEmpty()) charset = charsets.pop();
                else charset = CodepageHelper.CHARSET_IBM500;
                if (obj.getOEGName() != null) {
                    length = 17;
                }

                if (obj.getOEGName() != null) {
                    Saver.save(
                            buffer,
                            start + 9,
                            start + 16,
                            obj.getOEGName(),
                            Charset.forName("IBM500"));
                }

                return length;
            }

            case EPF obj -> {
                sf.setId(SFName.EPF.getValue());
                if (!charsets.isEmpty()) charset = charsets.pop();
                else charset = CodepageHelper.CHARSET_IBM500;
                if (obj.getPFName() != null) {
                    length = 17;
                }

                if (obj.getTriplets() != null && !obj.getTriplets().isEmpty()) {
                    {
                        int size = binary_triplets(buffer, start + 17, obj.getTriplets());
                        length = Math.max(length, 17 + size);
                    }
                }

                if (obj.getPFName() != null) {
                    Saver.save(
                            buffer,
                            start + 9,
                            start + 16,
                            obj.getPFName(),
                            Charset.forName("IBM500"));


                }

                return length;
            }

            case EPG obj -> {
                sf.setId(SFName.EPG.getValue());
                if (!charsets.isEmpty()) charset = charsets.pop();
                else charset = CodepageHelper.CHARSET_IBM500;
                if (obj.getPageName() != null) {
                    length = 17;
                }

                if (obj.getTriplets() != null && !obj.getTriplets().isEmpty()) {
                    {
                        int size = binary_triplets(buffer, start + 17, obj.getTriplets());
                        length = Math.max(length, 17 + size);
                    }
                }

                if (obj.getPageName() != null) {
                    Saver.save(
                            buffer,
                            start + 9,
                            start + 16,
                            obj.getPageName(),
                            Charset.forName("IBM500"));


                }

                return length;
            }

            case EPM obj -> {
                sf.setId(SFName.EPM.getValue());
                if (!charsets.isEmpty()) charset = charsets.pop();
                else charset = CodepageHelper.CHARSET_IBM500;
                length = 17;
                if (obj.getPMName() != null) {
                    Saver.save(
                            buffer,
                            start + 9,
                            start + 16,
                            obj.getPMName(),
                            Charset.forName("IBM500"));
                }

                return length;
            }

            case EPS obj -> {
                sf.setId(SFName.EPS.getValue());
                if (!charsets.isEmpty()) charset = charsets.pop();
                else charset = CodepageHelper.CHARSET_IBM500;
                if (obj.getPsegName() != null) {
                    length = 17;
                }

                if (obj.getPsegName() != null) {
                    Saver.save(
                            buffer,
                            start + 9,
                            start + 16,
                            obj.getPsegName(),
                            Charset.forName("IBM500"));
                }

                return length;
            }

            case EPT obj -> {
                sf.setId(SFName.EPT.getValue());
                if (!charsets.isEmpty()) charset = charsets.pop();
                else charset = CodepageHelper.CHARSET_IBM500;
                if (obj.getPTdoName() != null) {
                    length = 17;
                }

                if (obj.getTriplets() != null && !obj.getTriplets().isEmpty()) {
                    {
                        int size = binary_triplets(buffer, start + 17, obj.getTriplets());
                        length = Math.max(length, 17 + size);
                    }
                }

                if (obj.getPTdoName() != null) {
                    Saver.save(
                            buffer,
                            start + 9,
                            start + 16,
                            obj.getPTdoName(),
                            Charset.forName("IBM500"));


                }

                return length;
            }

            case ERG obj -> {
                sf.setId(SFName.ERG.getValue());
                if (!charsets.isEmpty()) charset = charsets.pop();
                else charset = CodepageHelper.CHARSET_IBM500;
                if (obj.getRGrpName() != null) {
                    length = 17;
                }

                if (obj.getTriplets() != null && !obj.getTriplets().isEmpty()) {
                    {
                        int size = binary_triplets(buffer, start + 17, obj.getTriplets());
                        length = Math.max(length, 17 + size);
                    }
                }

                if (obj.getRGrpName() != null) {
                    Saver.save(
                            buffer,
                            start + 9,
                            start + 16,
                            obj.getRGrpName(),
                            Charset.forName("IBM500"));


                }

                return length;
            }

            case ERS obj -> {
                sf.setId(SFName.ERS.getValue());
                if (!charsets.isEmpty()) charset = charsets.pop();
                else charset = CodepageHelper.CHARSET_IBM500;
                if (obj.getRSName() != null) {
                    length = 17;
                }

                if (obj.getRSName() != null) {
                    Saver.save(
                            buffer,
                            start + 9,
                            start + 16,
                            obj.getRSName(),
                            Charset.forName("IBM500"));
                }

                return length;
            }

            case ESG obj -> {
                sf.setId(SFName.ESG.getValue());
                if (!charsets.isEmpty()) charset = charsets.pop();
                else charset = CodepageHelper.CHARSET_IBM500;
                if (obj.getREGName() != null) {
                    length = 17;
                }

                if (obj.getREGName() != null) {
                    Saver.save(
                            buffer,
                            start + 9,
                            start + 16,
                            obj.getREGName(),
                            Charset.forName("IBM500"));
                }

                return length;
            }

            case FNC obj -> {
                sf.setId(SFName.FNC.getValue());
                fniGroupLength = outputFniGroupLength(obj);
                length = 31;
                if (obj.getResXUBase() != null) {
                    length = 32;
                }

                if (obj.getResYUBase() != null) {
                    length = 33;
                }

                if (obj.getXfrUnits() != null) {
                    length = 35;
                }

                if (obj.getYfrUnits() != null) {
                    length = 37;
                }

                if (obj.getOPatDCnt() != null) {
                    length = 41;
                }

                if (obj.getReserved2() != null) {
                    length = 44;
                }

                if (obj.getFNNRGLen() != null) {
                    length = 45;
                }

                if (obj.getFNNDCnt() != null) {
                    length = 49;
                }

                if (obj.getFNNMapCnt() != null) {
                    length = 51;
                }

                if (obj.getTriplets() != null && !obj.getTriplets().isEmpty()) {
                    int size = binary_triplets(buffer, start + 51, obj.getTriplets());
                    length = Math.max(length, 51 + size);
                }

                buffer[start + 9] = FNCRetired.CONST_RETIRED_VALUE;

                if (obj.getPatTech() != null) {
                    Saver.saveUnsigned(buffer, start + 10, start + 10, obj.getPatTech());
                }

                if (obj.getReserved1() != null) {
                    Saver.save(buffer, start + 11, start + 11, obj.getReserved1());
                }

                if (obj.getFntFlags() != null) {
                    Saver.saveUnsigned(buffer, start + 12, start + 12, obj.getFntFlags());
                }

                if (obj.getXUnitBase() != null) {
                    Saver.saveUnsigned(buffer, start + 13, start + 13, obj.getXUnitBase());
                }

                if (obj.getYUnitBase() != null) {
                    Saver.saveUnsigned(buffer, start + 14, start + 14, obj.getYUnitBase());
                }

                if (obj.getXftUnits() != null) {
                    Saver.saveUnsigned(buffer, start + 15, start + 16, obj.getXftUnits());
                }

                if (obj.getYftUnits() != null) {
                    Saver.saveUnsigned(buffer, start + 17, start + 18, obj.getYftUnits());
                }

                if (obj.getMaxBoxWd() != null) {
                    Saver.saveUnsigned(buffer, start + 19, start + 20, obj.getMaxBoxWd());
                }

                if (obj.getMaxBoxHt() != null) {
                    Saver.saveUnsigned(buffer, start + 21, start + 22, obj.getMaxBoxHt());
                }

                buffer[start + 23] = FNO_GROUP_LENGTH;

                buffer[start + 24] = (byte) fniGroupLength;

                if (obj.getPatAlign() != null) {
                    Saver.saveUnsigned(buffer, start + 25, start + 25, obj.getPatAlign());
                }

                if (obj.getRPatDCnt() != null) {
                    Saver.saveUnsigned(buffer, start + 26, start + 28, obj.getRPatDCnt());
                }

                buffer[start + 29] = FNP_GROUP_LENGTH;

                if (obj.getFNMRGLen() != null) {
                    Saver.saveUnsigned(buffer, start + 30, start + 30, obj.getFNMRGLen());
                }

                if (obj.getResXUBase() != null) {
                    Saver.saveUnsigned(buffer, start + 31, start + 31, obj.getResXUBase());

                }

                if (obj.getResYUBase() != null) {
                    Saver.saveUnsigned(buffer, start + 32, start + 32, obj.getResYUBase());

                }

                if (obj.getXfrUnits() != null) {
                    Saver.saveUnsigned(buffer, start + 33, start + 34, obj.getXfrUnits());

                }

                if (obj.getYfrUnits() != null) {
                    Saver.saveUnsigned(buffer, start + 35, start + 36, obj.getYfrUnits());

                }

                if (obj.getOPatDCnt() != null) {
                    Saver.saveUnsigned(buffer, start + 37, start + 40, obj.getOPatDCnt());

                }

                if (obj.getReserved2() != null) {
                    Saver.save(buffer, start + 41, start + 43, obj.getReserved2());


                }

                if (obj.getFNNRGLen() != null) {
                    Saver.saveUnsigned(buffer, start + 44, start + 44, obj.getFNNRGLen());

                }

                if (obj.getFNNDCnt() != null) {
                    Saver.saveUnsigned(buffer, start + 45, start + 48, obj.getFNNDCnt());

                }

                if (obj.getFNNMapCnt() != null) {
                    Saver.saveUnsigned(buffer, start + 49, start + 50, obj.getFNNMapCnt());

                }

                return length;
            }

            case FND obj -> {
                sf.setId(SFName.FND.getValue());
                length = 89;
                if (obj.getTriplets() != null && !obj.getTriplets().isEmpty()) {
                    {
                        int size = binary_triplets(buffer, start + 89, obj.getTriplets());
                        length = Math.max(length, 89 + size);
                    }
                }

                if (obj.getTypeFcDesc() != null) {
                    Saver.save(
                            buffer,
                            start + 9,
                            start + 40,
                            obj.getTypeFcDesc(),
                            Charset.forName("IBM500"));
                }

                if (obj.getFtWtClass() != null) {
                    Saver.saveUnsigned(buffer, start + 41, start + 41, obj.getFtWtClass());
                }

                if (obj.getFtWdClass() != null) {
                    Saver.saveUnsigned(buffer, start + 42, start + 42, obj.getFtWdClass());
                }

                if (obj.getMaxPtSize() != null) {
                    Saver.saveUnsigned(buffer, start + 43, start + 44, obj.getMaxPtSize());
                }

                if (obj.getNomPtSize() != null) {
                    Saver.saveUnsigned(buffer, start + 45, start + 46, obj.getNomPtSize());
                }

                if (obj.getMinPtSize() != null) {
                    Saver.saveUnsigned(buffer, start + 47, start + 48, obj.getMinPtSize());
                }

                if (obj.getMaxHSize() != null) {
                    Saver.saveUnsigned(buffer, start + 49, start + 50, obj.getMaxHSize());
                }

                if (obj.getNomHSize() != null) {
                    Saver.saveUnsigned(buffer, start + 51, start + 52, obj.getNomHSize());
                }

                if (obj.getMinHSize() != null) {
                    Saver.saveUnsigned(buffer, start + 53, start + 54, obj.getMinHSize());
                }

                if (obj.getDsnGenCls() != null) {
                    Saver.saveUnsigned(buffer, start + 55, start + 55, obj.getDsnGenCls());
                }

                if (obj.getDsnSubCls() != null) {
                    Saver.saveUnsigned(buffer, start + 56, start + 56, obj.getDsnSubCls());
                }

                if (obj.getDsnSpcGrp() != null) {
                    Saver.saveUnsigned(buffer, start + 57, start + 57, obj.getDsnSpcGrp());
                }

                if (obj.getReserved1() != null) {
                    Saver.save(buffer, start + 58, start + 72, obj.getReserved1());
                }

                if (obj.getFtDsFlags() != null) {
                    Saver.saveUnsigned(buffer, start + 73, start + 74, obj.getFtDsFlags());
                }

                if (obj.getReserved2() != null) {
                    Saver.save(buffer, start + 75, start + 84, obj.getReserved2());
                }

                if (obj.getGCSID() != null) {
                    Saver.saveUnsigned(buffer, start + 85, start + 86, obj.getGCSID());
                }

                if (obj.getFGID() != null) {
                    Saver.saveUnsigned(buffer, start + 87, start + 88, obj.getFGID());
                }

                return length;
            }

            case FNG obj -> {
                sf.setId(SFName.FNG.getValue());

                if (obj.getPatData() != null) {
                    {
                        int size = Saver.save(buffer, start + 9, obj.getPatData());
                        length = Math.max(length, 9 + size);
                    }
                }

                return length;
            }

            case FNI obj -> {
                sf.setId(SFName.FNI.getValue());
                {
                    int size = binary_FNIRG(buffer, start + 9, obj.getRg());
                    length = Math.max(length, 9 + size);
                }

                return length;
            }

            case FNN obj -> {
                sf.setId(SFName.FNN.getValue());

                if (obj.getFNNData() != null) {
                    {
                        int size = Saver.save(buffer, start + 9, obj.getFNNData());
                        length = Math.max(length, 9 + size);
                    }
                }

                return length;
            }

            case FNM obj -> {
                sf.setId(SFName.FNM.getValue());
                {
                    int size = binary_FNMRG(buffer, start + 9, obj.getRg());
                    length = Math.max(length, 9 + size);
                }

                return length;
            }

            case FNO obj -> {
                sf.setId(SFName.FNO.getValue());
                {
                    int size = binary_FNORG(buffer, start + 9, obj.getRg());
                    length = Math.max(length, 9 + size);
                }

                return length;
            }

            case FNP obj -> {
                sf.setId(SFName.FNP.getValue());
                {
                    int size = binary_FNPRG(buffer, start + 9, obj.getRg());
                    length = Math.max(length, 9 + size);
                }

                return length;
            }

            case GAD obj -> {
                sf.setId(SFName.GAD.getValue());

                if (obj.getGOCAdat() != null) {
                    {
                        int size = Saver.save(buffer, start + 9, obj.getGOCAdat());
                        length = Math.max(length, 9 + size);
                    }
                }

                return length;
            }

            case GDD obj -> {
                sf.setId(SFName.GDD.getValue());

                if (obj.getGOCAdes() != null) {
                    int size = Saver.save(buffer, start + 9, obj.getGOCAdes());
                    length = Math.max(length, 9 + size);
                }

                return length;
            }

            case ICP obj -> {
                sf.setId(SFName.ICP.getValue());
                length = 21;
                if (obj.getXCOset() != null) {
                    Saver.saveUnsigned(buffer, start + 9, start + 10, obj.getXCOset());
                }

                if (obj.getYCOset() != null) {
                    Saver.saveUnsigned(buffer, start + 11, start + 12, obj.getYCOset());
                }

                if (obj.getXCSize() != null) {
                    Saver.saveUnsigned(buffer, start + 13, start + 14, obj.getXCSize());
                }

                if (obj.getYCSize() != null) {
                    Saver.saveUnsigned(buffer, start + 15, start + 16, obj.getYCSize());
                }

                if (obj.getXFilSize() != null) {
                    Saver.saveUnsigned(buffer, start + 17, start + 18, obj.getXFilSize());
                }

                if (obj.getYFilSize() != null) {
                    Saver.saveUnsigned(buffer, start + 19, start + 20, obj.getYFilSize());
                }

                return length;
            }

            case IDD obj -> {
                sf.setId(SFName.IDD.getValue());
                length = 18;
                if (obj.getSDFS() != null && !obj.getSDFS().isEmpty()) {
                    {
                        int size = binary_sdf(buffer, start + 18, obj.getSDFS());
                        length = Math.max(length, 18 + size);
                    }
                }

                if (obj.getUNITBASE() != null) {
                    Saver.saveUnsigned(buffer, start + 9, start + 9, obj.getUNITBASE());
                }

                if (obj.getXRESOL() != null) {
                    Saver.saveUnsigned(buffer, start + 10, start + 11, obj.getXRESOL());
                }

                if (obj.getYRESOL() != null) {
                    Saver.saveUnsigned(buffer, start + 12, start + 13, obj.getYRESOL());
                }

                if (obj.getXSIZE() != null) {
                    Saver.saveUnsigned(buffer, start + 14, start + 15, obj.getXSIZE());
                }

                if (obj.getYSIZE() != null) {
                    Saver.saveUnsigned(buffer, start + 16, start + 17, obj.getYSIZE());
                }

                return length;
            }

            case IEL obj -> {
                sf.setId(SFName.IEL.getValue());
                int size = binary_triplets(buffer, start + 9, obj.getTriplets());
                length = Math.max(length, 9 + size);

                return length;
            }

            case IID obj -> {
                sf.setId(SFName.IID.getValue());
                length = 45;
                if (obj.getConData1() != null) {
                    Saver.save(buffer, start + 9, start + 20, obj.getConData1());
                }

                if (obj.getXBase() != null) {
                    Saver.saveUnsigned(buffer, start + 21, start + 21, obj.getXBase());
                }

                if (obj.getYBase() != null) {
                    Saver.saveUnsigned(buffer, start + 22, start + 22, obj.getYBase());
                }

                if (obj.getXUnits() != null) {
                    Saver.saveUnsigned(buffer, start + 23, start + 24, obj.getXUnits());
                }

                if (obj.getYUnits() != null) {
                    Saver.saveUnsigned(buffer, start + 25, start + 26, obj.getYUnits());
                }

                if (obj.getXSize() != null) {
                    Saver.saveUnsigned(buffer, start + 27, start + 28, obj.getXSize());
                }

                if (obj.getYSize() != null) {
                    Saver.saveUnsigned(buffer, start + 29, start + 30, obj.getYSize());
                }

                if (obj.getConData2() != null) {
                    Saver.save(buffer, start + 31, start + 36, obj.getConData2());
                }

                if (obj.getXCSizeD() != null) {
                    Saver.saveUnsigned(buffer, start + 37, start + 38, obj.getXCSizeD());
                }

                if (obj.getYCSizeD() != null) {
                    Saver.saveUnsigned(buffer, start + 39, start + 40, obj.getYCSizeD());
                }

                if (obj.getConData3() != null) {
                    Saver.save(buffer, start + 41, start + 42, obj.getConData3());
                }

                if (obj.getColor() != null) {
                    Saver.saveUnsigned(buffer, start + 43, start + 44, obj.getColor());
                }

                return length;
            }

            case IMM obj -> {
                sf.setId(SFName.IMM.getValue());
                length = 17;
                if (obj.getTriplets() != null && !obj.getTriplets().isEmpty()) {
                    int size = binary_triplets(buffer, start + 17, obj.getTriplets());
                    length = Math.max(length, 17 + size);
                }

                if (obj.getMMPName() != null) {
                    Saver.save(
                            buffer,
                            start + 9,
                            start + 16,
                            obj.getMMPName(),
                            Charset.forName("IBM500"));
                }

                return length;
            }

            case IOB obj -> {
                sf.setId(SFName.IOB.getValue());
                length = 36;
                {
                    int size = binary_triplets(buffer, start + 36, obj.getTriplets());
                    length = Math.max(length, 36 + size);
                }

                if (obj.getObjName() != null) {
                    Saver.save(
                            buffer,
                            start + 9,
                            start + 16,
                            obj.getObjName(),
                            Charset.forName("IBM500"));
                }

                if (obj.getObjType() != null) {
                    Saver.saveUnsigned(buffer, start + 18, start + 18, obj.getObjType());
                }

                if (obj.getXoaOset() != null) {
                    Saver.saveSigned(buffer, start + 19, start + 21, obj.getXoaOset());
                }

                if (obj.getYoaOset() != null) {
                    Saver.saveSigned(buffer, start + 22, start + 24, obj.getYoaOset());
                }

                if (obj.getXoaOrent() != null) {
                    Saver.saveUnsigned(buffer, start + 25, start + 26, obj.getXoaOrent());
                }

                if (obj.getYoaOrent() != null) {
                    Saver.saveUnsigned(buffer, start + 27, start + 28, obj.getYoaOrent());
                }

                if (obj.getXocaOset() != null) {
                    Saver.saveSigned(buffer, start + 29, start + 31, obj.getXocaOset());
                }

                if (obj.getYocaOset() != null) {
                    Saver.saveSigned(buffer, start + 32, start + 34, obj.getYocaOset());
                }

                if (obj.getRefCSys() != null) {
                    Saver.saveUnsigned(buffer, start + 35, start + 35, obj.getRefCSys());
                }

                return length;
            }

            case IOC obj -> {
                sf.setId(SFName.IOC.getValue());
                length = 33;
                if (obj.getXoaOset() != null) {
                    Saver.saveUnsigned(buffer, start + 9, start + 11, obj.getXoaOset());
                }

                if (obj.getYoaOset() != null) {
                    Saver.saveUnsigned(buffer, start + 12, start + 14, obj.getYoaOset());
                }

                if (obj.getXoaOrent() != null) {
                    Saver.saveUnsigned(buffer, start + 15, start + 16, obj.getXoaOrent());
                }

                if (obj.getYoaOrent() != null) {
                    Saver.saveUnsigned(buffer, start + 17, start + 18, obj.getYoaOrent());
                }

                if (obj.getConData1() != null) {
                    Saver.save(buffer, start + 19, start + 26, obj.getConData1());
                }

                if (obj.getXMap() != null) {
                    Saver.saveUnsigned(buffer, start + 27, start + 28, obj.getXMap());
                }

                if (obj.getYMap() != null) {
                    Saver.saveUnsigned(buffer, start + 29, start + 30, obj.getYMap());
                }

                if (obj.getConData2() != null) {
                    Saver.save(buffer, start + 31, start + 32, obj.getConData2());
                }

                return length;
            }

            case IPD obj -> {
                sf.setId(SFName.IPD.getValue());

                if (obj.getIOCAdat() != null) {
                    int size = Saver.save(buffer, start + 9, obj.getIOCAdat());
                    length = Math.max(length, 9 + size);
                }

                return length;
            }

            case IPG obj -> {
                sf.setId(SFName.IPG.getValue());
                length = 26;
                {
                    int size = binary_triplets(buffer, start + 26, obj.getTriplets());
                    length = Math.max(length, 26 + size);
                }

                if (obj.getPgName() != null) {
                    Saver.save(
                            buffer,
                            start + 9,
                            start + 16,
                            obj.getPgName(),
                            Charset.forName("IBM500"));
                }

                if (obj.getIPgFlgs() != null) {
                    Saver.saveUnsigned(buffer, start + 25, start + 25, obj.getIPgFlgs());
                }

                return length;
            }

            case IPO obj -> {
                sf.setId(SFName.IPO.getValue());
                length = 23;
                if (obj.getOvlyOrent() != null) {
                    length = 25;
                }

                if (obj.getTriplets() != null && !obj.getTriplets().isEmpty()) {
                    int size = binary_triplets(buffer, start + 25, obj.getTriplets());
                    length = Math.max(length, 25 + size);
                }

                if (obj.getOvlyName() != null) {
                    Saver.save(
                            buffer,
                            start + 9,
                            start + 16,
                            obj.getOvlyName(),
                            Charset.forName("IBM500"));
                }

                if (obj.getXolOset() != null) {
                    Saver.saveSigned(buffer, start + 17, start + 19, obj.getXolOset());
                }

                if (obj.getYolOset() != null) {
                    Saver.saveSigned(buffer, start + 20, start + 22, obj.getYolOset());
                }

                if (obj.getOvlyOrent() != null) {
                    Saver.saveUnsigned(buffer, start + 23, start + 24, obj.getOvlyOrent());

                }

                return length;
            }

            case IPS obj -> {
                sf.setId(SFName.IPS.getValue());
                length = 23;
                if (obj.getTriplets() != null && !obj.getTriplets().isEmpty()) {
                    {
                        int size = binary_triplets(buffer, start + 23, obj.getTriplets());
                        length = Math.max(length, 23 + size);
                    }
                }

                if (obj.getPsegName() != null) {
                    Saver.save(
                            buffer,
                            start + 9,
                            start + 16,
                            obj.getPsegName(),
                            Charset.forName("IBM500"));
                }

                if (obj.getXpsOset() != null) {
                    Saver.saveSigned(buffer, start + 17, start + 19, obj.getXpsOset());
                }

                if (obj.getYpsOset() != null) {
                    Saver.saveSigned(buffer, start + 20, start + 22, obj.getYpsOset());
                }

                return length;
            }

            case IRD obj -> {
                sf.setId(SFName.IRD.getValue());
                if (obj.getIMdata() != null) {
                    int size = Saver.save(buffer, start + 9, obj.getIMdata());
                    length = Math.max(length, 9 + size);
                }

                return length;
            }

            case LLE obj -> {
                sf.setId(SFName.LLE.getValue());
                length = 10;
                int size = binary_LLERG(buffer, start + 11, obj.getRG());
                length = Math.max(length, 11 + size);

                if (obj.getLnkType() != null) {
                    Saver.saveUnsigned(buffer, start + 9, start + 9, obj.getLnkType());
                }

                return length;
            }

            case LNC obj -> {
                sf.setId(SFName.LNC.getValue());
                length = 11;
                if (obj.getNumDSC() != null) {
                    Saver.saveUnsigned(buffer, start + 9, start + 10, obj.getNumDSC());
                }

                return length;
            }

            case LND obj -> {
                sf.setId(SFName.LND.getValue());
                length = 49;
                if (obj.getTriplets() != null && !obj.getTriplets().isEmpty()) {
                    int size = binary_triplets(buffer, start + 49, obj.getTriplets());
                    length = Math.max(length, 49 + size);
                }

                if (obj.getLNDFlgs() != null) {
                    Saver.saveUnsigned(buffer, start + 9, start + 10, obj.getLNDFlgs());
                }

                if (obj.getIPos() != null) {
                    Saver.saveUnsigned(buffer, start + 11, start + 12, obj.getIPos());
                }

                if (obj.getBPos() != null) {
                    Saver.saveUnsigned(buffer, start + 13, start + 14, obj.getBPos());
                }

                if (obj.getTxtOrent() != null) {
                    Saver.saveUnsigned(buffer, start + 15, start + 18, obj.getTxtOrent());
                }

                if (obj.getFntLID() != null) {
                    Saver.saveUnsigned(buffer, start + 19, start + 19, obj.getFntLID());
                }

                if (obj.getChnlCde() != null) {
                    Saver.saveUnsigned(buffer, start + 20, start + 20, obj.getChnlCde());
                }

                if (obj.getNLNDskp() != null) {
                    Saver.saveUnsigned(buffer, start + 21, start + 22, obj.getNLNDskp());
                }

                if (obj.getNLNDsp() != null) {
                    Saver.saveUnsigned(buffer, start + 23, start + 24, obj.getNLNDsp());
                }

                if (obj.getNLNDreu() != null) {
                    Saver.saveUnsigned(buffer, start + 25, start + 26, obj.getNLNDreu());
                }

                if (obj.getSupName() != null) {
                    Saver.save(
                            buffer,
                            start + 27,
                            start + 34,
                            obj.getSupName(),
                            Charset.forName("IBM500"));
                }

                if (obj.getSOLid() != null) {
                    Saver.saveUnsigned(buffer, start + 35, start + 35, obj.getSOLid());
                }

                if (obj.getDataStrt() != null) {
                    Saver.saveUnsigned(buffer, start + 36, start + 39, obj.getDataStrt());
                }

                if (obj.getDataLgth() != null) {
                    Saver.saveUnsigned(buffer, start + 40, start + 41, obj.getDataLgth());
                }

                if (obj.getTxtColor() != null) {
                    Saver.saveUnsigned(buffer, start + 42, start + 43, obj.getTxtColor());
                }

                if (obj.getNLNDccp() != null) {
                    Saver.saveUnsigned(buffer, start + 44, start + 45, obj.getNLNDccp());
                }

                if (obj.getSubpgID() != null) {
                    Saver.saveUnsigned(buffer, start + 46, start + 46, obj.getSubpgID());
                }

                if (obj.getCCPID() != null) {
                    Saver.saveUnsigned(buffer, start + 47, start + 48, obj.getCCPID());
                }

                return length;
            }

            case MBC obj -> {
                sf.setId(SFName.MBC.getValue());
                int size = binary_MBCRG(buffer, start + 9, obj.getRG());
                length = Math.max(length, 9 + size);

                return length;
            }

            case MCA obj -> {
                sf.setId(SFName.MCA.getValue());
                int size = binary_MCARG(buffer, start + 9, obj.getRG());
                length = Math.max(length, 9 + size);

                return length;
            }

            case MCC obj -> {
                sf.setId(SFName.MCC.getValue());
                int size = binary_MCCRG(buffer, start + 9, obj.getRg());
                length = Math.max(length, 9 + size);

                return length;
            }

            case MCD obj -> {
                sf.setId(SFName.MCD.getValue());
                int size = binary_MCDRG(buffer, start + 9, obj.getRG());
                length = Math.max(length, 9 + size);

                return length;
            }

            case MCF obj -> {
                sf.setId(SFName.MCF.getValue());
                int size = binary_MCFRG(buffer, start + 9, obj.getRG());
                length = Math.max(length, 9 + size);

                return length;
            }

            case MCF1 obj -> {
                sf.setId(SFName.MCF1.getValue());
                length = 10;

                int size = binary_MCF1RG(buffer, start + 13, obj.getRG());
                length = Math.max(length, 13 + size);
                if (!obj.getRG().isEmpty())
                    Saver.saveUnsigned(
                            buffer,
                            start + 13 - 4,
                            start + 13 - 4 + 1 - 1,
                            size / obj.getRG().size());
                else Saver.saveUnsigned(buffer, start + 13 - 4, start + 13 - 4 + 1 - 1, 0);

                if (obj.getRGLength() != null) {
                    Saver.saveUnsigned(buffer, start + 9, start + 9, obj.getRGLength());
                }

                return length;
            }

            case MDD obj -> {
                sf.setId(SFName.MDD.getValue());
                length = 22;
                if (obj.getTriplets() != null && !obj.getTriplets().isEmpty()) {
                    int size = binary_triplets(buffer, start + 22, obj.getTriplets());
                    length = Math.max(length, 22 + size);
                }

                if (obj.getXmBase() != null) {
                    Saver.saveUnsigned(buffer, start + 9, start + 9, obj.getXmBase());
                }

                if (obj.getYmBase() != null) {
                    Saver.saveUnsigned(buffer, start + 10, start + 10, obj.getYmBase());
                }

                if (obj.getXmUnits() != null) {
                    Saver.saveUnsigned(buffer, start + 11, start + 12, obj.getXmUnits());
                }

                if (obj.getYmUnits() != null) {
                    Saver.saveUnsigned(buffer, start + 13, start + 14, obj.getYmUnits());
                }

                if (obj.getXmSize() != null) {
                    Saver.saveUnsigned(buffer, start + 15, start + 17, obj.getXmSize());
                }

                if (obj.getYmSize() != null) {
                    Saver.saveUnsigned(buffer, start + 18, start + 20, obj.getYmSize());
                }

                if (obj.getMDDFlgs() != null) {
                    Saver.saveUnsigned(buffer, start + 21, start + 21, obj.getMDDFlgs());
                }

                return length;
            }

            case MDR obj -> {
                sf.setId(SFName.MDR.getValue());
                int size = binary_MDRRG(buffer, start + 9, obj.getRG());
                length = Math.max(length, 9 + size);

                return length;
            }

            case MFC obj -> {
                sf.setId(SFName.MFC.getValue());
                length = 13;
                if (obj.getTriplets() != null && !obj.getTriplets().isEmpty()) {
                    int size = binary_triplets(buffer, start + 13, obj.getTriplets());
                    length = Math.max(length, 13 + size);
                }

                if (obj.getMFCFlgs() != null) {
                    Saver.saveUnsigned(buffer, start + 9, start + 9, obj.getMFCFlgs());
                }

                if (obj.getMedColl() != null) {
                    Saver.saveUnsigned(buffer, start + 11, start + 11, obj.getMedColl());
                }

                if (obj.getMFCScpe() != null) {
                    Saver.saveUnsigned(buffer, start + 12, start + 12, obj.getMFCScpe());
                }

                return length;
            }

            case MGO obj -> {
                sf.setId(SFName.MGO.getValue());
                int size = binary_MGORG(buffer, start + 9, obj.getRG());
                length = Math.max(length, 9 + size);

                return length;
            }

            case MIO obj -> {
                sf.setId(SFName.MIO.getValue());
                int size = binary_MIORG(buffer, start + 9, obj.getRG());
                length = Math.max(length, 9 + size);

                return length;
            }

            case MMC obj -> {
                sf.setId(SFName.MMC.getValue());
                length = 11;
                if (obj.getRg() != null && !obj.getRg().isEmpty()) {
                    int size = binary_MMCRG(buffer, start + 11, obj.getRg());
                    length = Math.max(length, 11 + size);
                }

                if (obj.getMMCid() != null) {
                    Saver.saveUnsigned(buffer, start + 9, start + 9, obj.getMMCid());
                }

                if (obj.getPARAMETER1() != null) {
                    Saver.saveUnsigned(buffer, start + 10, start + 10, obj.getPARAMETER1());
                }

                return length;
            }

            case MMD obj -> {
                sf.setId(SFName.MMD.getValue());
                int size = binary_MMDRG(buffer, start + 9, obj.getRG());
                length = Math.max(length, 9 + size);

                return length;
            }

            case MMO obj -> {
                sf.setId(SFName.MMO.getValue());
                length = 10;

                int size = binary_MMORG(buffer, start + 13, obj.getRg());
                length = Math.max(length, 13 + size);

                if (obj.getRGLength() != null) {
                    Saver.saveUnsigned(buffer, start + 9, start + 9, obj.getRGLength());
                }

                return length;
            }

            case MMT obj -> {
                sf.setId(SFName.MMT.getValue());
                int size = binary_MMTRG(buffer, start + 9, obj.getRG());
                length = Math.max(length, 9 + size);

                return length;
            }

            case MPG obj -> {
                sf.setId(SFName.MPG.getValue());
                int size = binary_MPGRG(buffer, start + 9, obj.getRG());
                length = Math.max(length, 9 + size);

                return length;
            }

            case MPO obj -> {
                sf.setId(SFName.MPO.getValue());
                int size = binary_MPORG(buffer, start + 9, obj.getRG());
                length = Math.max(length, 9 + size);

                return length;
            }

            case MPS obj -> {
                sf.setId(SFName.MPS.getValue());
                length = 13;

                int size = binary_MPSRG(buffer, start + 13, obj.getFixedLengthRG());
                length = Math.max(length, 13 + size);
                if (!obj.getFixedLengthRG().isEmpty())
                    Saver.saveUnsigned(
                            buffer,
                            start + 13 - 4,
                            start + 13 - 4 + 1 - 1,
                            size / obj.getFixedLengthRG().size());
                else Saver.saveUnsigned(buffer, start + 13 - 4, start + 13 - 4 + 1 - 1, 0);

                if (obj.getRGLength() != null) {
                    Saver.saveUnsigned(buffer, start + 9, start + 9, obj.getRGLength());
                }

                if (obj.getReserved() != null) {
                    Saver.save(buffer, start + 10, start + 12, obj.getReserved());
                }

                return length;
            }

            case MSU obj -> {
                sf.setId(SFName.MSU.getValue());
                int size = binary_MSURG(buffer, start + 9, obj.getRg());
                length = Math.max(length, 9 + size);

                return length;
            }

            case NOP obj -> {
                sf.setId(SFName.NOP.getValue());

                if (obj.getUndfData() != null) {
                    int size = Saver.save(buffer, start + 9, obj.getUndfData());
                    length = Math.max(length, 9 + size);
                }

                return length;
            }

            case OBD obj -> {
                sf.setId(SFName.OBD.getValue());
                int size = binary_triplets(buffer, start + 9, obj.getTriplets());
                length = Math.max(length, 9 + size);

                return length;
            }

            case OBP obj -> {
                sf.setId(SFName.OBP.getValue());
                length = 33;
                if (obj.getOAPosID() != null) {
                    Saver.saveUnsigned(buffer, start + 9, start + 9, obj.getOAPosID());
                }

                if (obj.getRGLength() != null) {
                    Saver.saveUnsigned(buffer, start + 10, start + 10, obj.getRGLength());
                }

                if (obj.getXoaOset() != null) {
                    Saver.saveSigned(buffer, start + 11, start + 13, obj.getXoaOset());
                }

                if (obj.getYoaOset() != null) {
                    Saver.saveSigned(buffer, start + 14, start + 16, obj.getYoaOset());
                }

                if (obj.getXoaOrent() != null) {
                    Saver.saveUnsigned(buffer, start + 17, start + 18, obj.getXoaOrent());
                }

                if (obj.getYoaOrent() != null) {
                    Saver.saveUnsigned(buffer, start + 19, start + 20, obj.getYoaOrent());
                }

                if (obj.getXocaOset() != null) {
                    Saver.saveSigned(buffer, start + 22, start + 24, obj.getXocaOset());
                }

                if (obj.getYocaOset() != null) {
                    Saver.saveSigned(buffer, start + 25, start + 27, obj.getYocaOset());
                }

                if (obj.getXocaOrent() != null) {
                    Saver.saveUnsigned(buffer, start + 28, start + 29, obj.getXocaOrent());
                }

                if (obj.getYocaOrent() != null) {
                    Saver.saveUnsigned(buffer, start + 30, start + 31, obj.getYocaOrent());
                }

                if (obj.getRefCSys() != null) {
                    Saver.saveUnsigned(buffer, start + 32, start + 32, obj.getRefCSys());
                }

                return length;
            }

            case OCD obj -> {
                sf.setId(SFName.OCD.getValue());

                if (obj.getObjCdat() != null) {
                    int size = Saver.save(buffer, start + 9, obj.getObjCdat());
                    length = Math.max(length, 9 + size);
                }

                return length;
            }

            case PEC obj -> {
                sf.setId(SFName.PEC.getValue());
                if (obj.getTriplets() != null && !obj.getTriplets().isEmpty()) {
                    int size = binary_triplets(buffer, start + 11, obj.getTriplets());
                    length = Math.max(length, 11 + size);
                }

                return length;
            }

            case PFC obj -> {
                sf.setId(SFName.PFC.getValue());
                length = 11;
                if (obj.getTriplets() != null && !obj.getTriplets().isEmpty()) {
                    int size = binary_triplets(buffer, start + 13, obj.getTriplets());
                    length = Math.max(length, 13 + size);
                }

                if (obj.getPFCFlgs() != null) {
                    Saver.saveUnsigned(buffer, start + 10, start + 10, obj.getPFCFlgs());
                }

                return length;
            }

            case PGD obj -> {
                sf.setId(SFName.PGD.getValue());
                length = 24;
                if (obj.getTriplets() != null && !obj.getTriplets().isEmpty()) {
                    int size = binary_triplets(buffer, start + 24, obj.getTriplets());
                    length = Math.max(length, 24 + size);
                }

                if (obj.getXpgBase() != null) {
                    Saver.saveUnsigned(buffer, start + 9, start + 9, obj.getXpgBase());
                }

                if (obj.getYpgBase() != null) {
                    Saver.saveUnsigned(buffer, start + 10, start + 10, obj.getYpgBase());
                }

                if (obj.getXpgUnits() != null) {
                    Saver.saveUnsigned(buffer, start + 11, start + 12, obj.getXpgUnits());
                }

                if (obj.getYpgUnits() != null) {
                    Saver.saveUnsigned(buffer, start + 13, start + 14, obj.getYpgUnits());
                }

                if (obj.getXpgSize() != null) {
                    Saver.saveUnsigned(buffer, start + 15, start + 17, obj.getXpgSize());
                }

                if (obj.getYpgSize() != null) {
                    Saver.saveUnsigned(buffer, start + 18, start + 20, obj.getYpgSize());
                }

                if (obj.getReserved() != null) {
                    Saver.saveUnsigned(buffer, start + 21, start + 23, obj.getReserved());
                }

                return length;
            }

            case PGP obj -> {
                sf.setId(SFName.PGP.getValue());
                length = 10;

                int size = binary_PGPRG(buffer, start + 10, obj.getRG());
                length = Math.max(length, 10 + size);

                if (obj.getConstant() != null) {
                    Saver.saveUnsigned(buffer, start + 9, start + 9, obj.getConstant());
                }

                return length;
            }

            case PGP1 obj -> {
                sf.setId(SFName.PGP1.getValue());
                length = 15;
                if (obj.getXOset() != null) {
                    Saver.saveUnsigned(buffer, start + 9, start + 11, obj.getXOset());
                }

                if (obj.getYOset() != null) {
                    Saver.saveUnsigned(buffer, start + 12, start + 14, obj.getYOset());
                }

                return length;
            }

            case PMC obj -> {
                sf.setId(SFName.PMC.getValue());
                length = 10;
                if (obj.getTriplets() != null && !obj.getTriplets().isEmpty()) {
                    int size = binary_triplets(buffer, start + 11, obj.getTriplets());
                    length = Math.max(length, 11 + size);
                }

                if (obj.getPMCid() != null) {
                    Saver.saveUnsigned(buffer, start + 9, start + 9, obj.getPMCid());
                }

                return length;
            }

            case PPO obj -> {
                sf.setId(SFName.PPO.getValue());
                int size = binary_PPORG(buffer, start + 9, obj.getRG());
                length = Math.max(length, 9 + size);

                return length;
            }

            case PTD obj -> {
                sf.setId(SFName.PTD.getValue());
                length = 21;
                if (obj.getRESERVED() != null) {
                    length = 23;
                }

                if (obj.getCS() != null && !obj.getCS().isEmpty()) {
                    int size = binary_cs(buffer, start + 23, obj.getCS());
                    length = Math.max(length, 23 + size);
                }

                if (obj.getXPBASE() != null) {
                    Saver.saveUnsigned(buffer, start + 9, start + 9, obj.getXPBASE());
                }

                if (obj.getYPBASE() != null) {
                    Saver.saveUnsigned(buffer, start + 10, start + 10, obj.getYPBASE());
                }

                if (obj.getXPUNITVL() != null) {
                    Saver.saveUnsigned(buffer, start + 11, start + 12, obj.getXPUNITVL());
                }

                if (obj.getYPUNITVL() != null) {
                    Saver.saveUnsigned(buffer, start + 13, start + 14, obj.getYPUNITVL());
                }

                if (obj.getXPEXTENT() != null) {
                    Saver.saveUnsigned(buffer, start + 15, start + 17, obj.getXPEXTENT());
                }

                if (obj.getYPEXTENT() != null) {
                    Saver.saveUnsigned(buffer, start + 18, start + 20, obj.getYPEXTENT());
                }

                if (obj.getRESERVED() != null) {
                    Saver.saveUnsigned(buffer, start + 21, start + 22, obj.getRESERVED());

                }

                return length;
            }

            case PTD1 obj -> {
                sf.setId(SFName.PTD1.getValue());
                length = 19;
                if (obj.getRESERVED() != null) {
                    length = 21;
                }

                if (obj.getXPBASE() != null) {
                    Saver.saveUnsigned(buffer, start + 9, start + 9, obj.getXPBASE());
                }

                if (obj.getYPBASE() != null) {
                    Saver.saveUnsigned(buffer, start + 10, start + 10, obj.getYPBASE());
                }

                if (obj.getXPUNITVL() != null) {
                    Saver.saveUnsigned(buffer, start + 11, start + 12, obj.getXPUNITVL());
                }

                if (obj.getYPUNITVL() != null) {
                    Saver.saveUnsigned(buffer, start + 13, start + 14, obj.getYPUNITVL());
                }

                if (obj.getXPEXTENT() != null) {
                    Saver.saveUnsigned(buffer, start + 15, start + 16, obj.getXPEXTENT());
                }

                if (obj.getYPEXTENT() != null) {
                    Saver.saveUnsigned(buffer, start + 17, start + 18, obj.getYPEXTENT());
                }

                if (obj.getRESERVED() != null) {
                    Saver.saveUnsigned(buffer, start + 19, start + 20, obj.getRESERVED());
                }

                return length;
            }

            case PTX obj -> {
                sf.setId(SFName.PTX.getValue());
                int size = binary_cs(buffer, start + 9, obj.getCS());
                length = Math.max(length, 9 + size);

                return length;
            }

            case TLE obj -> {
                sf.setId(SFName.TLE.getValue());
                int size = binary_triplets(buffer, start + 9, obj.getTriplets());
                length = Math.max(length, 9 + size);

                return length;
            }

            case FGD obj -> {
                sf.setId(SFName.FGD.getValue());
                length = 13;
                if (obj.getConData() != null) {
                    Saver.save(buffer, start + 9, start + 12, obj.getConData());
                }

                return length;
            }

            default -> throw new IllegalArgumentException("unknown sf: " + sf);
        }
    }
}
