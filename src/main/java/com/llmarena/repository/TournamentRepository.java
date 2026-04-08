package com.llmarena.repository;

import com.llmarena.entity.Tournament;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.UUID;

@Repository
public interface TournamentRepository extends JpaRepository<Tournament, UUID> {
    List<Tournament> findByStatus(Tournament.TournamentStatus status);
    List<Tournament> findAllByOrderByStartDateDesc();
}
