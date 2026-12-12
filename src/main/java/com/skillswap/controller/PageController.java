
package com.skillswap.controller;

import com.skillswap.entity.*;
import com.skillswap.repository.*;
import com.skillswap.service.EmailService;
import com.skillswap.service.MatchingService;

import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.time.LocalDateTime;

@Controller
public class PageController {

    private final AppUserRepository users;
    private final SkillRepository skills;
    private final UserSkillRepository userSkills;
    private final SkillMatchRepository matches;
    private final SessionBookingRepository bookings;
    private final PasswordEncoder encoder;
    private final MatchingService matching;
    private final EmailService emailService;

    public PageController(
            AppUserRepository users,
            SkillRepository skills,
            UserSkillRepository userSkills,
            SkillMatchRepository matches,
            SessionBookingRepository bookings,
            PasswordEncoder encoder,
            MatchingService matching,
            EmailService emailService) {

        this.users = users;
        this.skills = skills;
        this.userSkills = userSkills;
        this.matches = matches;
        this.bookings = bookings;
        this.encoder = encoder;
        this.matching = matching;
        this.emailService = emailService;
    }

    private AppUser me(Authentication auth) {
        return users.findByEmail(auth.getName()).orElseThrow();
    }

    // HOME PAGE
    @GetMapping("/")
    public String home() {
        return "index";
    }

    // LOGIN PAGE
    @GetMapping("/login")
    public String login() {
        return "login";
    }

    // REGISTER PAGE
    @GetMapping("/register")
    public String register() {
        return "register";
    }

    // USER REGISTRATION
    @PostMapping("/register")
    public String doRegister(
            @RequestParam String fullName,
            @RequestParam String email,
            @RequestParam String password,
            RedirectAttributes ra) {

        String cleanEmail = email.trim().toLowerCase();

        if (users.existsByEmail(cleanEmail)) {
            ra.addFlashAttribute(
                    "error",
                    "That email is already registered."
            );
            return "redirect:/register";
        }

        if (password.length() < 6) {
            ra.addFlashAttribute(
                    "error",
                    "Password must contain at least 6 characters."
            );
            return "redirect:/register";
        }

        AppUser user = new AppUser();

        user.setFullName(fullName.trim());
        user.setEmail(cleanEmail);
        user.setPassword(encoder.encode(password));
        user.setRole("USER");

        users.save(user);

        ra.addFlashAttribute(
                "success",
                "Account created successfully. Please log in."
        );

        return "redirect:/login";
    }

    // DASHBOARD
    @GetMapping("/dashboard")
    public String dashboard(Authentication auth, Model model) {

        AppUser user = me(auth);

        model.addAttribute("user", user);

        model.addAttribute(
                "offers",
                userSkills.findByUserIdAndType(user.getId(), "OFFER")
        );

        model.addAttribute(
                "wants",
                userSkills.findByUserIdAndType(user.getId(), "LEARN")
        );

        model.addAttribute(
                "matches",
                matching.forUser(user.getId())
        );

        model.addAttribute(
                "bookings",
                bookings.findByLearnerIdOrMentorIdOrderByStartTimeDesc(
                        user.getId(), user.getId()
                )
        );

        model.addAttribute("skills", skills.findAll());

        return user.getRole().equals("ADMIN")
                ? "admin"
                : "dashboard";
    }

    // ADD SKILL
    @PostMapping("/skills/add")
    public String addSkill(
            Authentication auth,
            @RequestParam Long skillId,
            @RequestParam String type,
            @RequestParam(defaultValue = "Intermediate") String level,
            RedirectAttributes ra) {

        AppUser user = me(auth);

        type = type.equals("OFFER") ? "OFFER" : "LEARN";

        if (!userSkills.existsByUserIdAndSkillIdAndType(
                user.getId(), skillId, type)) {

            UserSkill userSkill = new UserSkill();

            userSkill.setUser(user);
            userSkill.setSkill(
                    skills.findById(skillId).orElseThrow()
            );
            userSkill.setType(type);
            userSkill.setLevel(level);

            userSkills.save(userSkill);

            matching.refreshFor(user.getId());
        }

        ra.addFlashAttribute(
                "success",
                "Skill saved and matches refreshed."
        );

        return "redirect:/dashboard";
    }

    // REMOVE SKILL
    @PostMapping("/skills/remove/{id}")
    public String removeSkill(
            Authentication auth,
            @PathVariable Long id) {

        UserSkill userSkill = userSkills.findById(id).orElseThrow();

        if (userSkill.getUser().getId().equals(me(auth).getId())) {
            userSkills.delete(userSkill);
        }

        return "redirect:/dashboard";
    }

