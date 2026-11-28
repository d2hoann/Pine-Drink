package com.hoandev.pinedrink.security.websocket;

import com.hoandev.pinedrink.security.UserPrincipal;

import java.security.Principal;

/** Đại diện danh tính đã xác thực trên một phiên STOMP. */
public class StompPrincipal implements Principal {

    private final UserPrincipal userPrincipal;

    /**
     * Khởi tạo thành phần xử lý danh tính trên phiên STOMP với các phụ thuộc cần dùng.
     *
     * @param userPrincipal danh tính và quyền của người dùng
     */
    public StompPrincipal(UserPrincipal userPrincipal) {
        this.userPrincipal = userPrincipal;
    }

    /** {@inheritDoc} */
    @Override
    public String getName() {
        return userPrincipal.getId();
    }

    /**
     * Lấy danh tính và quyền của người dùng.
     *
     * @return danh tính và quyền của người dùng sau khi xử lý
     */
    public UserPrincipal getUserPrincipal() {
        return userPrincipal;
    }
}
