import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.api.GradleException

class ProjectQualityPlugin : Plugin<Project> {

    override fun apply(project: Project) {

        project.tasks.register("generateProjectSummary") {
            group = "project quality"
            description = "Generates a short summary of Java source files."

            doLast {
                val sourceDir = project.file("src/main/java")
                val reportDir = project.file("build/reports")
                val reportFile = reportDir.resolve("project-summary.txt")

                reportDir.mkdirs()

                val javaFiles = if (sourceDir.exists()) {
                    sourceDir.walkTopDown()
                        .filter { it.isFile && it.extension == "java" }
                        .toList()
                } else {
                    emptyList()
                }

                val totalLines = javaFiles.sumOf { it.readLines().size }

                reportFile.writeText(
                    """
                    Project summary
                    Project name: ${project.name}
                    Java files: ${javaFiles.size}
                    Total lines of code: $totalLines
                    """.trimIndent()
                )

                println("Project summary generated: ${reportFile.absolutePath}")
            }
        }

        project.tasks.register("checkReadmeExists") {
            group = "project quality"
            description = "Checks whether README.md exists in the project."

            doLast {
                val readme = project.file("README.md")

                if (!readme.exists()) {
                    throw GradleException("README.md is missing. Please add project documentation.")
                }

                println("README.md exists.")
            }
        }
    }
}