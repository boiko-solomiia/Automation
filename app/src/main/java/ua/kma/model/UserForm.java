package ua.kma.model;

import ua.kma.annotations.Email;
import ua.kma.annotations.GenerateValidator;
import ua.kma.annotations.Min;
import ua.kma.annotations.NotBlank;

@GenerateValidator
public class UserForm {

    @NotBlank(message = "Name must not be blank")
    private String name;

    @Email(message = "Email must contain @ symbol")
    private String email;

    @Min(value = 18, message = "User must be at least 18 years old")
    private int age;

    public UserForm(String name, String email, int age) {
        this.name = name;
        this.email = email;
        this.age = age;
    }

    public String getName() {
        return name;
    }

    public String getEmail() {
        return email;
    }

    public int getAge() {
        return age;
    }
}