plugins {
    id("java")
    checkstyle
}

group = "ua.kma"
version = "1.0-SNAPSHOT"

repositories {
    mavenCentral()
}

dependencies {
    testImplementation(platform("org.junit:junit-bom:6.1.0"))
    testImplementation("org.junit.jupiter:junit-jupiter")
    testImplementation("org.junit.platform:junit-platform-suite")
    testRuntimeOnly("org.junit.platform:junit-platform-launcher")
}

tasks.test {
    useJUnitPlatform()
    reports {
        junitXml.required.set(false)
        html.required.set(true)
    }
    testLogging {
        events("passed", "skipped", "failed")
    }
}