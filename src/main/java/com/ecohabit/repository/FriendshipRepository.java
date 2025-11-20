package com.ecohabit.repository;

import com.ecohabit.entity.Friendship;
import com.ecohabit.entity.FriendshipStatus;
import com.ecohabit.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface FriendshipRepository extends JpaRepository<Friendship, Long> {

    // Verificar si ya existe una relación entre dos usuarios (en cualquier dirección)
    @Query("SELECT f FROM Friendship f WHERE " +
           "(f.requester = :user1 AND f.receiver = :user2) OR " +
           "(f.requester = :user2 AND f.receiver = :user1)")
    Optional<Friendship> findFriendshipBetween(@Param("user1") User user1, @Param("user2") User user2);

    // Encontrar solicitudes pendientes recibidas por un usuario (RF-073)
    List<Friendship> findByReceiverAndStatus(User receiver, FriendshipStatus status);

    // Encontrar todos los amigos aceptados de un usuario
    // Esta query es un poco compleja porque el usuario puede ser requester O receiver
    @Query("SELECT f FROM Friendship f WHERE " +
           "(f.requester = :user OR f.receiver = :user) AND f.status = 'ACCEPTED'")
    List<Friendship> findAllAcceptedFriendships(@Param("user") User user);
}