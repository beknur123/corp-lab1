package config;

import client.DownstreamClient;
import domain.DuplicateTicket;
import domain.TicketNotFound;
import dto.TicketResponse;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import persistence.TicketJdbc;

import java.util.UUID;

@Service
public class OrderService {
    private final TicketJdbc tickets;
    private final DownstreamClient downstreamClient;

    public OrderService(TicketJdbc tickets, DownstreamClient downstreamClient) {
        this.tickets = tickets;
        this.downstreamClient = downstreamClient;
    }

    @Transactional
    public void insertTwice(String key) {
        tickets.insert(UUID.randomUUID(), key, "OPEN", "Initial title");
        try {
            tickets.insert(UUID.randomUUID(), key, "OPEN", "Duplicate title");
        } catch (DataIntegrityViolationException ex) {
            throw new DuplicateTicket(key);
        }
    }

    @Transactional
    public void register(UUID id, String key, String title) {
        try {
            tickets.insert(id, key, "OPEN", title);
        } catch (DataIntegrityViolationException ex) {
            throw new DuplicateTicket(key);
        }
    }

    @Transactional(readOnly = true)
    public TicketResponse getById(UUID id) {
        return tickets.findById(id)
                .orElseThrow(() -> new TicketNotFound(id.toString()));
    }

    @Transactional
    public TicketResponse close(UUID id) {
        TicketResponse existing = getById(id);
        downstreamClient.notifyOrderClosed(id);
        tickets.updateStatus(id, "CLOSED");
        return new TicketResponse(existing.id(), existing.businessKey(), "CLOSED", existing.title());
    }
}