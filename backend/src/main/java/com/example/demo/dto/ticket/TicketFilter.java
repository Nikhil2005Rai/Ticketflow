package com.example.demo.dto.ticket;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.Instant;
import java.util.List;

public record TicketFilter(
        @Pattern(regexp = "all|queue|mine") String view,
        List<@NotNull @Pattern(regexp = "OPEN|ASSIGNED|ACCEPTED|IN_PROGRESS|ON_HOLD|RESOLVED|CLOSED") String> status,
        List<@NotNull @Pattern(regexp = "LOW|MEDIUM|HIGH|CRITICAL") String> priority,
        List<@NotNull @Positive Long> categoryId,
        @Positive Long assignedMemberId,
        Boolean overdue,
        @Size(max = 255) String q,
        @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) Instant createdFrom,
        @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) Instant createdTo,
        @Pattern(regexp = "createdAt|priority|status|dueAt|updatedAt|title") String sort,
        @Pattern(regexp = "asc|desc") String dir,
        @Min(0) Integer page,
        @Min(1) @Max(100) Integer size
) {
    public TicketFilter{
        if(view==null) view = "all";
        if(sort==null) sort = "createdAt";
        if(dir==null) dir = "desc";
        if(page==null) page = 0;
        if(size==null) size = 20;

        q = q==null || q.isBlank() ? null : q.strip();
        if(status==null) status = List.of();
        if(priority==null) priority = List.of();
        if(categoryId==null) categoryId = List.of();
    }

    public Long searchId(){
        if(q==null || !q.matches("[0-9]+")) return null;
        try{
            return Long.valueOf(q);
        }catch(NumberFormatException ignored){
            return null;
        }
    }

    public PageRequest pagination(){
        Sort order;
        if(view.equals("queue")){
            order = Sort.by(Sort.Order.desc("priority"),Sort.Order.asc("createdAt"));
        }else{
            order = Sort.by(Sort.Direction.fromString(dir),sort);
        }
        return PageRequest.of(page,size,order);
    }
}
