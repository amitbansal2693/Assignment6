package lv.bootcamp.shelter.controller;

import jakarta.validation.Valid;
import lv.bootcamp.shelter.form.AnimalForm;
import lv.bootcamp.shelter.model.AnimalType;
import lv.bootcamp.shelter.service.AnimalService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequiredArgsConstructor
public class AnimalPageController {

    private final AnimalService animalService;

    @GetMapping("/")
    public String index(Model model, Authentication authentication) {
        addRoleFlags(model, authentication);
        return "index";
    }

    @GetMapping("/login")
    public String loginPage() {
        return "login";
    }

    @GetMapping("/animals")
    public String animals(@RequestParam(required = false) AnimalType type,
                          Model model,
                          Authentication authentication) {
        if (type != null) {
            model.addAttribute("animals", animalService.findAllByType(type));
            model.addAttribute("selectedType", type);
        } else {
            model.addAttribute("animals", animalService.findAll());
            model.addAttribute("selectedType", null);
        }
        if (!model.containsAttribute("form")) {
            model.addAttribute("form", emptyForm());
        }
        model.addAttribute("types", AnimalType.values());
        addRoleFlags(model, authentication);
        return "animals";
    }

    @GetMapping("/animals/{id}")
    public String animalDetail(@PathVariable Long id, Model model, Authentication authentication) {
        var animal = animalService.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Animal not found"));
        model.addAttribute("animal", animal);
        addRoleFlags(model, authentication);
        return "animal";
    }

    @GetMapping("/animals/new")
    public String newAnimalForm(Model model, Authentication authentication) {
        if (!hasRole(authentication, "ROLE_ADMIN")) {
            return "redirect:/animals";
        }
        if (!model.containsAttribute("form")) {
            model.addAttribute("form", emptyForm());
        }
        model.addAttribute("types", AnimalType.values());
        addRoleFlags(model, authentication);
        return "animals-new";
    }

    @PostMapping("/animals")
    public String createAnimal(@Valid @ModelAttribute("form") AnimalForm form,
                               BindingResult bindingResult,
                               Model model,
                               Authentication authentication,
                               RedirectAttributes redirectAttrs) {
        if (bindingResult.hasErrors()) {
            model.addAttribute("animals", animalService.findAll());
            model.addAttribute("types", AnimalType.values());
            addRoleFlags(model, authentication);
            return "animals";
        }

        animalService.createFromForm(form);
        redirectAttrs.addFlashAttribute("message", "Animal added!");
        return "redirect:/animals";
    }

    @PostMapping("/animals/{id}/adopt")
    public String adoptAnimal(@PathVariable Long id, Authentication authentication) {
        animalService.adopt(id, authentication.getName());
        return "redirect:/animals";
    }

    private AnimalForm emptyForm() {
        return new AnimalForm(null, null, null, null, null, null);
    }

    private void addRoleFlags(Model model, Authentication authentication) {
        model.addAttribute("isAdmin", hasRole(authentication, "ROLE_ADMIN"));
        model.addAttribute("isUser", hasRole(authentication, "ROLE_USER"));
    }

    private boolean hasRole(Authentication authentication, String role) {
        if (authentication == null) {
            return false;
        }
        return authentication.getAuthorities().stream().anyMatch(a -> role.equals(a.getAuthority()));
    }
}
