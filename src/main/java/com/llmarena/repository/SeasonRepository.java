package com.llmarena.repository;

import com.llmarena.entity.Season;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.UUID;

@Repository
public interface SeasonRepository extends JpaRepository<Season, UUID> {
    List<Season> findByStatus(Season.SeasonStatus status);
    Season findFirstByStatusOrderByStartDateDesc(Season.SeasonStatus status);
    List<Season> findAllByOrderByStartDateDesc();
}
