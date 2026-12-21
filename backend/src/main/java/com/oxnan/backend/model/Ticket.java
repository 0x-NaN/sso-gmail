package com.oxnan.backend.model;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.LocalDate;

@Document(collection = "tickets")
public class Ticket
{
    @Id
    private String id;

    @Indexed(unique = true)
    private String storyId;

    private String description;

    private LocalDate startDate;

    private LocalDate endDate;

    private String assignee;

    private Role currentStage;

    public Ticket()
    {
        this.currentStage = Role.PM;
    }

    public Ticket(
            String storyId,
            String description,
            LocalDate startDate,
            LocalDate endDate,
            String assignee,
            Role currentStage)
    {
        this.storyId = storyId;
        this.description = description;
        this.startDate = startDate;
        this.endDate = endDate;
        this.assignee = assignee;
        this.currentStage = currentStage;
    }

    public String getId()
    {
        return id;
    }

    public void setId(String id)
    {
        this.id = id;
    }

    public String getStoryId()
    {
        return storyId;
    }

    public void setStoryId(String storyId)
    {
        this.storyId = storyId;
    }

    public String getDescription()
    {
        return description;
    }

    public void setDescription(String description)
    {
        this.description = description;
    }

    public LocalDate getStartDate()
    {
        return startDate;
    }

    public void setStartDate(LocalDate startDate)
    {
        this.startDate = startDate;
    }

    public LocalDate getEndDate()
    {
        return endDate;
    }

    public void setEndDate(LocalDate endDate)
    {
        this.endDate = endDate;
    }

    public String getAssignee()
    {
        return assignee;
    }

    public void setAssignee(String assignee)
    {
        this.assignee = assignee;
    }

    public Role getCurrentStage()
    {
        return currentStage;
    }

    public void setCurrentStage(Role currentStage)
    {
        this.currentStage = currentStage;
    }
}
