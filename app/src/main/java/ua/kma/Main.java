package ua.kma;

import ua.kma.model.UserForm;
import ua.kma.model.UserFormValidator;
import ua.kma.validation.ValidationEngine;
import java.util.List;

public class Main {
    public static void main(String[] args) {
        ValidationEngine engine = new ValidationEngine();
        UserFormValidator validator = new UserFormValidator();

        UserForm user = new UserForm("Solomiia", "solomiia@gmail.com", 19);
        UserForm invalidUser = new UserForm("", "wrong-email", 15);

        System.out.println("Valid user errors:");
        List<String> validErrors = engine.validate(user, validator);
        System.out.println(validErrors);

        System.out.println();

        System.out.println("Invalid user errors:");
        List<String> invalidErrors = engine.validate(invalidUser, validator);
        System.out.println(invalidErrors);
    }
}