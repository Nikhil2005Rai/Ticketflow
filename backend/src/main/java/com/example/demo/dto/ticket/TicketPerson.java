package com.example.demo.dto.ticket;

import com.example.demo.entity.Member;

public record TicketPerson(long memberId, String name) {
    public static TicketPerson of(Member member){
        return member==null ? null : new TicketPerson(member.getId(),member.getUser().getName());
    }
}
