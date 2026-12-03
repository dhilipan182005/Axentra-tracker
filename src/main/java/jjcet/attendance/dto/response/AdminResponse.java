/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  lombok.Generated
 */
package jjcet.attendance.dto.response;

import java.time.LocalDateTime;
import jjcet.attendance.entity.Role;
import lombok.Generated;

public class AdminResponse {
    private Long id;
    private String name;
    private String userId;
    private Role role;
    private boolean active;
    private LocalDateTime createdAt;

    @Generated
    AdminResponse(Long id, String name, String userId, Role role, boolean active, LocalDateTime createdAt) {
        this.id = id;
        this.name = name;
        this.userId = userId;
        this.role = role;
        this.active = active;
        this.createdAt = createdAt;
    }

    @Generated
    public static AdminResponseBuilder builder() {
        return new AdminResponseBuilder();
    }

    @Generated
    public Long getId() {
        return this.id;
    }

    @Generated
    public String getName() {
        return this.name;
    }

    @Generated
    public String getUserId() {
        return this.userId;
    }

    @Generated
    public Role getRole() {
        return this.role;
    }

    @Generated
    public boolean isActive() {
        return this.active;
    }

    @Generated
    public LocalDateTime getCreatedAt() {
        return this.createdAt;
    }

    @Generated
    public void setId(Long id) {
        this.id = id;
    }

    @Generated
    public void setName(String name) {
        this.name = name;
    }

    @Generated
    public void setUserId(String userId) {
        this.userId = userId;
    }

    @Generated
    public void setRole(Role role) {
        this.role = role;
    }

    @Generated
    public void setActive(boolean active) {
        this.active = active;
    }

    @Generated
    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    @Generated
    public boolean equals(Object o) {
        if (o == this) {
            return true;
        }
        if (!(o instanceof AdminResponse)) {
            return false;
        }
        AdminResponse other = (AdminResponse)o;
        if (!other.canEqual(this)) {
            return false;
        }
        if (this.isActive() != other.isActive()) {
            return false;
        }
        Long this$id = this.getId();
        Long other$id = other.getId();
        if (this$id == null ? other$id != null : !((Object)this$id).equals(other$id)) {
            return false;
        }
        String this$name = this.getName();
        String other$name = other.getName();
        if (this$name == null ? other$name != null : !this$name.equals(other$name)) {
            return false;
        }
        String this$userId = this.getUserId();
        String other$userId = other.getUserId();
        if (this$userId == null ? other$userId != null : !this$userId.equals(other$userId)) {
            return false;
        }
        Role this$role = this.getRole();
        Role other$role = other.getRole();
        if (this$role == null ? other$role != null : !((Object)((Object)this$role)).equals((Object)other$role)) {
            return false;
        }
        LocalDateTime this$createdAt = this.getCreatedAt();
        LocalDateTime other$createdAt = other.getCreatedAt();
        return !(this$createdAt == null ? other$createdAt != null : !((Object)this$createdAt).equals(other$createdAt));
    }

    @Generated
    protected boolean canEqual(Object other) {
        return other instanceof AdminResponse;
    }

    @Generated
    public int hashCode() {
        int PRIME = 59;
        int result = 1;
        result = result * 59 + (this.isActive() ? 79 : 97);
        Long $id = this.getId();
        result = result * 59 + ($id == null ? 43 : ((Object)$id).hashCode());
        String $name = this.getName();
        result = result * 59 + ($name == null ? 43 : $name.hashCode());
        String $userId = this.getUserId();
        result = result * 59 + ($userId == null ? 43 : $userId.hashCode());
        Role $role = this.getRole();
        result = result * 59 + ($role == null ? 43 : ((Object)((Object)$role)).hashCode());
        LocalDateTime $createdAt = this.getCreatedAt();
        result = result * 59 + ($createdAt == null ? 43 : ((Object)$createdAt).hashCode());
        return result;
    }

    @Generated
    public String toString() {
        return "AdminResponse(id=" + this.getId() + ", name=" + this.getName() + ", userId=" + this.getUserId() + ", role=" + String.valueOf((Object)this.getRole()) + ", active=" + this.isActive() + ", createdAt=" + String.valueOf(this.getCreatedAt()) + ")";
    }

    @Generated
    public static class AdminResponseBuilder {
        @Generated
        private Long id;
        @Generated
        private String name;
        @Generated
        private String userId;
        @Generated
        private Role role;
        @Generated
        private boolean active;
        @Generated
        private LocalDateTime createdAt;

        @Generated
        AdminResponseBuilder() {
        }

        @Generated
        public AdminResponseBuilder id(Long id) {
            this.id = id;
            return this;
        }

        @Generated
        public AdminResponseBuilder name(String name) {
            this.name = name;
            return this;
        }

        @Generated
        public AdminResponseBuilder userId(String userId) {
            this.userId = userId;
            return this;
        }

        @Generated
        public AdminResponseBuilder role(Role role) {
            this.role = role;
            return this;
        }

        @Generated
        public AdminResponseBuilder active(boolean active) {
            this.active = active;
            return this;
        }

        @Generated
        public AdminResponseBuilder createdAt(LocalDateTime createdAt) {
            this.createdAt = createdAt;
            return this;
        }

        @Generated
        public AdminResponse build() {
            return new AdminResponse(this.id, this.name, this.userId, this.role, this.active, this.createdAt);
        }

        @Generated
        public String toString() {
            return "AdminResponse.AdminResponseBuilder(id=" + this.id + ", name=" + this.name + ", userId=" + this.userId + ", role=" + String.valueOf((Object)this.role) + ", active=" + this.active + ", createdAt=" + String.valueOf(this.createdAt) + ")";
        }
    }
}
