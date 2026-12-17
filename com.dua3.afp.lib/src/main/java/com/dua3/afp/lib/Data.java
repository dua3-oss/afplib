package com.dua3.afp.lib;

import org.jspecify.annotations.Nullable;

import java.nio.charset.Charset;

/**
 * Helper class to convert some data types.
 *
 * @author Yan Hackl-Feldbusch <yan@hcsystems.de>
 *
 */
public final class Data {
    public static final char[] HEX_LOOKUP = {'0', '1', '2', '3',
            '4', '5', '6', '7', '8', '9', 'a', 'b', 'c', 'd', 'e', 'f'};

    public static final String LEFT = "  <!-- ";
    public static final String RIGHT = " -->";

    private Data() {}

    public static byte[] toSignedShort(int value) {
        byte[] bytes = new byte[2];
        bytes[0] = (byte) ((value >> 8) & 0xff);
        bytes[1] = (byte) (value & 0xff);
        return bytes;
    }

    public static byte[] toSignedMedium(int value) {
        byte[] bytes = new byte[3];
        bytes[0] = (byte) ((value >> 16) & 0xff);
        bytes[1] = (byte) ((value >> 8) & 0xff);
        bytes[2] = (byte) (value & 0xff);
        return bytes;
    }

    public static byte[] toSignedLong(int value) {
        byte[] bytes = new byte[4];
        bytes[0] = (byte) ((value >> 24) & 0xff);
        bytes[1] = (byte) ((value >> 16) & 0xff);
        bytes[2] = (byte) ((value >> 8) & 0xff);
        bytes[3] = (byte) (value & 0xff);
        return bytes;
    }

    public static int toUnsignedByte(byte b) {
        return b & 0xff;
    }

    public static byte[] toUnsignedByte(int value) {
        byte[] bytes = new byte[1];
        bytes[0] = (byte) (value & 0xff);
        return bytes;
    }

    public static int toUnsignedShort(byte[] buffer, int offset) {
        return (toUnsignedByte(buffer[offset]) << 8)
                | toUnsignedByte(buffer[offset + 1]);
    }

    public static byte[] toUnsignedShort(int value) {
        byte[] bytes = new byte[2];
        bytes[0] = (byte) (((value & 0xff00) >> 8) & 0xff);
        bytes[1] = (byte) (value & 0xff);
        return bytes;
    }

    public static byte[] toUnsignedMedium(int value) {
        byte[] bytes = new byte[3];
        bytes[0] = (byte) (((value & 0xff0000) >> 16) & 0xff);
        bytes[1] = (byte) (((value & 0xff00) >> 8) & 0xff);
        bytes[2] = (byte) (value & 0xff);
        return bytes;
    }

    public static byte[] toUnsignedLong(int value) {
        byte[] bytes = new byte[4];
        bytes[0] = (byte) (((value & 0xff000000) >> 24) & 0xff);
        bytes[1] = (byte) (((value & 0xff0000) >> 16) & 0xff);
        bytes[2] = (byte) (((value & 0xff00) >> 8) & 0xff);
        bytes[3] = (byte) (value & 0xff);
        return bytes;
    }

    public static @Nullable Integer toUnsigned(byte[] buffer, int start, int end) {

        if (start > end) throw new IllegalArgumentException("start > end");
        if (end - start > 4) throw new IllegalArgumentException("code size > 32 bit");
        if (end >= buffer.length) return null;

        int value = 0;

        for (int i = start; i <= end; i++) {
            value <<= 8;
            value |= toUnsignedByte(buffer[i]);
        }

        return value;
    }

    public static int toSigned(byte[] buffer, int start, int end) {
        int value = buffer[start];

        for (int i = start + 1; i <= end; i++) {
            value <<= 8;
            value |= toUnsignedByte(buffer[i]);
        }

        return value;
    }

    public static String toHex(byte[] buffer, int start, int length) {
        return formatHex(buffer, start, length, -1, 0, "", "", "", false);
    }

    public static String formatHex(byte[] buffer, int offset, int length,
                                   int maximumBytesPerLine, int indentAmount, String indentString,
                                   String byteDelimiter, String recordDelimiter,
                                   boolean isFormatPrintables) {
        int delimiterCount = length / maximumBytesPerLine;
        int recordCount = delimiterCount + 1;
        int recordIndentSize = indentAmount * indentString.length();
        int totalIndentSize = recordIndentSize * recordCount;
        int hexDigitSize = length * 2;
        int hexDelimiterSize = length * byteDelimiter.length();
        int lineDelimiterSize = recordDelimiter.length() * recordCount;

        int hexCapacity = totalIndentSize + hexDigitSize + hexDelimiterSize
                + lineDelimiterSize;

        StringBuilder hexBuilder = new StringBuilder(hexCapacity);

        int printablesCapacity = 0;
        String printables = null;
        StringBuilder printablesBuilder = null;

        if (isFormatPrintables) {
            int printablesSize = LEFT.length() + maximumBytesPerLine
                    + RIGHT.length();
            printablesCapacity = printablesSize * recordCount;
            printables = get(buffer, offset, length, Charset.forName("ibm500")); // TODO
            // fix
            // charset
        }

        int totalIterations = length;

        if (maximumBytesPerLine != -1) {
            totalIterations = ((length + maximumBytesPerLine - 1) / maximumBytesPerLine)
                    * maximumBytesPerLine;
        }

        for (int i = 0; i < totalIterations; i++) {
            if ((maximumBytesPerLine != -1) && (i % maximumBytesPerLine == 0)) {
                if (i > 0) {
                    hexBuilder.append(recordDelimiter);
                }
                if (isFormatPrintables) {
                    printablesBuilder = new StringBuilder(printablesCapacity);
                    printablesBuilder.append(LEFT);
                }
                hexBuilder.repeat(indentString, Math.max(0, indentAmount));
            } else {
                hexBuilder.append(byteDelimiter);
            }

            if (i < length) {
                int bufferIndex = offset + i;
                hexBuilder.append(HEX_LOOKUP[(buffer[bufferIndex] >> 4) & 0xf]);
                hexBuilder.append(HEX_LOOKUP[(buffer[bufferIndex] & 0xf)]);

                if (isFormatPrintables) {
                    char c = printables.charAt(i);
                    if (c < ' ' || c > '~' || c == '-') {
                        c = '.';
                    }
                    printablesBuilder.append(c);
                }
            } else {
                hexBuilder.append("  ");
                if (isFormatPrintables) {
                    printablesBuilder.append(" ");
                }
            }

            if ((maximumBytesPerLine != -1)
                    && ((i + 1) % maximumBytesPerLine == 0)) {
                if (isFormatPrintables) {
                    hexBuilder.append(printablesBuilder);
                    hexBuilder.append(RIGHT);
                }
            }

        }

        return hexBuilder.toString();
    }

    public static String get(byte[] buffer, int start, int length,
                             Charset charset) {
        return new String(buffer, start, length, charset);
    }
}
