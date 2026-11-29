import org.gradle.api.plugins.BasePluginExtension
import org.gradle.api.tasks.SourceSetContainer
import org.gradle.api.tasks.bundling.Jar
import org.gradle.api.tasks.compile.JavaCompile
import org.gradle.api.file.DuplicatesStrategy

description = "Java object library able to read and write AFP (Advanced Function Presentation) files."

extensions.configure<BasePluginExtension> {
    archivesName.set("afplib")
}

dependencies {
    add("api", libs.log4j.api)
    add("api", libs.jspecify)
    add("testImplementation", libs.junit)
}

val mainOutput = extensions.getByType<SourceSetContainer>().getByName("main").output
val runtimeClasspath = configurations.getByName("runtimeClasspath")

tasks.register<Jar>("fatJar") {
    group = "build"
    description = "Assembles the AFP library and its runtime dependencies into a JAR."
    archiveClassifier.set("jar-with-dependencies")
    manifest.attributes["Automatic-Module-Name"] = "com.dua3.afp.lib"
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

val generatorProject = layout.projectDirectory.dir("../com.dua3.afp.generator")
val sourceSets = extensions.getByType<SourceSetContainer>()
val generator = sourceSets.create("generator") {
    java.srcDir(generatorProject.dir("src/main/java"))
}
dependencies {
    add(generator.implementationConfigurationName, libs.jspecify)
}
val model = generatorProject.file("src/model/afp-java-model.xml")
val generatedModel = layout.buildDirectory.dir("generated/sources/afpModel/java")
val generateAfpModel = tasks.register<JavaExec>("generateAfpModel") {
    group = "build"
    description = "Generates Java classes and factories for the AFP model."
    classpath = generator.runtimeClasspath
    mainModule.set("com.dua3.afp.generator")
    mainClass.set("com.dua3.afp.generator.ModelGenerator")
    inputs.file(model).withPathSensitivity(PathSensitivity.RELATIVE)
    outputs.dir(generatedModel)
    args(model.asFile.absolutePath, generatedModel.get().asFile.absolutePath)
}

afterEvaluate {
    // Cabe normally adds the main output to every JavaExec. The generator must
    // use its own instrumented output to avoid a cycle with compileJava.
    val instrumentGenerator = tasks.named("cabeGenerator")
    val generatorClasses = tasks.named<JavaCompile>("compileGeneratorJava")
    generateAfpModel.configure {
        dependsOn(instrumentGenerator)
        classpath = files(
            layout.buildDirectory.dir("classes-cabe/generator"),
            generator.runtimeClasspath.filter { it != generatorClasses.get().destinationDirectory.get().asFile }
        )
    }
}

sourceSets.named("main") {
    java.srcDir(files(generatedModel).builtBy(generateAfpModel))
}
