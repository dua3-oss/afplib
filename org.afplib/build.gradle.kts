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
	add("api", "org.slf4j:slf4j-api:1.7.7")
	add("api", "org.apache.commons:commons-lang3:3.3.2")
	add("api", "org.eclipse.emf:org.eclipse.emf.ecore:2.10.1")
	add("api", "org.eclipse.emf:org.eclipse.emf.common:2.10.1")
	add("api", "org.eclipse.emf:org.eclipse.emf.ecore.xmi:2.10.1")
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
