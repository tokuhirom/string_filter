plugins {
    `java-library`
    id("com.vanniktech.maven.publish") version "0.37.0"
}

group = "me.geso.string_filter"
// Release builds get the version from the GitHub release tag (see .github/workflows/release.yml).
version = System.getenv("LIB_VERSION") ?: "0.0.0-SNAPSHOT"
description = "String filter"

repositories {
    mavenCentral()
}

dependencies {
    api("me.geso:regexp-trie:1.0.5")
    testImplementation("org.apache.commons:commons-lang3:3.4")
    testImplementation("junit:junit:4.13.2")
}

// The library still targets Java 8 bytecode so existing users are not cut off.
// Gradle itself needs JDK 17+ to run; javac's --release flag produces Java 8 class files.
tasks.withType<JavaCompile>().configureEach {
    options.release = 8
    options.encoding = "UTF-8"
    // Silence "source value 8 is obsolete" from newer JDKs.
    options.compilerArgs.addAll(listOf("-Xlint:all", "-Xlint:-options"))
}

tasks.withType<Javadoc>().configureEach {
    options.encoding = "UTF-8"
}

// CI runs the tests on each LTS JDK. Pass -PtestJavaVersion=8 (etc.) to run them on that JDK
// through a Gradle toolchain instead of the JDK running Gradle.
val testJavaVersion = providers.gradleProperty("testJavaVersion")

tasks.test {
    if (testJavaVersion.isPresent) {
        javaLauncher = javaToolchains.launcherFor {
            languageVersion = JavaLanguageVersion.of(testJavaVersion.get())
        }
    }
}

mavenPublishing {
    publishToMavenCentral(automaticRelease = true)
    signAllPublications()

    coordinates("me.geso.string_filter", "string_filter", version.toString())

    pom {
        name = "me.geso.string_filter"
        description = project.description
        url = "https://github.com/tokuhirom/string_filter"
        licenses {
            license {
                name = "MIT License"
                url = "https://opensource.org/licenses/MIT"
            }
        }
        developers {
            developer {
                id = "tokuhirom"
                name = "Tokuhiro Matsuno"
                email = "tokuhirom@gmail.com"
            }
        }
        scm {
            url = "https://github.com/tokuhirom/string_filter"
            connection = "scm:git:https://github.com/tokuhirom/string_filter.git"
            developerConnection = "scm:git:ssh://git@github.com/tokuhirom/string_filter.git"
        }
    }
}
