package com.oxnan.backend.ctrl;

import com.oxnan.backend.job.EtaReminderJob;
import com.oxnan.backend.model.Role;
import com.oxnan.backend.model.Ticket;
import com.oxnan.backend.model.User;
import com.oxnan.backend.repo.TicketRepo;
import com.oxnan.backend.repo.UserRepo;
import org.bson.Document;
import org.springframework.data.mongodb.core.FindAndModifyOptions;
import org.springframework.data.mongodb.core.MongoOperations;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.data.mongodb.core.query.Update;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/api/tickets")
public class TicketCtrl
{
    private final TicketRepo ticketRepo;
    private final UserRepo userRepo;
    private final MongoOperations mongoOps;
    private final EtaReminderJob etaReminderJob;

    public TicketCtrl(
            TicketRepo ticketRepo,
            UserRepo userRepo,
            MongoOperations mongoOps,
            EtaReminderJob etaReminderJob)
    {
        this.ticketRepo = ticketRepo;
        this.userRepo = userRepo;
        this.mongoOps = mongoOps;
        this.etaReminderJob = etaReminderJob;
    }

    @PostMapping
    @PreAuthorize("hasRole('PM')")
    public ResponseEntity<?> createTicket(@RequestBody Ticket request)
    {
        if (request == null
                || isBlank(request.getDescription())
                || request.getStartDate() == null
                || request.getEndDate() == null
                || request.getEta() == null
                || isBlank(request.getAssignee()))
        {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(Map.of("error", "description, startDate, endDate, eta, and assignee are required"));
        }

        String assigneeEmail = request.getAssignee().trim();
        if (userRepo.findByEmail(assigneeEmail).isEmpty())
        {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(Map.of("error", "Assignee must be an existing registered user email"));
        }

        String storyId = nextStoryId();
        Ticket ticket = new Ticket(
                storyId,
                request.getDescription().trim(),
                request.getStartDate(),
                request.getEndDate(),
                request.getEta(),
                assigneeEmail,
                Role.PM
        );

        Ticket saved = ticketRepo.save(ticket);
        return ResponseEntity.status(HttpStatus.CREATED).body(saved);
    }

    @GetMapping
    public List<Ticket> listTickets()
    {
        return ticketRepo.findAll();
    }

    @GetMapping("/users")
    public List<Map<String, String>> listUsers()
    {
        List<User> users = userRepo.findAll();
        List<Map<String, String>> result = new ArrayList<>();

        for (User user : users)
        {
            Map<String, String> entry = new HashMap<>();
            entry.put("email", user.getEmail());
            entry.put("name", user.getName());
            entry.put("role", user.getRole() != null ? user.getRole().name() : "");
            result.add(entry);
        }
        return result;
    }

    @PostMapping("/reminders/run")
    @PreAuthorize("hasRole('PM')")
    public ResponseEntity<?> runReminders()
    {
        int sent = etaReminderJob.runReminders();
        return ResponseEntity.ok(Map.of("sent", sent));
    }

    @PatchMapping("/{storyId}/advance")
    public ResponseEntity<?> advanceTicket(@PathVariable String storyId, Authentication auth)
    {
        Optional<Ticket> found = ticketRepo.findByStoryId(storyId);
        if (found.isEmpty())
        {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of("error", "Ticket not found"));
        }

        Ticket ticket = found.get();
        Role userRole = extractRole(auth);
        if (userRole == null || userRole != ticket.getCurrentStage())
        {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body(Map.of("error", "Only " + ticket.getCurrentStage() + " can advance this ticket"));
        }

        if (ticket.getCurrentStage() == Role.RELEASE_MANAGER)
        {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(Map.of("error", "Ticket is already at RELEASE_MANAGER"));
        }

        Role nextStage = getNextStage(ticket.getCurrentStage());
        ticket.setCurrentStage(nextStage);
        Ticket updated = ticketRepo.save(ticket);
        return ResponseEntity.ok(updated);
    }

    private String nextStoryId()
    {
        Query query = Query.query(Criteria.where("_id").is("ticket_story_id"));
        Update update = new Update().inc("seq", 1);
        FindAndModifyOptions options = FindAndModifyOptions.options().returnNew(true).upsert(true);
        Document counter = mongoOps.findAndModify(query, update, options, Document.class, "counters");

        long seq = 1;
        if (counter != null && counter.get("seq") instanceof Number number)
        {
            seq = number.longValue();
        }
        return String.format("STORY-%03d", seq);
    }

    private boolean isBlank(String value)
    {
        return value == null || value.trim().isEmpty();
    }

    private Role extractRole(Authentication auth)
    {
        if (auth == null || auth.getAuthorities() == null)
        {
            return null;
        }

        for (GrantedAuthority authority : auth.getAuthorities())
        {
            String name = authority.getAuthority();
            if (name != null && name.startsWith("ROLE_"))
            {
                try
                {
                    return Role.valueOf(name.substring(5));
                }
                catch (IllegalArgumentException ex)
                {
                    return null;
                }
            }
        }
        return null;
    }

    private Role getNextStage(Role current)
    {
        switch (current)
        {
            case PM:
                return Role.ARCHITECT;
            case ARCHITECT:
                return Role.DEV;
            case DEV:
                return Role.TESTER;
            case TESTER:
                return Role.RELEASE_MANAGER;
            default:
                return current;
        }
    }
}
