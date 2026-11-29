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
}

allprojects {
    group = "com.dua3.afp"
    repositories {
        mavenCentral()
    }
}

version = libs.versions.project.get()
project(":com.dua3.afp.lib").version = libs.versions.afplib.get()
project(":com.dua3.afp.samples").version = libs.versions.samples.get()
project(":HelloWorld").version = libs.versions.hello.world.get()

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

configure(listOf(project(":com.dua3.afp.lib"), project(":com.dua3.afp.samples"))) {
    val publicationProject = this
    apply(plugin = "maven-publish")
    apply(plugin = "signing")

    val publishingExtension = extensions.getByType(PublishingExtension::class.java)
    publishingExtension.publications {
        create<MavenPublication>("mavenJava") {
            from(publicationProject.components["java"])
            artifactId = if (publicationProject.name == "com.dua3.afp.lib") "afplib" else "samples"

            pom {
                name.set(if (publicationProject.name == "com.dua3.afp.lib") "AFP Library" else "AFP Library Samples")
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
