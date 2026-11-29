package com.dua3.afp.lib.io;

import java.io.EOFException;
import java.io.File;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.io.RandomAccessFile;

import com.dua3.afp.lib.base.SF;
import org.jspecify.annotations.Nullable;

public class AfpFile extends RandomAccessFile {

    int leadingLengthBytes = -1;

    private static final class AfpIn extends InputStream {
        private final AfpFile afpFile;

        private AfpIn(AfpFile afpFile) {
            this.afpFile = afpFile;
        }

        @Override
        public int read(byte[] b, int off, int len) throws IOException {
            return afpFile.read(b, off, len);
        }

        @Override
        public int read() throws IOException {
            try {
                return afpFile.readByte();
            } catch (EOFException e) {
                return -1;
            }
        }
    }

    private static final class AfpOut extends OutputStream {
        private AfpFile afpFile;

        private AfpOut(AfpFile afpFile) {
            this.afpFile = afpFile;
        }

        @Override
        public void write(byte[] b, int off, int len) throws IOException {
            afpFile.write(b, off, len);
        }

        @Override
        public void write(int b) throws IOException {
            afpFile.writeByte(b);
        }
    }

    public AfpFile(File file, String mode) throws FileNotFoundException {
        super(file, mode);
    }

    public @Nullable SF readStructuredField() throws IOException {
        try (AfpInputStream afpin = new AfpInputStream(new AfpIn(this), leadingLengthBytes)) {
            SF sf = afpin.readStructuredField();
            if (leadingLengthBytes == -1) leadingLengthBytes = afpin.getLeadingLengthBytes();
            return sf;
        }
    }

    public void writeStructuredField(SF sf) throws IOException {
        try (AfpOutputStream afpout = new AfpOutputStream(new AfpOut(this))) {
            afpout.writeStructuredField(sf);
        }
    }

}
