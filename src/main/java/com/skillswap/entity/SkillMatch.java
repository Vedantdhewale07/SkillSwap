package com.skillswap.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name="skill_matches", uniqueConstraints=@UniqueConstraint(columnNames={"user_low_id","user_high_id"}))
public class SkillMatch {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
    @ManyToOne(optional=false) @JoinColumn(name="user_low_id") private AppUser userLow;
    @ManyToOne(optional=false) @JoinColumn(name="user_high_id") private AppUser userHigh;
    private String status = "MATCHED";
    private LocalDateTime createdAt = LocalDateTime.now();
    public Long getId(){return id;} public void setId(Long v){id=v;}
    public AppUser getUserLow(){return userLow;} public void setUserLow(AppUser v){userLow=v;}
    public AppUser getUserHigh(){return userHigh;} public void setUserHigh(AppUser v){userHigh=v;}
    public String getStatus(){return status;} public void setStatus(String v){status=v;}
    public LocalDateTime getCreatedAt(){return createdAt;}
    public AppUser other(AppUser me){return userLow.getId().equals(me.getId())?userHigh:userLow;}
}
