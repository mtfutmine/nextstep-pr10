package com.example.pr6api.controller;

import com.example.pr6api.dto.InternshipRequest;
import com.example.pr6api.dto.ApplicationAdminRequest;
import com.example.pr6api.dto.CompanyRequest;
import com.example.pr6api.dto.FavoriteRequest;
import com.example.pr6api.dto.NamedEntityRequest;
import com.example.pr6api.dto.UserAdminRequest;
import com.example.pr6api.service.ApplicationService;
import com.example.pr6api.service.FavoriteService;
import com.example.pr6api.service.InternshipService;
import com.example.pr6api.service.ReferenceService;
import com.example.pr6api.service.UserService;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
public class PortalController {

    private final InternshipService internshipService;
    private final ApplicationService applicationService;
    private final FavoriteService favoriteService;
    private final UserService userService;
    private final ReferenceService referenceService;

    public PortalController(InternshipService internshipService, ApplicationService applicationService,
                            FavoriteService favoriteService, UserService userService,
                            ReferenceService referenceService) {
        this.internshipService = internshipService;
        this.applicationService = applicationService;
        this.favoriteService = favoriteService;
        this.userService = userService;
        this.referenceService = referenceService;
    }

    @GetMapping("/internships")
    @PreAuthorize("hasAnyRole('APPLICANT', 'EMPLOYER', 'ADMIN')")
    public String internships(Model model) {
        model.addAttribute("internships", internshipService.getAll());
        return "internships";
    }

    @GetMapping("/internships/new")
    @PreAuthorize("hasAnyRole('EMPLOYER', 'ADMIN')")
    public String newInternship(Model model) {
        model.addAttribute("internship", new InternshipRequest());
        addInternshipReferences(model);
        return "internship-form";
    }

    @PostMapping("/internships/new")
    @PreAuthorize("hasAnyRole('EMPLOYER', 'ADMIN')")
    public String createInternship(@Valid InternshipRequest internship, BindingResult bindingResult,
                                   Model model) {
        if (bindingResult.hasErrors()) {
            addInternshipReferences(model);
            return "internship-form";
        }
        internshipService.create(internship);
        return "redirect:/internships";
    }

    @GetMapping("/internships/{id}/edit")
    @PreAuthorize("hasAnyRole('EMPLOYER', 'ADMIN')")
    public String editInternship(@PathVariable Long id, Model model) {
        model.addAttribute("internship", internshipService.getRequestById(id));
        model.addAttribute("editId", id);
        addInternshipReferences(model);
        return "internship-form";
    }

    @PostMapping("/internships/{id}/edit")
    @PreAuthorize("hasAnyRole('EMPLOYER', 'ADMIN')")
    public String updateInternship(@PathVariable Long id, @Valid InternshipRequest internship,
                                   BindingResult bindingResult, Model model) {
        if (bindingResult.hasErrors()) {
            model.addAttribute("editId", id);
            addInternshipReferences(model);
            return "internship-form";
        }
        internshipService.update(id, internship);
        return "redirect:/internships";
    }

    @PostMapping("/internships/{id}/delete")
    @PreAuthorize("hasAnyRole('EMPLOYER', 'ADMIN')")
    public String deleteInternship(@PathVariable Long id) {
        internshipService.delete(id);
        return "redirect:/internships";
    }

    @GetMapping("/applications")
    @PreAuthorize("hasAnyRole('APPLICANT', 'EMPLOYER', 'ADMIN')")
    public String applications(Authentication authentication, Model model) {
        model.addAttribute("applications", isAdminOrEmployer(authentication)
                ? applicationService.getAll()
                : applicationService.getByUsername(authentication.getName()));
        return "applications";
    }

    @PostMapping("/applications/new")
    @PreAuthorize("hasAnyRole('APPLICANT', 'ADMIN')")
    public String createApplication(@RequestParam Long internshipId, Authentication authentication) {
        applicationService.createForUser(authentication.getName(), internshipId);
        return "redirect:/applications";
    }

    @PostMapping("/applications/{id}/status")
    @PreAuthorize("hasAnyRole('EMPLOYER', 'ADMIN')")
    public String updateApplicationStatus(@PathVariable Long id, @RequestParam String status) {
        applicationService.updateStatus(id, status);
        return "redirect:/applications";
    }

    @PostMapping("/applications/{id}/delete")
    @PreAuthorize("hasAnyRole('APPLICANT', 'ADMIN')")
    public String deleteApplication(@PathVariable Long id, Authentication authentication) {
        applicationService.deleteOwned(id, authentication.getName(), isAdministrator(authentication));
        return "redirect:/applications";
    }

