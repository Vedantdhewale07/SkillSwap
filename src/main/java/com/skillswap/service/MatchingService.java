package com.skillswap.service;

import com.skillswap.entity.*;
import com.skillswap.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.*;

@Service
public class MatchingService {
    private final UserSkillRepository userSkills;
    private final AppUserRepository users;
    private final SkillMatchRepository matches;
    public MatchingService(UserSkillRepository userSkills,AppUserRepository users,SkillMatchRepository matches){
        this.userSkills=userSkills;this.users=users;this.matches=matches;
    }
    @Transactional
    public void refreshFor(Long userId){
        AppUser me=users.findById(userId).orElseThrow();
        Set<Long> offers=ids(userSkills.findByUserIdAndType(userId,"OFFER"));
        Set<Long> wants=ids(userSkills.findByUserIdAndType(userId,"LEARN"));
        for(AppUser other:users.findAll()){
            if(other.getId().equals(userId) || other.getRole().equals("ADMIN")) continue;
            Set<Long> otherOffers=ids(userSkills.findByUserIdAndType(other.getId(),"OFFER"));
            Set<Long> otherWants=ids(userSkills.findByUserIdAndType(other.getId(),"LEARN"));
            boolean mutual=offers.stream().anyMatch(otherWants::contains)
                    && otherOffers.stream().anyMatch(wants::contains);
            if(mutual){
                long low=Math.min(userId,other.getId()), high=Math.max(userId,other.getId());
                if(!matches.existsByUserLowIdAndUserHighId(low,high)){
                    SkillMatch m=new SkillMatch();
                    m.setUserLow(users.findById(low).orElseThrow());
                    m.setUserHigh(users.findById(high).orElseThrow());
                    matches.save(m);
                }
            }
        }
    }
    private Set<Long> ids(List<UserSkill> list){
        Set<Long> result=new HashSet<>(); for(UserSkill us:list) result.add(us.getSkill().getId()); return result;
    }
    public List<SkillMatch> forUser(Long id){return matches.findByUserLowIdOrUserHighId(id,id);}
}
