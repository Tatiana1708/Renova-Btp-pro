package com.renova.gestion.user;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Long> {

    Optional<User> findByEmailIgnoreCase(String email);

    boolean existsByEmailIgnoreCase(String email);

    boolean existsByEmailIgnoreCaseAndIdNot(String email, Long id);

    @Query("""
            select u from User u
            where (:recherche = '' or lower(u.nom) like :motif or lower(u.email) like :motif)
            order by u.nom asc
            """)
    Page<User> search(@Param("recherche") String recherche,
                      @Param("motif") String motif,
                      Pageable pageable);
}
