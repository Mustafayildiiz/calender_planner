package com.example.takvimapp.dto.request;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class RegisterRequest {

    @NotBlank(message = "Kullanici adi zorunludur")
    @Size(min = 3, max = 50, message = "Kullanici adi 3-50 karakter olmalidir")
    private String username;

    @NotBlank(message = "E-posta zorunludur")
    @Email(message = "Gecerli bir e-posta adresi giriniz")
    private String email;

    @NotBlank(message = "Ad soyad zorunludur")
    private String fullName;

    @NotBlank(message = "Sifre zorunludur")
    @Size(min = 6, message = "Sifre en az 6 karakter olmalidir")
    private String password;

    @NotBlank(message = "Sifre tekrari zorunludur")
    private String confirmPassword;
}
