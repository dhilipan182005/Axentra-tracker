/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  lombok.Generated
 */
package jjcet.attendance.dto.response;

import jjcet.attendance.entity.Role;
import lombok.Generated;

public class AuthResponse {
    private boolean success;
    private String token;
    private String tokenType;
    private Long userId;
    private Long teacherId;
    private String name;
    private String userIdStr;
    private Role role;
    private long expiresIn;

    @Generated
    private static String $default$tokenType() {
        return "Bearer";
    }

    @Generated
    public static AuthResponseBuilder builder() {
        return new AuthResponseBuilder();
    }

    @Generated
    public boolean isSuccess() {
        return this.success;
    }

    @Generated
    public String getToken() {
        return this.token;
    }

    @Generated
    public String getTokenType() {
        return this.tokenType;
    }

    @Generated
    public Long getUserId() {
        return this.userId;
    }

    @Generated
    public Long getTeacherId() {
        return this.teacherId;
    }

    @Generated
    public String getName() {
        return this.name;
    }

    @Generated
    public String getUserIdStr() {
        return this.userIdStr;
    }

    @Generated
    public Role getRole() {
        return this.role;
    }

    @Generated
    public long getExpiresIn() {
        return this.expiresIn;
    }

    @Generated
    public void setSuccess(boolean success) {
        this.success = success;
    }

    @Generated
    public void setToken(String token) {
        this.token = token;
    }

    @Generated
    public void setTokenType(String tokenType) {
        this.tokenType = tokenType;
    }

    @Generated
    public void setUserId(Long userId) {
        this.userId = userId;
    }

    @Generated
    public void setTeacherId(Long teacherId) {
        this.teacherId = teacherId;
    }

    @Generated
    public void setName(String name) {
        this.name = name;
    }

    @Generated
    public void setUserIdStr(String userIdStr) {
        this.userIdStr = userIdStr;
    }

    @Generated
    public void setRole(Role role) {
        this.role = role;
    }

    @Generated
    public void setExpiresIn(long expiresIn) {
        this.expiresIn = expiresIn;
    }

    @Generated
    public boolean equals(Object o) {
        if (o == this) {
            return true;
        }
        if (!(o instanceof AuthResponse)) {
            return false;
        }
        AuthResponse other = (AuthResponse)o;
        if (!other.canEqual(this)) {
            return false;
        }
        if (this.isSuccess() != other.isSuccess()) {
            return false;
        }
        if (this.getExpiresIn() != other.getExpiresIn()) {
            return false;
        }
        Long this$userId = this.getUserId();
        Long other$userId = other.getUserId();
        if (this$userId == null ? other$userId != null : !((Object)this$userId).equals(other$userId)) {
            return false;
        }
        Long this$teacherId = this.getTeacherId();
        Long other$teacherId = other.getTeacherId();
        if (this$teacherId == null ? other$teacherId != null : !((Object)this$teacherId).equals(other$teacherId)) {
            return false;
        }
        String this$token = this.getToken();
        String other$token = other.getToken();
        if (this$token == null ? other$token != null : !this$token.equals(other$token)) {
            return false;
        }
        String this$tokenType = this.getTokenType();
        String other$tokenType = other.getTokenType();
        if (this$tokenType == null ? other$tokenType != null : !this$tokenType.equals(other$tokenType)) {
            return false;
        }
        String this$name = this.getName();
        String other$name = other.getName();
        if (this$name == null ? other$name != null : !this$name.equals(other$name)) {
            return false;
        }
        String this$userIdStr = this.getUserIdStr();
        String other$userIdStr = other.getUserIdStr();
        if (this$userIdStr == null ? other$userIdStr != null : !this$userIdStr.equals(other$userIdStr)) {
            return false;
        }
        Role this$role = this.getRole();
        Role other$role = other.getRole();
        return !(this$role == null ? other$role != null : !((Object)((Object)this$role)).equals((Object)other$role));
    }

    @Generated
    protected boolean canEqual(Object other) {
        return other instanceof AuthResponse;
    }

