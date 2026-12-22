package com.oxnan.backend.job;

import com.oxnan.backend.model.Role;
import com.oxnan.backend.model.Ticket;
import com.oxnan.backend.repo.TicketRepo;
import com.oxnan.backend.service.GmailService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.util.List;

@Component
public class EtaReminderJob
{
    private static final Logger log = LoggerFactory.getLogger(EtaReminderJob.class);

    private final TicketRepo ticketRepo;
    private final GmailService gmailService;

    public EtaReminderJob(TicketRepo ticketRepo, GmailService gmailService)
    {
        this.ticketRepo = ticketRepo;
        this.gmailService = gmailService;
    }

    @Scheduled(cron = "0 0 9 * * *")
    public void scheduledRun()
    {
        int sent = runReminders();
        log.info("Daily ETA reminder job finished; sent {} email(s).", sent);
    }

    public int runReminders()
    {
        LocalDate targetDate = LocalDate.now().plusDays(7);
        List<Ticket> tickets = ticketRepo.findAll();
        int sent = 0;

        for (Ticket ticket : tickets)
        {
            if (ticket.getCurrentStage() == Role.RELEASE_MANAGER)
            {
                continue;
            }
            if (ticket.getEta() == null || !ticket.getEta().equals(targetDate))
            {
                continue;
            }

            String subject = "Task Reminder: " + ticket.getStoryId();
            String body = "Task pending for " + ticket.getStoryId()
                    + " and date of completion is " + ticket.getEta();

            if (gmailService.sendPlainTextEmail(ticket.getAssignee(), subject, body))
            {
                sent++;
            }
        }
        return sent;
    }
}
