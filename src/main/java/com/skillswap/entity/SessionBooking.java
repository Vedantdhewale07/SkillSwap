package com.skillswap.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name="session_bookings")
public class SessionBooking {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
    @ManyToOne(optional=false) private AppUser learner;
    @ManyToOne(optional=false) private AppUser mentor;
    @ManyToOne(optional=false) private Skill skill;
    @Column(nullable=false) private LocalDateTime startTime;
    private Integer durationMinutes = 60;
    private String topic;
    private String status = "PENDING";
    private boolean learnerReminderSent;
    private boolean mentorReminderSent;
    private LocalDateTime createdAt = LocalDateTime.now();
    public Long getId(){return id;} public void setId(Long v){id=v;}
    public AppUser getLearner(){return learner;} public void setLearner(AppUser v){learner=v;}
    public AppUser getMentor(){return mentor;} public void setMentor(AppUser v){mentor=v;}
    public Skill getSkill(){return skill;} public void setSkill(Skill v){skill=v;}
    public LocalDateTime getStartTime(){return startTime;} public void setStartTime(LocalDateTime v){startTime=v;}
    public Integer getDurationMinutes(){return durationMinutes;} public void setDurationMinutes(Integer v){durationMinutes=v;}
    public String getTopic(){return topic;} public void setTopic(String v){topic=v;}
    public String getStatus(){return status;} public void setStatus(String v){status=v;}
    public boolean isLearnerReminderSent(){return learnerReminderSent;} public void setLearnerReminderSent(boolean v){learnerReminderSent=v;}
    public boolean isMentorReminderSent(){return mentorReminderSent;} public void setMentorReminderSent(boolean v){mentorReminderSent=v;}
}
