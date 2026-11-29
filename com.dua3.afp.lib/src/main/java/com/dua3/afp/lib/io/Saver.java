package com.dua3.afp.lib.io;

import org.jspecify.annotations.Nullable;

import java.nio.charset.Charset;

import com.dua3.afp.lib.Data;

final class Saver {

    private static final Charset DEFAULT_CHARSET = Charset.forName("ibm500");

    private Saver() {}

    static void save(byte[] buffer, int start, int stop, String string, @Nullable Charset charset) {
        byte[] bString = string.getBytes(charset == null ? DEFAULT_CHARSET : charset);

        save(buffer, start, stop, bString);
    }

    static int save(byte[] buffer, int start, @Nullable String string, @Nullable Charset charset) {
//		CharsetEncoder enc = charset == null ? DEFAULT_CHARSET.newEncoder() : charset.newEncoder();
        byte[] bString = string == null ? new byte[0] : string.getBytes(charset == null ? DEFAULT_CHARSET : charset);

        // TODO replace this hack with something reasonable (supress BOM)
        if (charset != null && charset.name().equals("UTF-16") && bString.length >= 2 && bString[0] == (byte) 0xfe && bString[1] == (byte) 0xff) {
            byte[] b = new byte[bString.length - 2];
            System.arraycopy(bString, 2, b, 0, b.length);
            bString = b;
        }

        return save(buffer, start, bString);
    }

    static void save(byte[] buffer, int start, int stop, byte[] b) {
        for (int i = start; i <= stop && (i - start) < b.length; i++)
            buffer[i] = b[i - start];

        for (int i = start + b.length; i <= stop; i++)
            buffer[i] = (byte) 0x0;
    }

    static int save(byte[] buffer, int start, byte @Nullable [] b) {
        if (b == null) return 0;
        int stop = start + b.length - 1;

        if (stop + 1 - start >= 0) System.arraycopy(b, start - start, buffer, start, stop + 1 - start);

        return b.length;
    }

    static void saveSigned(byte[] buffer, int start, int stop, Integer integer) {
        byte[] bInt = switch (stop - start) {
            case 0 -> Data.toUnsignedByte(integer);
            case 1 -> Data.toSignedShort(integer);
            case 2 -> Data.toSignedMedium(integer);
            case 3 -> Data.toSignedLong(integer);
            default -> throw new IllegalArgumentException("" + (stop - start));
        };

        if (stop + 1 - start >= 0) System.arraycopy(bInt, start - start, buffer, start, stop + 1 - start);
    }

    static void saveUnsigned(byte[] buffer, int start, int stop, Integer integer) {
        byte[] bInt = switch (stop - start) {
            case 0 -> Data.toUnsignedByte(integer);
            case 1 -> Data.toUnsignedShort(integer);
            case 2 -> Data.toUnsignedMedium(integer);
            case 3 -> Data.toUnsignedLong(integer);
            default -> throw new IllegalArgumentException("" + (stop - start));
        };

        if (stop + 1 - start >= 0) System.arraycopy(bInt, start - start, buffer, start, stop + 1 - start);
    }

}
