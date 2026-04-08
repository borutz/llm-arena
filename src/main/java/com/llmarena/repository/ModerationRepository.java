package com.llmarena.repository;

import com.llmarena.entity.ModerationItem;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.UUID;

@Repository
public interface ModerationRepository extends JpaRepository<ModerationItem, UUID> {
    List<ModerationItem> findByStatusOrderByReportedAtDesc(ModerationItem.ModerationStatus status);
    List<ModerationItem> findByItemTypeAndItemId(ModerationItem.ItemType type, UUID itemId);
}
