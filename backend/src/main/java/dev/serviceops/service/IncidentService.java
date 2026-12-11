package dev.serviceops.service;

import dev.serviceops.dto.IncidentDtos.*;
import dev.serviceops.entity.*;
import dev.serviceops.exception.Exceptions.ApiException;
import dev.serviceops.integration.WebhookService;
import dev.serviceops.model.IncidentStatus;
import dev.serviceops.repository.*;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.Instant;
import java.util.List;

@Service
public class IncidentService {
    private final IncidentRepository incidents;
    private final IncidentCommentRepository comments;
    private final WebhookService webhooks;
    public IncidentService(IncidentRepository incidents,IncidentCommentRepository comments,WebhookService webhooks){
        this.incidents=incidents;this.comments=comments;this.webhooks=webhooks;
    }
    @Transactional(readOnly=true)
    public List<IncidentResponse> list(User owner){return incidents.findTop50ByServiceOwnerIdOrderByOpenedAtDesc(owner.getId()).stream().map(this::response).toList();}
    @Transactional(readOnly=true)
    public IncidentResponse get(User owner,Long id){return response(owned(owner,id));}
    @Transactional
    public IncidentResponse transition(User owner,Long id,IncidentStatus status){
        Incident i=owned(owner,id);
        if(i.getStatus()==IncidentStatus.RESOLVED || (i.getStatus()==IncidentStatus.ACKNOWLEDGED && status==IncidentStatus.OPEN))
            throw new ApiException(HttpStatus.CONFLICT,"Invalid incident status transition");
        i.setStatus(status);
        if(status==IncidentStatus.ACKNOWLEDGED) i.setAcknowledgedAt(Instant.now());
        if(status==IncidentStatus.RESOLVED){
            i.setResolvedAt(Instant.now());
            i.getService().setStatus(dev.serviceops.model.ServiceStatus.HEALTHY);
        }
        Incident saved=incidents.save(i);
        if(status==IncidentStatus.RESOLVED) webhooks.sendAsync("incident.resolved",saved);
        return response(saved);
    }
    @Transactional
    public void comment(Long id,User author,String body){Incident i=owned(author,id);
        IncidentComment c=new IncidentComment(); c.setIncident(i); c.setAuthor(author); c.setBody(body); comments.save(c);
    }
    @Transactional(readOnly=true)
    public List<CommentResponse> comments(User owner,Long incidentId){
        owned(owner,incidentId);
        return comments.findByIncidentIdOrderByCreatedAtAsc(incidentId).stream()
                .map(c->new CommentResponse(c.getId(),c.getAuthor().getEmail(),c.getBody(),c.getCreatedAt())).toList();
    }
    private Incident owned(User owner,Long id){return incidents.findByIdAndServiceOwnerId(id,owner.getId())
            .orElseThrow(()->new ApiException(HttpStatus.NOT_FOUND,"Incident not found"));}
    private IncidentResponse response(Incident i){return new IncidentResponse(i.getId(),i.getService().getId(),i.getService().getName(),
            i.getTitle(),i.getDescription(),i.getSeverity().name(),i.getStatus(),i.getOpenedAt(),i.getAcknowledgedAt(),i.getResolvedAt());}
}
