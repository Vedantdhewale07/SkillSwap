package com.skillswap.service;

import com.skillswap.repository.SessionBookingRepository;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import java.time.LocalDateTime;

@Component
public class ReminderScheduler {
    private final SessionBookingRepository bookings; private final EmailService email;
    public ReminderScheduler(SessionBookingRepository bookings,EmailService email){this.bookings=bookings;this.email=email;}
    @Scheduled(fixedDelay=60000)
    public void sendReminders(){
        LocalDateTime now=LocalDateTime.now();
        var due=bookings.findByStatusAndStartTimeBetweenAndLearnerReminderSentFalse("ACCEPTED",now.plusHours(23),now.plusHours(25));
        for(var b:due){
            String body="Reminder: your SkillSwap session for "+b.getSkill().getName()+" is scheduled for "+b.getStartTime()+".";
            try{
                email.send(b.getLearner().getEmail(),"SkillSwap session reminder",body);
                email.send(b.getMentor().getEmail(),"SkillSwap session reminder",body);
                b.setLearnerReminderSent(true); b.setMentorReminderSent(true); bookings.save(b);
            }catch(Exception ex){System.err.println("Reminder email failed: "+ex.getMessage());}
        }
    }
}
