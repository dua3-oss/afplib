import org.gradle.api.plugins.BasePluginExtension
import org.gradle.api.tasks.SourceSetContainer
import org.gradle.api.tasks.bundling.Jar
import org.gradle.api.file.DuplicatesStrategy

description = "Samples using the object library able to read and write AFP (Advanced Function Presentation) files."

extensions.configure<BasePluginExtension> {
    archivesName.set("samples")
}

dependencies {
    add("api", project(":com.dua3.afp.lib"))
    add("implementation", libs.log4j.api)
    add("runtimeOnly", libs.log4j.core)
    add("testImplementation", libs.junit)
}

val mainOutput = extensions.getByType<SourceSetContainer>().getByName("main").output
val runtimeClasspath = configurations.getByName("runtimeClasspath")

tasks.register<Jar>("fatJar") {
    group = "build"
    description = "Assembles the AFP samples and their runtime dependencies into a JAR."
    archiveClassifier.set("jar-with-dependencies")
    manifest.attributes["Automatic-Module-Name"] = "com.dua3.afp.samples"
    duplicatesStrategy = DuplicatesStrategy.EXCLUDE
    from(mainOutput)
    dependsOn(runtimeClasspath)
    from({
        runtimeClasspath.map { file ->
            if (file.isDirectory) file else project.zipTree(file)
        }
    })
    exclude("META-INF/*.SF", "META-INF/*.DSA", "META-INF/*.RSA")
    exclude("**/module-info.class")
}
