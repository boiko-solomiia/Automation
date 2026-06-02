plugins {
    id("java")
    id("project-quality")
}

group = "ua.kma"
version = "1.0-SNAPSHOT"

repositories {
    mavenCentral()
}

dependencies {
    testImplementation(platform("org.junit:junit-bom:5.10.0"))
    testImplementation("org.junit.jupiter:junit-jupiter")
}

tasks.test {
    useJUnitPlatform()
}

tasks.register("prepareSubmissionReport") {
    group = "project quality"
    description = "Runs project quality checks and prepares reports."

    dependsOn("checkReadmeExists", "generateProjectSummary")

    doLast {
        println("Report is ready.")
        println("Check file: build/reports/project-summary.txt")
    }
}