package com.llmarena.repository;

import com.llmarena.entity.TournamentBracket;
import com.llmarena.entity.Tournament;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.UUID;

@Repository
public interface TournamentBracketRepository extends JpaRepository<TournamentBracket, UUID> {
    List<TournamentBracket> findByTournamentOrderByRoundNumberAscMatchNumberAsc(Tournament tournament);
    List<TournamentBracket> findByTournamentIdAndRoundNumberOrderByMatchNumberAsc(UUID tournamentId, Integer roundNumber);
}
