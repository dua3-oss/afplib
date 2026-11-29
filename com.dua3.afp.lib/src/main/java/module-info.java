import org.jspecify.annotations.NullMarked;

@NullMarked
module com.dua3.afp.lib {
    requires static transitive org.jspecify;
    requires org.apache.logging.log4j;

    exports com.dua3.afp.lib;
    exports com.dua3.afp.lib.afplib;
    exports com.dua3.afp.lib.base;
    exports com.dua3.afp.lib.helper.formdef;
    exports com.dua3.afp.lib.io;
    exports com.dua3.afp.lib.io.chains;
}
