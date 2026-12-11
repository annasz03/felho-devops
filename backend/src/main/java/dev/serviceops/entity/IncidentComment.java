package dev.serviceops.entity;

import jakarta.persistence.*;
import java.time.Instant;

@Entity @Table(name="incident_comments")
public class IncidentComment {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
    @ManyToOne(fetch=FetchType.LAZY) @JoinColumn(name="incident_id", nullable=false) private Incident incident;
    @ManyToOne(fetch=FetchType.LAZY) @JoinColumn(name="author_id", nullable=false) private User author;
    @Column(nullable=false) private String body;
    @Column(name="created_at", nullable=false) private Instant createdAt = Instant.now();
    public Long getId(){return id;} public void setId(Long v){id=v;}
    public Incident getIncident(){return incident;} public void setIncident(Incident v){incident=v;}
    public User getAuthor(){return author;} public void setAuthor(User v){author=v;}
    public String getBody(){return body;} public void setBody(String v){body=v;}
    public Instant getCreatedAt(){return createdAt;} public void setCreatedAt(Instant v){createdAt=v;}
}
