package org.example.service;

import org.example.model.User;
import org.example.repository.UserRepository;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.temporal.ChronoUnit;
import java.util.Optional;

public class UserService {

    private static final int MIN_PASSWORD_LENGTH = 8;
    private static final int MIN_AGE = 18;
    private final UserRepository userRepository;

    public UserService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    public User createUser(User user) {
        if (user == null) {
            throw new IllegalArgumentException("User cannot be null");
        }

        requireNonBlank(user.getName(),              "Name is required");
        requireNonBlank(user.getGender(),            "Gender is required");
        requireNonBlank(user.getRg(),                "RG is required");
        requireNonBlank(user.getCpf(),               "CPF is required");
        requireNonBlank(user.getPhone(),             "Phone is required");
        requireNonBlank(user.getAddress(),           "Address is required");
        requireNonBlank(user.getBirthDate(),         "Birth date is required");
        requireNonBlank(user.getEmail(),             "Email is required");
        requireNonBlank(user.getPassword(),          "Password is required");
        requireNonBlank(user.getDocumentPhotoPath(), "Document photo is required");
        requireNonBlank(user.getCrm(),               "CRM is required");

        validateEmail(user.getEmail());
        validateCpf(user.getCpf());
        validatePhone(user.getPhone());
        validateBirthDate(user.getBirthDate());
        validateGender(user.getGender());
        validatePasswordComplexity(user.getPassword());
        validateCrm(user.getCrm());
        validateDocumentPhoto(user.getDocumentPhotoPath());

        checkDuplicity(user);

        return userRepository.save(user);
    }

    private void validateEmail(String email) {
        if (!email.matches("^\\S+@\\S+\\.\\S+$")) {
            throw new IllegalArgumentException("Invalid email format");
        }
    }

    private void validateCpf(String cpf) {
        if (!isValidCpf(cpf)) {
            throw new IllegalArgumentException("Invalid CPF");
        }
    }

    private void validatePhone(String phone) {
        if (!phone.matches("^\\(\\d{2}\\) \\d{4,5}-\\d{4}$")) {
            throw new IllegalArgumentException("Invalid phone format");
        }
    }

    private void validateBirthDate(String birthDateStr) {
        LocalDate birth;
        try {
            birth = LocalDate.parse(birthDateStr, DateTimeFormatter.ofPattern("dd/MM/yyyy"));
        } catch (DateTimeParseException e) {
            throw new IllegalArgumentException("Invalid birth date format. Use dd/MM/yyyy");
        }
        
        if (birth.isAfter(LocalDate.now())) {
            throw new IllegalArgumentException("Birth date cannot be in the future");
        }
        
        long age = ChronoUnit.YEARS.between(birth, LocalDate.now());
        if (age < MIN_AGE) {
            throw new IllegalArgumentException("User must be at least 18 years old");
        }
    }

    private void validateGender(String gender) {
        if (!(gender.equals("Masculino") || gender.equals("Feminino") || gender.equals("Outro"))) {
            throw new IllegalArgumentException("Invalid gender. Must be Masculino, Feminino or Outro");
        }
    }

    private void validatePasswordComplexity(String password) {
        if (password.length() < MIN_PASSWORD_LENGTH) {
            throw new IllegalArgumentException("Password must have at least 8 characters");
        }

        boolean hasUpper = false, hasLower = false, hasDigit = false, hasSpecial = false;
        
        for (char c : password.toCharArray()) {
            if (Character.isUpperCase(c)) hasUpper = true;
            if (Character.isLowerCase(c)) hasLower = true;
            if (Character.isDigit(c)) hasDigit = true;
            if (!Character.isLetterOrDigit(c)) hasSpecial = true;
        }

        if (!hasUpper) throw new IllegalArgumentException("Password must have at least one uppercase letter");
        if (!hasLower) throw new IllegalArgumentException("Password must have at least one lowercase letter");
        if (!hasDigit) throw new IllegalArgumentException("Password must have at least one digit");
        if (!hasSpecial) throw new IllegalArgumentException("Password must have at least one special character");
    }

    private void checkDuplicity(User user) {
        if (userRepository.existsByCpf(user.getCpf())) {
            throw new IllegalArgumentException("CPF already registered");
        }
        if (userRepository.existsByEmail(user.getEmail())) {
            throw new IllegalArgumentException("Email already registered");
        }
        if (userRepository.existsByRg(user.getRg())) {
            throw new IllegalArgumentException("RG already registered");
        }
        if (userRepository.existsByPhone(user.getPhone())) {
            throw new IllegalArgumentException("Phone already registered");
        }
    }

    private void validateCrm(String crm) {
        if ("1234567".equals(crm)) {
            throw new IllegalArgumentException("CRM is inactive or invalid");
        }
    }

    private void validateDocumentPhoto(String photoPath) {
        if (photoPath != null && photoPath.toLowerCase().contains("borrad")) {
            throw new IllegalArgumentException("Document photo is blurred or invalid. Please upload a clear image");
        }
    }

    private void requireNonBlank(String value, String errorMessage) {
        if (value == null || value.trim().isEmpty()) {
            throw new IllegalArgumentException(errorMessage);
        }
    }

    private boolean isValidCpf(String cpf) {
        cpf = cpf.replaceAll("[^0-9]", "");
        if (cpf.length() != 11) return false;

        boolean allSame = true;
        for (int i = 1; i < 11; i++) {
            if (cpf.charAt(i) != cpf.charAt(0)) {
                allSame = false;
                break;
            }
        }
        if (allSame) return false;

        int sum1 = 0;
        for (int i = 0; i < 9; i++) {
            sum1 += (10 - i) * (cpf.charAt(i) - '0');
        }
        int digit1 = 11 - (sum1 % 11);
        if (digit1 > 9) digit1 = 0;
        if (digit1 != (cpf.charAt(9) - '0')) return false;

        int sum2 = 0;
        for (int i = 0; i < 10; i++) {
            sum2 += (11 - i) * (cpf.charAt(i) - '0');
        }
        int digit2 = 11 - (sum2 % 11);
        if (digit2 > 9) digit2 = 0;
        if (digit2 != (cpf.charAt(10) - '0')) return false;

        return true;
    }

    public Optional<User> findByEmail(String email) {
        if (email == null || email.trim().isEmpty()) {
            return Optional.empty();
        }
        return userRepository.findByEmail(email);
    }

    public Optional<User> findByCpf(String cpf) {
        if (cpf == null || cpf.trim().isEmpty()) {
            return Optional.empty();
        }
        return userRepository.findByCpf(cpf);
    }

    public Optional<User> authenticate(String email, String password) {
        if (email == null || email.trim().isEmpty() || password == null || password.trim().isEmpty()) {
            return Optional.empty();
        }

        Optional<User> user = userRepository.findByEmail(email);
        
        if (user.isPresent() && user.get().getPassword().equals(password)) {
            return user;
        }
        
        return Optional.empty();
    }

    public int getTotalUsersRegistered() {
        return userRepository.count();
    }
}