    @GetMapping("/favorites")
    @PreAuthorize("hasAnyRole('APPLICANT', 'ADMIN')")
    public String favorites(Authentication authentication, Model model) {
        model.addAttribute("favorites", isAdministrator(authentication)
                ? favoriteService.getAll()
                : favoriteService.getByUsername(authentication.getName()));
        return "favorites";
    }

    @PostMapping("/favorites/new")
    @PreAuthorize("hasAnyRole('APPLICANT', 'ADMIN')")
    public String addFavorite(@RequestParam Long internshipId, Authentication authentication) {
        favoriteService.addForUser(authentication.getName(), internshipId);
        return "redirect:/favorites";
    }

    @PostMapping("/favorites/{id}/delete")
    @PreAuthorize("hasAnyRole('APPLICANT', 'ADMIN')")
    public String deleteFavorite(@PathVariable Long id, Authentication authentication) {
        favoriteService.removeOwned(id, authentication.getName(), isAdministrator(authentication));
        return "redirect:/favorites";
    }

    @GetMapping("/users")
    @PreAuthorize("hasRole('ADMIN')")
    public String users(Model model) {
        model.addAttribute("users", userService.getAll());
        return "users";
    }

    @GetMapping("/users/new")
    @PreAuthorize("hasRole('ADMIN')")
    public String newUser(Model model) {
        model.addAttribute("user", new UserAdminRequest());
        addUserReferences(model);
        return "user-form";
    }

    @PostMapping("/users/new")
    @PreAuthorize("hasRole('ADMIN')")
    public String createUser(@Valid UserAdminRequest user, BindingResult result, Model model) {
        if (result.hasErrors()) { addUserReferences(model); return "user-form"; }
        userService.saveAdmin(null, user);
        return "redirect:/users";
    }

    @GetMapping("/users/{id}/edit")
    @PreAuthorize("hasRole('ADMIN')")
    public String editUser(@PathVariable Long id, Model model) {
        model.addAttribute("user", userService.getAdminRequest(id));
        model.addAttribute("editId", id);
        addUserReferences(model);
        return "user-form";
    }

    @PostMapping("/users/{id}/edit")
    @PreAuthorize("hasRole('ADMIN')")
    public String updateUser(@PathVariable Long id, @Valid UserAdminRequest user,
                             BindingResult result, Model model) {
        if (result.hasErrors()) { model.addAttribute("editId", id); addUserReferences(model); return "user-form"; }
        userService.saveAdmin(id, user);
        return "redirect:/users";
    }

    @PostMapping("/users/{id}/delete")
    @PreAuthorize("hasRole('ADMIN')")
    public String deleteUser(@PathVariable Long id) { userService.delete(id); return "redirect:/users"; }

    @GetMapping("/cities")
    @PreAuthorize("hasAnyRole('APPLICANT', 'EMPLOYER', 'ADMIN')")
    public String cities(Model model) {
        model.addAttribute("cities", referenceService.getCities());
        return "cities";
    }

    @GetMapping("/cities/new")
    @PreAuthorize("hasRole('ADMIN')")
    public String newCity(Model model) { model.addAttribute("item", new NamedEntityRequest()); return "city-form"; }

    @PostMapping("/cities/new")
    @PreAuthorize("hasRole('ADMIN')")
    public String createCity(@Valid NamedEntityRequest item, BindingResult result) {
        if (result.hasErrors()) return "city-form";
        referenceService.saveCity(null, item); return "redirect:/cities";
    }

    @GetMapping("/cities/{id}/edit")
    @PreAuthorize("hasRole('ADMIN')")
    public String editCity(@PathVariable Long id, Model model) {
        model.addAttribute("item", referenceService.getCityRequest(id)); model.addAttribute("editId", id); return "city-form";
    }

    @PostMapping("/cities/{id}/edit")
    @PreAuthorize("hasRole('ADMIN')")
    public String updateCity(@PathVariable Long id, @Valid NamedEntityRequest item, BindingResult result, Model model) {
        if (result.hasErrors()) { model.addAttribute("editId", id); return "city-form"; }
        referenceService.saveCity(id, item); return "redirect:/cities";
    }

    @PostMapping("/cities/{id}/delete")
    @PreAuthorize("hasRole('ADMIN')")
    public String deleteCity(@PathVariable Long id) { referenceService.deleteCity(id); return "redirect:/cities"; }

