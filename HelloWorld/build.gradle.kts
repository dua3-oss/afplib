import org.gradle.api.plugins.BasePluginExtension

group = "org.afplib.samples"
version = "0.0.1-SNAPSHOT"

extensions.configure<BasePluginExtension> {
    archivesName.set("HelloWorld")
}

dependencies {
    add("implementation", project(":org.afplib"))
}
