package com.example.demo.domain;

import org.springframework.data.relational.core.mapping.Table;

@Table("user_roles")
public class UserRole {
    private Long roleId;

    public UserRole() {}
    public UserRole(Long roleId) { this.roleId = roleId; }

    public Long getRoleId() { return roleId; }
    public void setRoleId(Long roleId) { this.roleId = roleId; }
}