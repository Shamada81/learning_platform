package org.education.platform.domain.repository;

import org.education.platform.domain.entity.User;
import org.education.platform.domain.enumtype.UserRole;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Long> {

    Optional<User> findByEmail(String email);

    List<User> findByRole(UserRole role);

    @EntityGraph(attributePaths = {"profile"})
    Optional<User> findWithProfileById(Long id);
}


