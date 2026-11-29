package com.dua3.afp.lib.io;

import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;

import com.dua3.afp.lib.base.SF;
import org.junit.jupiter.api.Test;

public class AfpFilterChainTest {

    @Test
    public void testNoop() throws IOException {
        File in = new File("testdata/asciiComment.afp");
        File out = File.createTempFile("test", ".afp");
        out.delete();
        out.deleteOnExit();

        AfpFilterChain chain = new AfpFilterChain(in, out);
        chain.filter(new ChainLink() {

            @Override
            public boolean onStructuredField(Chain chain, SF sf) throws IOException {
                chain.commit(this, sf);
                return true;
            }

            @Override
            public boolean needTwoPass() {
                return false;
            }
        });

        try (AfpInputStream a1 = new AfpInputStream(new FileInputStream(in)); AfpInputStream a2 = new AfpInputStream(new FileInputStream(out))) {

            SF sf1, sf2;
            while ((sf1 = a1.readStructuredField()) != null) {
                sf2 = a2.readStructuredField();
                assertTrue(sf1.sameContent(sf2));
            }

        }
    }

    @Test
    public void testNoOutput() throws IOException {
        File in = new File("testdata/asciiComment.afp");

        AfpFilterChain chain = new AfpFilterChain(in, null);
        chain.filter(new ChainLink() {

            @Override
            public boolean onStructuredField(Chain chain, SF sf) throws IOException {
                chain.commit(this, sf);
                return true;
            }

            @Override
            public boolean needTwoPass() {
                return false;
            }
        });

    }

    @Test
    public void testFilterStop() throws IOException {
        File in = new File("testdata/asciiComment.afp");

        AfpFilterChain chain = new AfpFilterChain(in, null);
        chain.filter(new ChainLink() {

            private boolean once = false;

            @Override
            public boolean onStructuredField(Chain chain, SF sf) throws IOException {
                if (once) throw new IllegalAccessError();
                chain.commit(this, sf);
                once = true;
                return false;
            }

            @Override
            public boolean needTwoPass() {
                return false;
            }
        });

    }

    @Test
    public void testTwoFilterStop() throws IOException {
        File in = new File("testdata/asciiComment.afp");

        AfpFilterChain chain = new AfpFilterChain(in, null);
        chain.filter(new ChainLink() {

            private boolean once = false;

            @Override
            public boolean onStructuredField(Chain chain, SF sf) throws IOException {
                if (once) throw new IllegalAccessError();
                chain.commit(this, sf);
                once = true;
                return false;
            }

            @Override
            public boolean needTwoPass() {
                return false;
            }
        }, new ChainLink() {

            private boolean once = false;

            @Override
            public boolean onStructuredField(Chain chain, SF sf) throws IOException {
                if (once) throw new IllegalAccessError();
                chain.commit(this, sf);
                once = true;
                return false;
            }

            @Override
            public boolean needTwoPass() {
                return false;
            }
        });

    }

}
