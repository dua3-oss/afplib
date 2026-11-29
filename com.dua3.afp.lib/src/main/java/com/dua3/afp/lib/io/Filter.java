package com.dua3.afp.lib.io;

import java.io.IOException;

import com.dua3.afp.lib.base.SF;

@FunctionalInterface
public interface Filter {

    enum STATE {DROP, MODIFIED, UNTOUCHED, STOP}

    STATE onStructuredField(SF sf) throws IOException;

}
