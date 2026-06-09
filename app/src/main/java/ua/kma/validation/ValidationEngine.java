package ua.kma.validation;

import ua.kma.annotations.RuntimeValidator;
import ua.kma.annotations.ValidationRule;

import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;

public class ValidationEngine {

    public List<String> validate(Object object, Object validator) {
        List<String> errors = new ArrayList<>();

        Class<?> validatorClass = validator.getClass();

        RuntimeValidator runtimeValidator =
                validatorClass.getAnnotation(RuntimeValidator.class);

        if (runtimeValidator == null) {
            throw new IllegalArgumentException("Validator class must have @RuntimeValidator annotation");
        }

        Class<?> targetClass = runtimeValidator.targetClass();

        if (!targetClass.isAssignableFrom(object.getClass())) {
            throw new IllegalArgumentException("Validator does not support this object type");
        }

        for (Method method : validatorClass.getDeclaredMethods()) {
            ValidationRule rule = method.getAnnotation(ValidationRule.class);

            if (rule != null) {
                try {
                    Object result = method.invoke(validator, object);

                    if (result instanceof Boolean isValid && !isValid) {
                        errors.add(rule.fieldName() + ": " + rule.message());
                    }
                } catch (Exception e) {
                    throw new RuntimeException("Cannot run validation method: " + method.getName(), e);
                }
            }
        }

        return errors;
    }
}