    @Generated
    public int hashCode() {
        int PRIME = 59;
        int result = 1;
        result = result * 59 + (this.isSuccess() ? 79 : 97);
        long $expiresIn = this.getExpiresIn();
        result = result * 59 + (int)($expiresIn >>> 32 ^ $expiresIn);
        Long $userId = this.getUserId();
        result = result * 59 + ($userId == null ? 43 : ((Object)$userId).hashCode());
        Long $teacherId = this.getTeacherId();
        result = result * 59 + ($teacherId == null ? 43 : ((Object)$teacherId).hashCode());
        String $token = this.getToken();
        result = result * 59 + ($token == null ? 43 : $token.hashCode());
        String $tokenType = this.getTokenType();
        result = result * 59 + ($tokenType == null ? 43 : $tokenType.hashCode());
        String $name = this.getName();
        result = result * 59 + ($name == null ? 43 : $name.hashCode());
        String $userIdStr = this.getUserIdStr();
        result = result * 59 + ($userIdStr == null ? 43 : $userIdStr.hashCode());
        Role $role = this.getRole();
        result = result * 59 + ($role == null ? 43 : ((Object)((Object)$role)).hashCode());
        return result;
    }

    @Generated
    public String toString() {
        return "AuthResponse(success=" + this.isSuccess() + ", token=" + this.getToken() + ", tokenType=" + this.getTokenType() + ", userId=" + this.getUserId() + ", teacherId=" + this.getTeacherId() + ", name=" + this.getName() + ", userIdStr=" + this.getUserIdStr() + ", role=" + String.valueOf((Object)this.getRole()) + ", expiresIn=" + this.getExpiresIn() + ")";
    }

    @Generated
    public AuthResponse() {
        this.tokenType = AuthResponse.$default$tokenType();
    }

    @Generated
    public AuthResponse(boolean success, String token, String tokenType, Long userId, Long teacherId, String name, String userIdStr, Role role, long expiresIn) {
        this.success = success;
        this.token = token;
        this.tokenType = tokenType;
        this.userId = userId;
        this.teacherId = teacherId;
        this.name = name;
        this.userIdStr = userIdStr;
        this.role = role;
        this.expiresIn = expiresIn;
    }

    @Generated
    public static class AuthResponseBuilder {
        @Generated
        private boolean success;
        @Generated
        private String token;
        @Generated
        private boolean tokenType$set;
        @Generated
        private String tokenType$value;
        @Generated
        private Long userId;
        @Generated
        private Long teacherId;
        @Generated
        private String name;
        @Generated
        private String userIdStr;
        @Generated
        private Role role;
        @Generated
        private long expiresIn;

        @Generated
        AuthResponseBuilder() {
        }

        @Generated
        public AuthResponseBuilder success(boolean success) {
            this.success = success;
            return this;
        }

        @Generated
        public AuthResponseBuilder token(String token) {
            this.token = token;
            return this;
        }

        @Generated
        public AuthResponseBuilder tokenType(String tokenType) {
            this.tokenType$value = tokenType;
            this.tokenType$set = true;
            return this;
        }

        @Generated
        public AuthResponseBuilder userId(Long userId) {
            this.userId = userId;
            return this;
        }

        @Generated
        public AuthResponseBuilder teacherId(Long teacherId) {
            this.teacherId = teacherId;
            return this;
        }

        @Generated
        public AuthResponseBuilder name(String name) {
            this.name = name;
            return this;
        }

        @Generated
        public AuthResponseBuilder userIdStr(String userIdStr) {
            this.userIdStr = userIdStr;
            return this;
        }

        @Generated
        public AuthResponseBuilder role(Role role) {
            this.role = role;
            return this;
        }

        @Generated
        public AuthResponseBuilder expiresIn(long expiresIn) {
            this.expiresIn = expiresIn;
            return this;
        }

        @Generated
        public AuthResponse build() {
            String tokenType$value = this.tokenType$value;
            if (!this.tokenType$set) {
                tokenType$value = AuthResponse.$default$tokenType();
            }
            return new AuthResponse(this.success, this.token, tokenType$value, this.userId, this.teacherId, this.name, this.userIdStr, this.role, this.expiresIn);
        }

        @Generated
        public String toString() {
            return "AuthResponse.AuthResponseBuilder(success=" + this.success + ", token=" + this.token + ", tokenType$value=" + this.tokenType$value + ", userId=" + this.userId + ", teacherId=" + this.teacherId + ", name=" + this.name + ", userIdStr=" + this.userIdStr + ", role=" + String.valueOf((Object)this.role) + ", expiresIn=" + this.expiresIn + ")";
        }
    }
}
