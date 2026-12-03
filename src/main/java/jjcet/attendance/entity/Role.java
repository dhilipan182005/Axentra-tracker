/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  org.springframework.security.core.GrantedAuthority
 */
package jjcet.attendance.entity;

import org.springframework.security.core.GrantedAuthority;

public enum Role implements GrantedAuthority
{
    ADMIN,
    TEACHER;


    public String getAuthority() {
        return "ROLE_" + this.name();
    }
}
