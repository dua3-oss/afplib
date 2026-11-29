package com.dua3.afp.lib.io.chains;

import org.jspecify.annotations.Nullable;

import java.io.IOException;

import com.dua3.afp.lib.base.SF;
import com.dua3.afp.lib.io.Chain;
import com.dua3.afp.lib.io.ChainLink;

public class NullChain implements ChainLink {

    @Override
    public boolean needTwoPass() {
        return false;
    }

    @Override
    public boolean onStructuredField(@Nullable Chain chain, SF sf) throws IOException {
        chain.commit(this, sf);
        return true;
    }

}
