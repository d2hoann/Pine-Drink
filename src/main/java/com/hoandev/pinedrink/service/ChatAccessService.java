package com.hoandev.pinedrink.service;

import com.hoandev.pinedrink.entity.ChatRoom;

/** Định nghĩa các thao tác nghiệp vụ quyền truy cập cuộc trò chuyện. */
public interface ChatAccessService {
    /**
     * Từ chối tài khoản không được truy cập cuộc trò chuyện.
     *
     * @param room cuộc trò chuyện
     * @param accountId định danh tài khoản
     */
    void assertCanAccessRoom(ChatRoom room, String accountId);
}
