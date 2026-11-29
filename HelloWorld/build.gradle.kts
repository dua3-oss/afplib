import org.gradle.api.plugins.BasePluginExtension

group = "org.afplib.samples"

extensions.configure<BasePluginExtension> {
    archivesName.set("HelloWorld")
}

dependencies {
    add("implementation", project(":com.dua3.afp.lib"))
}
