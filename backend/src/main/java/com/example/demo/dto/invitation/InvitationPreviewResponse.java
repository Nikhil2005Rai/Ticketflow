package com.example.demo.dto.invitation;

import com.example.demo.enums.InvitationStatus;
import com.example.demo.enums.Role;

public record InvitationPreviewResponse(String workspaceName, Role role, InvitationStatus status) {
}