    @GetMapping("/companies")
    @PreAuthorize("hasAnyRole('APPLICANT', 'EMPLOYER', 'ADMIN')")
    public String companies(Model model) {
        model.addAttribute("companies", referenceService.getCompanies());
        return "companies";
    }

    @GetMapping("/companies/new")
    @PreAuthorize("hasRole('ADMIN')")
    public String newCompany(Model model) {
        model.addAttribute("item", new CompanyRequest()); model.addAttribute("cities", referenceService.getCities()); return "company-form";
    }

    @PostMapping("/companies/new")
    @PreAuthorize("hasRole('ADMIN')")
    public String createCompany(@Valid CompanyRequest item, BindingResult result, Model model) {
        if (result.hasErrors()) { model.addAttribute("cities", referenceService.getCities()); return "company-form"; }
        referenceService.saveCompany(null, item); return "redirect:/companies";
    }

    @GetMapping("/companies/{id}/edit")
    @PreAuthorize("hasRole('ADMIN')")
    public String editCompany(@PathVariable Long id, Model model) {
        model.addAttribute("item", referenceService.getCompanyRequest(id)); model.addAttribute("editId", id);
        model.addAttribute("cities", referenceService.getCities()); return "company-form";
    }

    @PostMapping("/companies/{id}/edit")
    @PreAuthorize("hasRole('ADMIN')")
    public String updateCompany(@PathVariable Long id, @Valid CompanyRequest item, BindingResult result, Model model) {
        if (result.hasErrors()) { model.addAttribute("editId", id); model.addAttribute("cities", referenceService.getCities()); return "company-form"; }
        referenceService.saveCompany(id, item); return "redirect:/companies";
    }

    @PostMapping("/companies/{id}/delete")
    @PreAuthorize("hasRole('ADMIN')")
    public String deleteCompany(@PathVariable Long id) { referenceService.deleteCompany(id); return "redirect:/companies"; }

    @GetMapping("/directions")
    @PreAuthorize("hasAnyRole('APPLICANT', 'EMPLOYER', 'ADMIN')")
    public String directions(Model model) {
        model.addAttribute("directions", referenceService.getDirections());
        return "directions";
    }

    @GetMapping("/directions/new")
    @PreAuthorize("hasRole('ADMIN')")
    public String newDirection(Model model) { model.addAttribute("item", new NamedEntityRequest()); return "direction-form"; }

    @PostMapping("/directions/new")
    @PreAuthorize("hasRole('ADMIN')")
    public String createDirection(@Valid NamedEntityRequest item, BindingResult result) {
        if (result.hasErrors()) return "direction-form";
        referenceService.saveDirection(null, item); return "redirect:/directions";
    }

    @GetMapping("/directions/{id}/edit")
    @PreAuthorize("hasRole('ADMIN')")
    public String editDirection(@PathVariable Long id, Model model) {
        model.addAttribute("item", referenceService.getDirectionRequest(id)); model.addAttribute("editId", id); return "direction-form";
    }

    @PostMapping("/directions/{id}/edit")
    @PreAuthorize("hasRole('ADMIN')")
    public String updateDirection(@PathVariable Long id, @Valid NamedEntityRequest item, BindingResult result, Model model) {
        if (result.hasErrors()) { model.addAttribute("editId", id); return "direction-form"; }
        referenceService.saveDirection(id, item); return "redirect:/directions";
    }

    @PostMapping("/directions/{id}/delete")
    @PreAuthorize("hasRole('ADMIN')")
    public String deleteDirection(@PathVariable Long id) { referenceService.deleteDirection(id); return "redirect:/directions"; }

    @GetMapping("/roles")
    @PreAuthorize("hasRole('ADMIN')")
    public String roles(Model model) {
        model.addAttribute("roles", referenceService.getRoles());
        return "roles";
    }

    @GetMapping("/roles/new")
    @PreAuthorize("hasRole('ADMIN')")
    public String newRole(Model model) { model.addAttribute("item", new NamedEntityRequest()); return "role-form"; }

    @PostMapping("/roles/new")
    @PreAuthorize("hasRole('ADMIN')")
    public String createRole(@Valid NamedEntityRequest item, BindingResult result) {
        if (result.hasErrors()) return "role-form";
        referenceService.saveRole(null, item); return "redirect:/roles";
    }

    @GetMapping("/roles/{id}/edit")
    @PreAuthorize("hasRole('ADMIN')")
    public String editRole(@PathVariable Long id, Model model) {
        model.addAttribute("item", referenceService.getRoleRequest(id)); model.addAttribute("editId", id); return "role-form";
    }

