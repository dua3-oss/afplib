import org.jspecify.annotations.NullMarked;

@NullMarked
module com.dua3.afp.samples {
    requires static org.jspecify;
    requires transitive com.dua3.afp.lib;
    requires org.apache.logging.log4j;

    exports com.dua3.afp.samples;
    exports com.dua3.afp.samples.snippets;
}
