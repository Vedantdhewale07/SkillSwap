package com.skillswap.repository;
import com.skillswap.entity.*;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
public interface UserSkillRepository extends JpaRepository<UserSkill,Long> {
 List<UserSkill> findByUserId(Long userId);
 List<UserSkill> findByUserIdAndType(Long userId,String type);
 List<UserSkill> findByType(String type);
 boolean existsByUserIdAndSkillIdAndType(Long userId,Long skillId,String type);
}
