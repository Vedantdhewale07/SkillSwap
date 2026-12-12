package com.skillswap.repository;
import com.skillswap.entity.SkillMatch;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
public interface SkillMatchRepository extends JpaRepository<SkillMatch,Long> {
 List<SkillMatch> findByUserLowIdOrUserHighId(Long lowId,Long highId);
 boolean existsByUserLowIdAndUserHighId(Long lowId,Long highId);
}
