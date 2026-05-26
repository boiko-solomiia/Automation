package ua.kma.plugin;

import org.apache.maven.plugin.AbstractMojo;
import org.apache.maven.plugin.MojoExecutionException;
import org.apache.maven.plugins.annotations.Mojo;
import org.apache.maven.plugins.annotations.Parameter;

import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.stream.Stream;

@Mojo(name = "generate-report")
public class ReportMojo extends AbstractMojo {

    @Parameter(defaultValue = "${project.build.sourceDirectory}")
    private File sourceDirectory;

    @Parameter(defaultValue = "${project.build.directory}/code-report.txt", property = "report.outputFile")
    private File outputFile;

    @Override
    public void execute() throws MojoExecutionException {
        if (sourceDirectory == null || !sourceDirectory.exists()) {
            getLog().warn("Source directory does not exist: " + sourceDirectory);
            return;
        }

        try {
            List<Path> javaFiles;

            try (Stream<Path> paths = Files.walk(sourceDirectory.toPath())) {
                javaFiles = paths
                        .filter(Files::isRegularFile)
                        .filter(path -> path.toString().endsWith(".java"))
                        .toList();
            }

            int totalLines = 0;
            int classCount = 0;
            int interfaceCount = 0;

            for (Path file : javaFiles) {
                List<String> lines = Files.readAllLines(file, StandardCharsets.UTF_8);
                totalLines += lines.size();

                for (String line : lines) {
                    String trimmed = line.trim();

                    if (trimmed.contains(" class ")) {
                        classCount++;
                    }

                    if (trimmed.contains(" interface ")) {
                        interfaceCount++;
                    }

                }
            }

            String report = """
                    Code Report

                    Total Java files: %d
                    Total lines: %d
                    Total classes: %d
                    Total interfaces: %d
                    """.formatted(
                    javaFiles.size(),
                    totalLines,
                    classCount,
                    interfaceCount
            );

            Path outputPath = outputFile.toPath();

            if (outputPath.getParent() != null) {
                Files.createDirectories(outputPath.getParent());
            }

            Files.writeString(outputPath, report, StandardCharsets.UTF_8);

            getLog().info("Output file: " + outputFile.getAbsolutePath());

        } catch (IOException e) {
            throw new MojoExecutionException("Failed to generate code report", e);
        }
    }

}