    @PostMapping("/roles/{id}/edit")
    @PreAuthorize("hasRole('ADMIN')")
    public String updateRole(@PathVariable Long id, @Valid NamedEntityRequest item, BindingResult result, Model model) {
        if (result.hasErrors()) { model.addAttribute("editId", id); return "role-form"; }
        referenceService.saveRole(id, item); return "redirect:/roles";
    }

    @PostMapping("/roles/{id}/delete")
    @PreAuthorize("hasRole('ADMIN')")
    public String deleteRole(@PathVariable Long id) { referenceService.deleteRole(id); return "redirect:/roles"; }

    @GetMapping("/applications/new")
    @PreAuthorize("hasRole('ADMIN')")
    public String newApplication(Model model) {
        model.addAttribute("item", new ApplicationAdminRequest()); addApplicationReferences(model); return "application-form";
    }

    @PostMapping("/applications/admin-new")
    @PreAuthorize("hasRole('ADMIN')")
    public String createApplicationAdmin(@Valid ApplicationAdminRequest item, BindingResult result, Model model) {
        if (result.hasErrors()) { addApplicationReferences(model); return "application-form"; }
        applicationService.saveAdmin(null, item); return "redirect:/applications";
    }

    @GetMapping("/applications/{id}/edit")
    @PreAuthorize("hasRole('ADMIN')")
    public String editApplication(@PathVariable Long id, Model model) {
        model.addAttribute("item", applicationService.getAdminRequest(id)); model.addAttribute("editId", id);
        addApplicationReferences(model); return "application-form";
    }

    @PostMapping("/applications/{id}/edit")
    @PreAuthorize("hasRole('ADMIN')")
    public String updateApplication(@PathVariable Long id, @Valid ApplicationAdminRequest item,
                                    BindingResult result, Model model) {
        if (result.hasErrors()) { model.addAttribute("editId", id); addApplicationReferences(model); return "application-form"; }
        applicationService.saveAdmin(id, item); return "redirect:/applications";
    }

    @GetMapping("/favorites/new")
    @PreAuthorize("hasRole('ADMIN')")
    public String newFavorite(Model model) {
        model.addAttribute("item", new FavoriteRequest()); addFavoriteReferences(model); return "favorite-form";
    }

    @PostMapping("/favorites/admin-new")
    @PreAuthorize("hasRole('ADMIN')")
    public String createFavoriteAdmin(@Valid FavoriteRequest item, BindingResult result, Model model) {
        if (result.hasErrors()) { addFavoriteReferences(model); return "favorite-form"; }
        favoriteService.add(item); return "redirect:/favorites";
    }

    @GetMapping("/favorites/{id}/edit")
    @PreAuthorize("hasRole('ADMIN')")
    public String editFavorite(@PathVariable Long id, Model model) {
        model.addAttribute("item", favoriteService.getRequest(id)); model.addAttribute("editId", id);
        addFavoriteReferences(model); return "favorite-form";
    }

    @PostMapping("/favorites/{id}/edit")
    @PreAuthorize("hasRole('ADMIN')")
    public String updateFavorite(@PathVariable Long id, @Valid FavoriteRequest item,
                                 BindingResult result, Model model) {
        if (result.hasErrors()) { model.addAttribute("editId", id); addFavoriteReferences(model); return "favorite-form"; }
        favoriteService.update(id, item); return "redirect:/favorites";
    }

    private void addInternshipReferences(Model model) {
        model.addAttribute("cities", referenceService.getCities());
        model.addAttribute("companies", referenceService.getCompanies());
        model.addAttribute("directions", referenceService.getDirections());
    }

    private void addUserReferences(Model model) {
        model.addAttribute("roles", referenceService.getRoles());
        model.addAttribute("companies", referenceService.getCompanies());
    }

    private void addApplicationReferences(Model model) {
        model.addAttribute("users", userService.getAll());
        model.addAttribute("internships", internshipService.getAll());
    }

    private void addFavoriteReferences(Model model) { addApplicationReferences(model); }

    private boolean isAdminOrEmployer(Authentication authentication) {
        return authentication.getAuthorities().stream()
                .anyMatch(authority -> authority.getAuthority().equals("ROLE_ADMIN")
                        || authority.getAuthority().equals("ROLE_EMPLOYER"));
    }

    private boolean isAdministrator(Authentication authentication) {
        return authentication.getAuthorities().stream()
                .anyMatch(authority -> authority.getAuthority().equals("ROLE_ADMIN"));
    }
}
