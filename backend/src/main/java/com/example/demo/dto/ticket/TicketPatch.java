package com.example.demo.dto.ticket;

import com.example.demo.entity.Ticket;
import com.example.demo.exception.ApiException;
import com.fasterxml.jackson.annotation.JsonAnySetter;
import org.springframework.http.HttpStatus;

import java.time.Instant;
import java.util.HashSet;
import java.util.Set;

// PATCH me dueAt na bheja toh purani date rahegi, null bheja toh hat jayegi
public class TicketPatch {

    private final Set<String> fields = new HashSet<>();
    private String title;
    private String description;
    private Long categoryId;
    private String priority;
    private String customerName;
    private String customerEmail;
    private Instant dueAt;
    private boolean unknownField;

    public void setTitle(String title){
        this.title=title;
        fields.add("title");
    }

    public void setDescription(String description){
        this.description=description;
        fields.add("description");
    }

    public void setCategoryId(Long categoryId){
        this.categoryId=categoryId;
        fields.add("categoryId");
    }

    public void setPriority(String priority){
        this.priority=priority;
        fields.add("priority");
    }

    public void setCustomerName(String customerName){
        this.customerName=customerName;
        fields.add("customerName");
    }

    public void setCustomerEmail(String customerEmail){
        this.customerEmail=customerEmail;
        fields.add("customerEmail");
    }

    public void setDueAt(Instant dueAt){
        this.dueAt=dueAt;
        fields.add("dueAt");
    }

    @JsonAnySetter
    public void unknown(String name,Object value){
        unknownField = true;
    }

    public TicketRequest applyTo(Ticket ticket){
        if(unknownField){
            throw new ApiException(HttpStatus.BAD_REQUEST,"INVALID_REQUEST","This field cannot be edited.");
        }
        return new TicketRequest(
                fields.contains("title") ? title : ticket.getTitle(),
                fields.contains("description") ? description : ticket.getDescription(),
                fields.contains("categoryId") ? categoryId : ticket.getCategory().getId(),
                fields.contains("priority") ? priority : ticket.getPriority(),
                fields.contains("customerName") ? customerName : ticket.getCustomerName(),
                fields.contains("customerEmail") ? customerEmail : ticket.getCustomerEmail(),
                fields.contains("dueAt") ? dueAt : ticket.getDueAt());
    }
}
