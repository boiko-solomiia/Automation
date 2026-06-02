plugins {
    `kotlin-dsl`
    `java-gradle-plugin`
}

repositories {
    mavenCentral()
}

gradlePlugin {
    plugins {
        create("projectQualityPlugin") {
            id = "project-quality"
            implementationClass = "ProjectQualityPlugin"
        }
    }
}