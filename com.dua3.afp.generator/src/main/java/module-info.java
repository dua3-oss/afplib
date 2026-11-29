import org.jspecify.annotations.NullMarked;

@NullMarked
module com.dua3.afp.generator {
    requires static org.jspecify;
    requires java.xml;

    exports com.dua3.afp.generator;
}
