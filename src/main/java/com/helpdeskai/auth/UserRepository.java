package com.helpdeskai.auth;

import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

/** Persistence access for {@link User} records. */
public interface UserRepository extends JpaRepository<User, Long> {

	Optional<User> findByEmail(String email);
}