    // BOOK SESSION + EMAIL NOTIFICATIONS
    @PostMapping("/sessions/book")
    public String book(
            Authentication auth,
            @RequestParam Long mentorId,
            @RequestParam Long skillId,
            @RequestParam String startTime,
            @RequestParam(defaultValue = "60") Integer duration,
            @RequestParam String topic,
            RedirectAttributes ra) {

        AppUser learner = me(auth);
        AppUser mentor = users.findById(mentorId).orElseThrow();

        LocalDateTime time = LocalDateTime.parse(startTime);

        if (learner.getId().equals(mentor.getId())
                || !userSkills.existsByUserIdAndSkillIdAndType(
                mentorId, skillId, "OFFER")
                || !userSkills.existsByUserIdAndSkillIdAndType(
                learner.getId(), skillId, "LEARN")
                || !time.isAfter(LocalDateTime.now())
                || duration < 15
                || duration > 240) {

            ra.addFlashAttribute(
                    "error",
                    "Invalid booking details or skill pairing."
            );

            return "redirect:/dashboard";
        }

        SessionBooking booking = new SessionBooking();

        booking.setLearner(learner);
        booking.setMentor(mentor);
        booking.setSkill(
                skills.findById(skillId).orElseThrow()
        );
        booking.setStartTime(time);
        booking.setDurationMinutes(duration);
        booking.setTopic(topic);

        bookings.save(booking);

        String skillName = booking.getSkill().getName();

        // EMAIL TO MENTOR
        sendEmailSafely(
                mentor.getEmail(),
                "New SkillSwap Session Request",
                "Hello " + mentor.getFullName() + ",\n\n"
                        + learner.getFullName()
                        + " has requested a session for "
                        + skillName + ".\n"
                        + "Topic: " + topic + "\n"
                        + "Start Time: " + time + "\n"
                        + "Duration: " + duration + " minutes.\n\n"
                        + "Please login to SkillSwap to accept or reject this request."
        );

        // EMAIL TO LEARNER
        sendEmailSafely(
                learner.getEmail(),
                "SkillSwap Booking Confirmation",
                "Hello " + learner.getFullName() + ",\n\n"
                        + "Your session request for " + skillName
                        + " has been submitted successfully.\n"
                        + "Mentor: " + mentor.getFullName() + "\n"
                        + "Start Time: " + time + "\n"
                        + "Duration: " + duration + " minutes."
        );

        ra.addFlashAttribute(
                "success",
                "Booking request sent. Email notifications attempted."
        );

        return "redirect:/dashboard";
    }

    // ACCEPT OR REJECT BOOKING + EMAIL
    @PostMapping("/sessions/{id}/status")
    public String status(
            Authentication auth,
            @PathVariable Long id,
            @RequestParam String status,
            RedirectAttributes ra) {

        SessionBooking booking =
                bookings.findById(id).orElseThrow();

        AppUser user = me(auth);

        if (booking.getMentor().getId().equals(user.getId())
                && booking.getStatus().equals("PENDING")
                && (status.equals("ACCEPTED")
                || status.equals("REJECTED"))) {

            booking.setStatus(status);
            bookings.save(booking);

            AppUser learner = booking.getLearner();

            String skillName = booking.getSkill().getName();

            if (status.equals("ACCEPTED")) {

                sendEmailSafely(
                        learner.getEmail(),
                        "SkillSwap Session Accepted",
                        "Hello " + learner.getFullName() + ",\n\n"
                                + "Good news! Your session request has been accepted.\n"
                                + "Mentor: " + user.getFullName() + "\n"
                                + "Skill: " + skillName + "\n"
                                + "Start Time: " + booking.getStartTime()
                                + "\n\nSee you at the session!"
                );

            } else {

                sendEmailSafely(
                        learner.getEmail(),
                        "SkillSwap Session Rejected",
                        "Hello " + learner.getFullName() + ",\n\n"
                                + "Your session request was rejected by "
                                + user.getFullName() + ".\n"
                                + "Skill: " + skillName + "\n"
                                + "You can explore other available mentors on SkillSwap."
                );
            }

            ra.addFlashAttribute(
                    "success",
                    "Booking status updated successfully."
            );

        } else {
            ra.addFlashAttribute(
                    "error",
                    "Unable to update booking status."
            );
        }

        return "redirect:/dashboard";
    }

    // SAFE EMAIL SENDING
    private void sendEmailSafely(
            String to,
            String subject,
            String body) {

        try {
            emailService.send(to, subject, body);
        } catch (Exception e) {
            System.err.println(
                    "Email sending failed to " + to
                            + ": " + e.getMessage()
            );
        }
    }

    // ADMIN USERS PAGE
    @GetMapping("/admin/users")
    public String adminUsers(
            Authentication auth,
            Model model) {

        if (!me(auth).getRole().equals("ADMIN")) {
            return "redirect:/dashboard";
        }

        model.addAttribute("users", users.findAll());

        return "admin-users";
    }
}
