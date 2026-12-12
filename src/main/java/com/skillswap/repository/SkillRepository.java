package com.skillswap.repository;
import com.skillswap.entity.Skill;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;
public interface SkillRepository extends JpaRepository<Skill,Long> {
 boolean existsByNameIgnoreCase(String name);
 Optional<Skill> findByNameIgnoreCase(String name);
}
