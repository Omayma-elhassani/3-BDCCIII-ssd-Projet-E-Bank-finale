package net.elhassani.notification;

import jakarta.persistence.*;

import java.time.Instant;

@Entity
public class Notification {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** La contrainte unique garantit une seule notification par événement. */
    @Column(nullable = false, unique = true, updatable = false)
    private String eventId;

    @Column(nullable = false)
    private String clientId;

    @Column(nullable = false)
    private String reference;

    @Column(nullable = false, length = 500)
    private String message;

    @Column(nullable = false)
    private Instant dateCreation;

    protected Notification() { }

    public Notification(String eventId, String clientId, String reference, String message, Instant dateCreation) {
        this.eventId = eventId;
        this.clientId = clientId;
        this.reference = reference;
        this.message = message;
        this.dateCreation = dateCreation;
    }

    public Long getId() { return id; }
    public String getReference() { return reference; }
    public String getMessage() { return message; }
    public Instant getDateCreation() { return dateCreation; }
}
