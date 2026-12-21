package com.oxnan.backend.ctrl;

import com.oxnan.backend.model.Role;
import com.oxnan.backend.model.Ticket;
import com.oxnan.backend.repo.TicketRepo;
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

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

@RestController
@RequestMapping("/api/tickets")
public class TicketCtrl
{
    private final TicketRepo ticketRepo;

    public TicketCtrl(TicketRepo ticketRepo)
    {
        this.ticketRepo = ticketRepo;
    }

    @PostMapping
    @PreAuthorize("hasRole('PM')")
    public ResponseEntity<?> createTicket(@RequestBody Ticket request)
    {
        if (request == null
                || isBlank(request.getDescription())
                || request.getStartDate() == null
                || request.getEndDate() == null
                || isBlank(request.getAssignee()))
        {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(Map.of("error", "description, startDate, endDate, and assignee are required"));
        }

        String storyId = generateUniqueStoryId();
        Ticket ticket = new Ticket(
                storyId,
                request.getDescription().trim(),
                request.getStartDate(),
                request.getEndDate(),
                request.getAssignee().trim(),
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

    private String generateUniqueStoryId()
    {
        String storyId = "STORY-" + UUID.randomUUID().toString().substring(0, 6).toUpperCase();
        while (ticketRepo.findByStoryId(storyId).isPresent())
        {
            storyId = "STORY-" + UUID.randomUUID().toString().substring(0, 6).toUpperCase();
        }
        return storyId;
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
