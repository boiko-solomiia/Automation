package ua.kma.processor;

import ua.kma.annotations.Email;
import ua.kma.annotations.GenerateValidator;
import ua.kma.annotations.Min;
import ua.kma.annotations.NotBlank;

import javax.annotation.processing.AbstractProcessor;
import javax.annotation.processing.RoundEnvironment;
import javax.annotation.processing.ProcessingEnvironment;
import javax.lang.model.SourceVersion;
import javax.lang.model.element.Element;
import javax.lang.model.element.TypeElement;
import javax.lang.model.element.VariableElement;
import javax.lang.model.util.Elements;
import javax.tools.JavaFileObject;
import java.io.IOException;
import java.io.Writer;
import java.util.Set;

public class ValidatorProcessor extends AbstractProcessor {

    private Elements elementUtils;

    @Override
    public synchronized void init(ProcessingEnvironment processingEnv) {
        super.init(processingEnv);
        this.elementUtils = processingEnv.getElementUtils();
    }

    @Override
    public Set<String> getSupportedAnnotationTypes() {
        return Set.of(GenerateValidator.class.getCanonicalName());
    }

    @Override
    public SourceVersion getSupportedSourceVersion() {
        return SourceVersion.latestSupported();
    }

    @Override
    public boolean process(Set<? extends TypeElement> annotations, RoundEnvironment roundEnv) {
        if (roundEnv.processingOver()) {
            return false;
        }

        for (Element element : roundEnv.getElementsAnnotatedWith(GenerateValidator.class)) {
            if (element instanceof TypeElement classElement) {
                generateValidator(classElement);
            }
        }

        return true;
    }

    private void generateValidator(TypeElement classElement) {
        String packageName = elementUtils.getPackageOf(classElement).getQualifiedName().toString();

        String originalClassName = classElement.getSimpleName().toString();
        String validatorClassName = originalClassName + "Validator";

        String fullValidatorClassName = packageName + "." + validatorClassName;

        StringBuilder code = new StringBuilder();

        code.append("package ").append(packageName).append(";\n\n");

        code.append("import ua.kma.annotations.RuntimeValidator;\n");
        code.append("import ua.kma.annotations.ValidationRule;\n\n");

        code.append("@RuntimeValidator(targetClass = ").append(originalClassName).append(".class)\n");
        code.append("public class ").append(validatorClassName).append(" {\n\n");

        for (Element enclosedElement : classElement.getEnclosedElements()) {
            if (enclosedElement instanceof VariableElement field) {
                generateValidationMethodsForField(code, field, originalClassName);
            }
        }

        code.append("}\n");

        try {
            JavaFileObject file = processingEnv.getFiler()
                    .createSourceFile(fullValidatorClassName, classElement);

            try (Writer writer = file.openWriter()) {
                writer.write(code.toString());
            }
        } catch (IOException e) {
            throw new RuntimeException("Cannot generate validator class", e);
        }
    }

    private void generateValidationMethodsForField(StringBuilder code, VariableElement field, String originalClassName) {
        String fieldName = field.getSimpleName().toString();
        String getterName = "get" + capitalize(fieldName);

        NotBlank notBlank = field.getAnnotation(NotBlank.class);
        if (notBlank != null) {
            code.append("    @ValidationRule(fieldName = \"")
                    .append(fieldName)
                    .append("\", message = \"")
                    .append(escape(notBlank.message()))
                    .append("\")\n");

            code.append("    public boolean validate")
                    .append(capitalize(fieldName))
                    .append("NotBlank(")
                    .append(originalClassName)
                    .append(" object) {\n");

            code.append("        return object.")
                    .append(getterName)
                    .append("() != null && !object.")
                    .append(getterName)
                    .append("().isBlank();\n");

            code.append("    }\n\n");
        }

        Email email = field.getAnnotation(Email.class);
        if (email != null) {
            code.append("    @ValidationRule(fieldName = \"")
                    .append(fieldName)
                    .append("\", message = \"")
                    .append(escape(email.message()))
                    .append("\")\n");

            code.append("    public boolean validate")
                    .append(capitalize(fieldName))
                    .append("Email(")
                    .append(originalClassName)
                    .append(" object) {\n");

            code.append("        return object.")
                    .append(getterName)
                    .append("() != null && object.")
                    .append(getterName)
                    .append("().contains(\"@\");\n");

            code.append("    }\n\n");
        }

        Min min = field.getAnnotation(Min.class);
        if (min != null) {
            code.append("    @ValidationRule(fieldName = \"")
                    .append(fieldName)
                    .append("\", message = \"")
                    .append(escape(min.message()))
                    .append("\")\n");

            code.append("    public boolean validate")
                    .append(capitalize(fieldName))
                    .append("Min(")
                    .append(originalClassName)
                    .append(" object) {\n");

            code.append("        return object.")
                    .append(getterName)
                    .append("() >= ")
                    .append(min.value())
                    .append(";\n");

            code.append("    }\n\n");
        }
    }

    private String capitalize(String text) {
        if (text == null || text.isEmpty()) {
            return text;
        }

        return text.substring(0, 1).toUpperCase() + text.substring(1);
    }

    private String escape(String text) {
        return text.replace("\\", "\\\\").replace("\"", "\\\"");
    }
}