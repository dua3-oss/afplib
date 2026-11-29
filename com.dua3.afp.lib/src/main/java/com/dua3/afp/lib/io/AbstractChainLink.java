package com.dua3.afp.lib.io;

import org.jspecify.annotations.Nullable;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

import com.dua3.afp.lib.base.SF;

public abstract class AbstractChainLink implements ChainLink {

    protected List<SF> sfBuffer = new ArrayList<>();
    protected @Nullable Chain chain;

    private long nsFirstPass = 0;
    private long nsSecondPass = 0;

    public long getNsFirstPass() {
        return nsFirstPass;
    }

    public long getNsSecondPass() {
        return nsSecondPass;
    }

    @Override
    public boolean needTwoPass() {
        return false;
    }

    @Override
    public final boolean onStructuredField(@Nullable Chain chain, SF sf) throws IOException {
        long time = System.nanoTime();

        if (chain == null) {
            try {
                return read(sf);
            } finally {
                time = System.nanoTime() - time;
                nsFirstPass += time;
            }
        }

        try {
            this.chain = chain;
            sfBuffer.add(sf);
            if (!onStructuredField(sf)) {
                commit();
                return false;
            }

            return true;
        } finally {
            time = System.nanoTime() - time;
            nsSecondPass += time;
        }
    }

    protected abstract boolean onStructuredField(SF sf) throws IOException;

    protected void commit() throws IOException {
        if (sfBuffer.isEmpty()) return;

        chain.commit(this, sfBuffer.toArray(SF[]::new));
        sfBuffer.clear();
    }

    protected boolean read(SF sf) {
        return false;
    }

}
