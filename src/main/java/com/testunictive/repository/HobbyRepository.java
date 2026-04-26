package com.testunictive.repository;

import com.testunictive.entity.Hobby;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface HobbyRepository extends JpaRepository<Hobby, Long> {

    List<Hobby> findByUserId(Long userId);

    Optional<Hobby> findByIdAndUserId(Long id, Long userId);
}
