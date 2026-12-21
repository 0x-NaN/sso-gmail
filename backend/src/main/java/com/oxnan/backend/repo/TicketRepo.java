package com.oxnan.backend.repo;

import com.oxnan.backend.model.Ticket;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.Optional;

public interface TicketRepo extends MongoRepository<Ticket, String>
{
    Optional<Ticket> findByStoryId(String storyId);
}
