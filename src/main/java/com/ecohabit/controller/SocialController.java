package com.ecohabit.controller;

import com.ecohabit.entity.Friendship;
import com.ecohabit.entity.User;
import com.ecohabit.repository.UserRepository;
import com.ecohabit.service.FriendshipService;
import com.ecohabit.service.HabitService; // Reutilizamos para obtener el usuario actual
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;

@Controller
public class SocialController {

    @Autowired
    private FriendshipService friendshipService;

    @Autowired
    private HabitService habitService; // Para obtener el usuario logueado

    @Autowired
    private UserRepository userRepository;

    /**
     * Página principal social: Muestra amigos y solicitudes pendientes.
     */
    @GetMapping("/social")
    public String showSocialPage(
            @AuthenticationPrincipal UserDetails userDetails, 
            Model model,
            @RequestParam(required = false) String query) { // Para la búsqueda
        
        User currentUser = habitService.getUserFromPrincipal(userDetails);
        
        // 1. Cargar solicitudes pendientes (RF-073)
        List<Friendship> pendingRequests = friendshipService.getPendingRequests(currentUser);
        model.addAttribute("requests", pendingRequests);
        
        // 2. Cargar lista de amigos
        List<Friendship> friends = friendshipService.getFriends(currentUser);
        model.addAttribute("friends", friends);
        
        // 3. Si hay búsqueda, cargar resultados (RF-074)
        if (query != null && !query.isBlank()) {
            List<User> searchResults = userRepository.findByUsernameContainingIgnoreCase(query);
            // Removemos al propio usuario de los resultados
            searchResults.removeIf(u -> u.getId().equals(currentUser.getId()));
            model.addAttribute("searchResults", searchResults);
            model.addAttribute("query", query);
        }

        model.addAttribute("currentUser", currentUser);
        return "social"; // -> templates/social.html
    }

    /**
     * Enviar solicitud de amistad (RF-073)
     */
    @PostMapping("/social/add/{username}")
    public String sendRequest(
            @PathVariable("username") String username,
            @AuthenticationPrincipal UserDetails userDetails,
            RedirectAttributes redirectAttributes) {
        
        User currentUser = habitService.getUserFromPrincipal(userDetails);
        
        try {
            friendshipService.sendFriendRequest(currentUser, username);
            redirectAttributes.addFlashAttribute("successMessage", "Solicitud enviada a " + username);
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", "Error: " + e.getMessage());
        }
        
        return "redirect:/social";
    }

    /**
     * Aceptar solicitud de amistad
     */
    @PostMapping("/social/accept/{id}")
    public String acceptRequest(
            @PathVariable("id") Long friendshipId,
            @AuthenticationPrincipal UserDetails userDetails,
            RedirectAttributes redirectAttributes) {
        
        User currentUser = habitService.getUserFromPrincipal(userDetails);
        
        try {
            friendshipService.acceptFriendRequest(friendshipId, currentUser);
            redirectAttributes.addFlashAttribute("successMessage", "¡Ahora sois amigos!");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", "Error: " + e.getMessage());
        }
        
        return "redirect:/social";
    }
}