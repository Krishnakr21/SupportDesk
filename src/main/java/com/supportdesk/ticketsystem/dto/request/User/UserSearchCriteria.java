package com.supportdesk.ticketsystem.dto.request.User;

import lombok.Data;

@Data
public class UserSearchCriteria {

    private String keyword;       // name / email
    private String role;          // ADMIN / AGENT / CUSTOMER
    private String status;        // ACTIVE / INACTIVE

    private int page = 0;
    private int size = 10;
    private String sort = "createdAt,desc";
}
