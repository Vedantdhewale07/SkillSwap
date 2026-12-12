package com.skillswap.entity;

import jakarta.persistence.*;

@Entity
@Table(name="user_skills", uniqueConstraints=@UniqueConstraint(columnNames={"user_id","skill_id","type"}))
public class UserSkill {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
    @ManyToOne(optional=false) private AppUser user;
    @ManyToOne(optional=false) private Skill skill;
    @Column(nullable=false) private String type; // OFFER or LEARN
    private String level = "Intermediate";
    public Long getId(){return id;} public void setId(Long v){id=v;}
    public AppUser getUser(){return user;} public void setUser(AppUser v){user=v;}
    public Skill getSkill(){return skill;} public void setSkill(Skill v){skill=v;}
    public String getType(){return type;} public void setType(String v){type=v;}
    public String getLevel(){return level;} public void setLevel(String v){level=v;}
}
