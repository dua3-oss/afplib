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

plugins {
    base
    alias(libs.plugins.cabe) apply false
    alias(libs.plugins.versions) apply false
    alias(libs.plugins.jreleaser)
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

    val publishingExtension = extensions.getByType(PublishingExtension::class.java)
    publishingExtension.publications {
        create<MavenPublication>("mavenJava") {
            from(publicationProject.components["java"])
            artifactId = "afplib"

            pom {
                name.set("AFP Library")
                description.set(provider { publicationProject.description })
                url.set("https://github.com/dua3-oss/afplib")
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
                        roles.add("original-developer")
                    }
                    developer {
                        id.set("axh")
                        name.set("Axel Howind")
                        email.set("axh@dua3.com")
                        roles.add("developer")
                        roles.add("maintainer")
                    }
                }
                scm {
                    connection.set("scm:git:https://github.com/dua3-oss/afplib.git")
                    developerConnection.set("scm:git:https://github.com/dua3-oss/afplib.git")
                    url.set("https://github.com/dua3-oss/afplib")
                }
            }
        }
    }

    publishingExtension.repositories {
        maven {
            name = "stagingDirectory"
            url = rootProject.layout.buildDirectory.dir("staging-deploy").get().asFile.toURI()
        }
    }
}

jreleaser {
    project {
        name.set("afplib")
        version.set(projectVersion)
        group = "com.dua3.afp"
        authors.set(listOf("Yan Hackl-Feldbusch"))
        license.set("Apache-2.0")
        links {
            homepage.set("https://github.com/dua3-oss/afplib")
        }
    }

    signing {
        active.set(org.jreleaser.model.Active.ALWAYS)
        pgp {
            armored.set(true)
        }
    }

    deploy {
        maven {
            mavenCentral {
                create("release-deploy") {
                    active.set(org.jreleaser.model.Active.RELEASE)
                    url.set("https://central.sonatype.com/api/v1/publisher")
                    stagingRepositories.add("build/staging-deploy")
                }
            }
            nexus2 {
                create("snapshot-deploy") {
                    active.set(org.jreleaser.model.Active.SNAPSHOT)
                    snapshotUrl.set("https://central.sonatype.com/repository/maven-snapshots/")
                    applyMavenCentralRules.set(true)
                    snapshotSupported.set(true)
                    closeRepository.set(true)
                    releaseRepository.set(true)
                    stagingRepositories.add("build/staging-deploy")
                }
            }
        }
    }
}

tasks.register("printVersion") {
    description = "Print the project version."
    group = "help"
    doLast { println(projectVersion) }
}
