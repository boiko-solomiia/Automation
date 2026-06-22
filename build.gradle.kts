plugins {
    id("java")
    id("info.solidsoft.pitest") version "1.19.0"
}

group = "ua.kma"
version = "1.0-SNAPSHOT"

repositories {
    mavenCentral()
}

dependencies {
    testImplementation(platform("org.junit:junit-bom:5.10.0"))
    testImplementation("org.junit.jupiter:junit-jupiter")
    testImplementation("org.mockito:mockito-core:5.23.0")
    testImplementation("org.mockito:mockito-junit-jupiter:5.23.0")
    testImplementation("org.assertj:assertj-core:3.27.7")
    testRuntimeOnly("org.junit.platform:junit-platform-launcher")
}

tasks.test {
    useJUnitPlatform()

    testLogging {
        events("passed", "skipped", "failed")
    }
}

val requestedTasks = gradle.startParameter.taskNames

val runWeakMutationReport = requestedTasks.any {
    it.substringAfterLast(":") == "pitestWeak"
}

val selectedPitTest = if (runWeakMutationReport) {
    "ua.kma.service.BookingDiscountWeakMutationTest"
} else {
    "ua.kma.service.BookingDiscountFixedMutationTest"
}

val selectedReportName = if (runWeakMutationReport) {
    "weak"
} else {
    "fixed"
}

pitest {
    targetClasses.set(setOf(
        "ua.kma.service.BookingDiscountService"
    ))

    targetTests.set(setOf(selectedPitTest))

    junit5PluginVersion.set("1.2.3")

    outputFormats.set(setOf("HTML", "XML"))
    timestampedReports.set(false)

    reportDir.set(
        layout.buildDirectory.dir(
            "reports/pitest/$selectedReportName"
        )
    )
}

tasks.register("pitestWeak") {
    group = "verification"
    description = "Runs PIT using only the intentionally weak mutation test"
    dependsOn("pitest")
}

tasks.register("pitestFixed") {
    group = "verification"
    description = "Runs PIT using the complete fixed mutation test suite"
    dependsOn("pitest")
}