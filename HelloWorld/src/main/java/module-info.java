import org.jspecify.annotations.NullMarked;

@NullMarked
module afp.hello {
    requires static org.jspecify;
    requires com.dua3.afp.lib;

    exports afp.hello;
}
