package com.cabinet.dao.interfaces;

import com.cabinet.model.Utilisateur;
import java.util.List;
import java.util.Optional;

public interface UtilisateurDAO {
    List<Utilisateur> findAll();
    boolean create(Utilisateur user);
    Optional<Utilisateur> findById(Long id);
    Optional<Utilisateur> findByLogin(String login);
    boolean update(Utilisateur user);
    boolean delete(Long id);
}