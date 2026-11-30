import com.github.benmanes.gradle.versions.updates.DependencyUpdatesTask
import org.gradle.api.JavaVersion
import org.gradle.api.plugins.JavaPluginExtension
import org.gradle.api.publish.PublishingExtension
import org.gradle.api.publish.maven.MavenPublication
import org.gradle.api.tasks.compile.JavaCompile
import org.gradle.api.tasks.bundling.Jar
import org.gradle.api.tasks.javadoc.Javadoc
import org.gradle.api.tasks.testing.Test
import org.gradle.external.javadoc.StandardJavadocDocletOptions
import org.gradle.plugins.signing.SigningExtension

plugins {
    alias(libs.plugins.cabe) apply false
    alias(libs.plugins.versions) apply false
}

private val nonStableVersionPattern = Regex(
    "[0-9,.v-]+-(?:rc|ea|alpha|beta|b|M|SNAPSHOT)(?:[+-]?[0-9]+)?",
    RegexOption.IGNORE_CASE
)

private fun isStableVersion(version: String): Boolean {
    val stableKeyword = listOf("RELEASE", "FINAL", "GA").any { version.uppercase().contains(it) }
    return stableKeyword || !nonStableVersionPattern.matches(version)
}

val projectVersion = libs.versions.project.get()

allprojects {
    group = "com.dua3.afp"
    version = projectVersion
    apply(plugin = rootProject.libs.plugins.versions.get().pluginId)
    dependencyLocking {
        lockAllConfigurations()
    }
    repositories {
        mavenCentral()
    }

    tasks.withType<DependencyUpdatesTask>().configureEach {
        notCompatibleWithConfigurationCache("The gradle-versions-plugin does not support the configuration cache.")
        rejectVersionIf { !isStableVersion(candidate.version) }
    }
}

if (gradle.startParameter.taskNames.any { it == "dependencyUpdates" || it.endsWith(":dependencyUpdates") }) {
    gradle.startParameter.isParallelProjectExecutionEnabled = false
}

val jspecifyDependency = libs.jspecify
val junitBom = libs.junit.bom
val junitJupiter = libs.junit.jupiter
val junitLauncher = libs.junit.platform.launcher

subprojects {
    apply(plugin = "java-library")
    afterEvaluate {
        apply(plugin = "com.dua3.cabe")
    }

    dependencies {
        add("compileOnly", jspecifyDependency)
        add("testImplementation", platform(junitBom))
        add("testImplementation", junitJupiter)
        add("testRuntimeOnly", junitLauncher)
    }

    extensions.configure<JavaPluginExtension> {
        sourceCompatibility = JavaVersion.VERSION_21
        targetCompatibility = JavaVersion.VERSION_21
        withSourcesJar()
        withJavadocJar()
    }

    tasks.withType<JavaCompile>().configureEach {
        options.release = 21
        options.encoding = "UTF-8"
    }

    tasks.withType<Test>().configureEach {
        useJUnitPlatform()
    }

    tasks.withType<Javadoc>().configureEach {
        (options as StandardJavadocDocletOptions).addBooleanOption("Xdoclint:none", true)
    }

    tasks.withType<Jar>().matching { it.name == "sourcesJar" || it.name == "javadocJar" }.configureEach {
        exclude("**/*.class")
    }
}

project(":com.dua3.afp.lib") {
    val publicationProject = this
    apply(plugin = "maven-publish")
    apply(plugin = "signing")

    val publishingExtension = extensions.getByType(PublishingExtension::class.java)
    publishingExtension.publications {
        create<MavenPublication>("mavenJava") {
            from(publicationProject.components["java"])
            artifactId = "afplib"

            pom {
                name.set("AFP Library")
                description.set(publicationProject.description)
                url.set("https://github.com/yan74/afplib")
                licenses {
                    license {
                        name.set("The Apache Software License, Version 2.0")
                        url.set("https://www.apache.org/licenses/LICENSE-2.0.txt")
                    }
                }
                developers {
                    developer {
                        id.set("yan74")
                        name.set("Yan Hackl-Feldbusch")
                        email.set("yan@hcsystems.de")
                    }
                }
                scm {
                    connection.set("scm:git:git@github.com:yan74/afplib.git")
                    developerConnection.set("scm:git:git@github.com:yan74/afplib.git")
                    url.set("git@github.com:yan74/afplib.git")
                }
            }
        }
    }

    publishingExtension.repositories {
        maven {
            name = "sonatype"
            url = if (publicationProject.version.toString().endsWith("SNAPSHOT")) {
                publicationProject.uri("https://oss.sonatype.org/content/repositories/snapshots")
            } else {
                publicationProject.uri("https://oss.sonatype.org/service/local/staging/deploy/maven2/")
            }
            credentials {
                username = publicationProject.providers.gradleProperty("ossrhUsername")
                    .orElse(publicationProject.providers.environmentVariable("OSSRH_USERNAME")).orNull
                password = publicationProject.providers.gradleProperty("ossrhPassword")
                    .orElse(publicationProject.providers.environmentVariable("OSSRH_PASSWORD")).orNull
            }
        }
    }

    val signingExtension = extensions.getByType(SigningExtension::class.java)
    signingExtension.useGpgCmd()
    signingExtension.isRequired = false
    signingExtension.sign(publishingExtension.publications["mavenJava"])
    gradle.taskGraph.whenReady {
        signingExtension.isRequired = allTasks.any { task ->
            task.name.startsWith("publish") && !task.name.contains("ToMavenLocal")
        }
    }
}
