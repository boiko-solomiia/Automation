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

@Mojo(name = "collect")
public class CollectMojo extends AbstractMojo {

    @Parameter(defaultValue = "${project.build.sourceDirectory}")
    private File sourceDirectory;

    @Parameter(defaultValue = "${project.build.directory}/all-java-sources.txt", property = "collect.outputFile")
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

            if (javaFiles.isEmpty()) {
                getLog().warn("No Java files found in: " + sourceDirectory);
                return;
            }

            if (outputFile.getParentFile() != null) {
                outputFile.getParentFile().mkdirs();
            }
            StringBuilder result = new StringBuilder();

            for (Path file : javaFiles) {
                result.append("// File: ").append(sourceDirectory.toPath().relativize(file)).append("\n\n\n");
                result.append(Files.readString(file, StandardCharsets.UTF_8)).append("\n\n\n");
            }

            Files.writeString(outputFile.toPath(), result.toString(), StandardCharsets.UTF_8);

            getLog().info("Output file: " + outputFile.getAbsolutePath());

        } catch (IOException e) {
            throw new MojoExecutionException("Failed to collect Java source files", e);
        }
    }
}