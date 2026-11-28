import org.gradle.api.plugins.BasePluginExtension
import org.gradle.api.tasks.SourceSetContainer
import org.gradle.api.tasks.bundling.Jar
import org.gradle.api.file.DuplicatesStrategy

version = "0.0.16-SNAPSHOT"
description = "Java object library able to read and write AFP (Advanced Function Presentation) files."

extensions.configure<BasePluginExtension> {
    archivesName.set("afplib")
}

dependencies {
    add("api", "org.apache.logging.log4j:log4j-api:2.26.1")
    add("api", "org.apache.commons:commons-lang3:3.3.2")
    add("testImplementation", "junit:junit:4.13.1")
}

val mainOutput = extensions.getByType<SourceSetContainer>().getByName("main").output
val runtimeClasspath = configurations.getByName("runtimeClasspath")

tasks.register<Jar>("fatJar") {
    archiveClassifier.set("jar-with-dependencies")
    duplicatesStrategy = DuplicatesStrategy.EXCLUDE
    from(mainOutput)
    dependsOn(runtimeClasspath)
    from({
        runtimeClasspath.map { file ->
            if (file.isDirectory) file else project.zipTree(file)
        }
    })
    exclude("META-INF/*.SF", "META-INF/*.DSA", "META-INF/*.RSA")
}

val generatorProject = layout.projectDirectory.dir("../org.afplib.generator")
val sourceSets = extensions.getByType<SourceSetContainer>()
val generator = sourceSets.create("generator") {
    java.srcDir(generatorProject.dir("src/main/java"))
}
val model = generatorProject.file("src/model/afp-java-model.xml")
val generatedModel = layout.buildDirectory.dir("generated/sources/afpModel/java")
val generateAfpModel = tasks.register<JavaExec>("generateAfpModel") {
    group = "build"
    description = "Generates Java classes and factories for the AFP model."
    classpath = generator.runtimeClasspath
    mainClass.set("org.afplib.generator.ModelGenerator")
    inputs.file(model).withPathSensitivity(PathSensitivity.RELATIVE)
    outputs.dir(generatedModel)
    args(model.asFile.absolutePath, generatedModel.get().asFile.absolutePath)
}

sourceSets.named("main") {
    java.srcDir(files(generatedModel).builtBy(generateAfpModel))
}
