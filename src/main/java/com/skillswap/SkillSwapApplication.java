package com.skillswap;

import com.skillswap.entity.AppUser;
import com.skillswap.entity.Skill;
import com.skillswap.repository.AppUserRepository;
import com.skillswap.repository.SkillRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.security.crypto.password.PasswordEncoder;

@SpringBootApplication
@EnableScheduling
public class SkillSwapApplication {
    public static void main(String[] args) { SpringApplication.run(SkillSwapApplication.class, args); }

    @Bean
    CommandLineRunner seed(AppUserRepository users, SkillRepository skills, PasswordEncoder encoder) {
        return args -> {
            if (!users.existsByEmail("admin@skillswap.local")) {
                AppUser admin = new AppUser();
                admin.setFullName("SkillSwap Admin");
                admin.setEmail("admin@skillswap.local");
                admin.setPassword(encoder.encode("Admin@123"));
                admin.setRole("ADMIN");
                admin.setBio("Platform administrator");
                users.save(admin);
            }
            String[] names = {"Java", "Python", "Web Development", "UI/UX Design", "Data Science",
                    "Photography", "Public Speaking", "Digital Marketing", "Excel", "Graphic Design"};
            for (String name : names) if (!skills.existsByNameIgnoreCase(name)) {
                Skill s = new Skill(); s.setName(name); s.setCategory("General"); skills.save(s);
            }
        };
    }
}
