package com.ecohabit.service;

import com.ecohabit.entity.Friendship;
import com.ecohabit.entity.FriendshipStatus;
import com.ecohabit.entity.User;
import com.ecohabit.repository.FriendshipRepository;
import com.ecohabit.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
public class FriendshipService {

    @Autowired
    private FriendshipRepository friendshipRepository;

    @Autowired
    private UserRepository userRepository;

    /**
     * Envía una solicitud de amistad a otro usuario por su username.
     */
    @Transactional
    public void sendFriendRequest(User requester, String receiverUsername) throws Exception {
        
        if (requester.getUsername().equals(receiverUsername)) {
            throw new Exception("No puedes enviarte una solicitud a ti mismo.");
        }

        User receiver = userRepository.findByUsername(receiverUsername)
                .orElseThrow(() -> new UsernameNotFoundException("Usuario no encontrado."));

        // Verificar si ya son amigos o hay solicitud pendiente
        Optional<Friendship> existing = friendshipRepository.findFriendshipBetween(requester, receiver);
        if (existing.isPresent()) {
            throw new Exception("Ya existe una relación o solicitud con este usuario.");
        }

        Friendship friendship = new Friendship();
        friendship.setRequester(requester);
        friendship.setReceiver(receiver);
        friendship.setStatus(FriendshipStatus.PENDING); // Estado inicial

        friendshipRepository.save(friendship);
    }

    /**
     * Acepta una solicitud de amistad.
     */
    @Transactional
    public void acceptFriendRequest(Long friendshipId, User currentUser) throws Exception {
        Friendship friendship = friendshipRepository.findById(friendshipId)
                .orElseThrow(() -> new Exception("Solicitud no encontrada."));

        // Seguridad: Solo el receptor puede aceptar
        if (!friendship.getReceiver().getId().equals(currentUser.getId())) {
            throw new Exception("No tienes permiso para aceptar esta solicitud.");
        }

        friendship.setStatus(FriendshipStatus.ACCEPTED);
        friendshipRepository.save(friendship);
    }

    /**
     * Obtiene las solicitudes pendientes para el usuario actual.
     */
    public List<Friendship> getPendingRequests(User user) {
        return friendshipRepository.findByReceiverAndStatus(user, FriendshipStatus.PENDING);
    }
    
    /**
     * Obtiene la lista de amigos.
     */
    public List<Friendship> getFriends(User user) {
        return friendshipRepository.findAllAcceptedFriendships(user);
    }
}