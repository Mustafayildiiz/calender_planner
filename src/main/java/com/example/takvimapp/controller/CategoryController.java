package com.example.takvimapp.controller;

import com.example.takvimapp.dto.request.CategoryRequest;
import com.example.takvimapp.dto.response.CategoryResponse;
import com.example.takvimapp.service.CategoryService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;
import java.util.List;

@Controller
@RequestMapping("/categories")
@RequiredArgsConstructor
public class CategoryController {

    private final CategoryService categoryService;

    @GetMapping
    public String listCategories(Model model, Principal principal) {
        List<CategoryResponse> categories = categoryService.findAllByCurrentUser(principal.getName());
        model.addAttribute("categories", categories);
        return "category/list";
    }

    @GetMapping("/new")
    public String showCreateForm(Model model, Principal principal) {
        List<CategoryResponse> categories = categoryService.findAllByCurrentUser(principal.getName());
        model.addAttribute("categoryRequest", new CategoryRequest());
        model.addAttribute("categories", categories);
        model.addAttribute("isEdit", false);
        return "category/form";
    }

    @PostMapping
    public String createCategory(@Valid @ModelAttribute("categoryRequest") CategoryRequest request,
                                 BindingResult bindingResult,
                                 Model model,
                                 Principal principal) {
        if (bindingResult.hasErrors()) {
            List<CategoryResponse> categories = categoryService.findAllByCurrentUser(principal.getName());
            model.addAttribute("categories", categories);
            model.addAttribute("isEdit", false);
            return "category/form";
        }
        categoryService.save(request, principal.getName());
        return "redirect:/categories";
    }

    @GetMapping("/{id}/edit")
    public String showEditForm(@PathVariable Long id, Model model, Principal principal) {
        CategoryResponse category = categoryService.findById(id, principal.getName());
        List<CategoryResponse> categories = categoryService.findAllByCurrentUser(principal.getName());
        CategoryRequest request = new CategoryRequest();
        request.setName(category.getName());
        request.setColor(category.getColor());
        model.addAttribute("categoryRequest", request);
        model.addAttribute("categories", categories);
        model.addAttribute("categoryId", id);
        model.addAttribute("isEdit", true);
        return "category/form";
    }

    @PostMapping("/{id}/edit")
    public String updateCategory(@PathVariable Long id,
                                 @Valid @ModelAttribute("categoryRequest") CategoryRequest request,
                                 BindingResult bindingResult,
                                 Model model,
                                 Principal principal) {
        if (bindingResult.hasErrors()) {
            List<CategoryResponse> categories = categoryService.findAllByCurrentUser(principal.getName());
            model.addAttribute("categories", categories);
            model.addAttribute("categoryId", id);
            model.addAttribute("isEdit", true);
            return "category/form";
        }
        categoryService.update(id, request, principal.getName());
        return "redirect:/categories";
    }

    @PostMapping("/{id}/delete")
    public String deleteCategory(@PathVariable Long id, Principal principal) {
        categoryService.delete(id, principal.getName());
        return "redirect:/categories";
    }
}
