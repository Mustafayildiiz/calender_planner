package com.example.takvimapp.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import lombok.Data;

@Data
public class CategoryRequest {

    @NotBlank(message = "Kategori adi zorunludur")
    private String name;

    @NotBlank(message = "Renk zorunludur")
    @Pattern(regexp = "^#[0-9A-Fa-f]{6}$", message = "Gecerli bir hex renk kodu giriniz (ornek: #3788d8)")
    private String color;
}
