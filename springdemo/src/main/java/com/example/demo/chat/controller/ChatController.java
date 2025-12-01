package com.example.demo.chat.controller;

import com.example.demo.chat.dto.ChatRequestDTO;
import com.example.demo.chat.dto.ChatMessageDTO;
import com.example.demo.chat.dto.ChatSessionDTO;
import com.example.demo.chat.service.ChatService;
import com.example.demo.chat.service.ChatSessionService;
import com.example.demo.chat.service.ChatMessageService;
import com.example.demo.common.ApiResponse;
import com.example.demo.common.SecurityUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 聊天控制器，处理HTTP请求
 */
@RestController
@RequestMapping("/api/chat")
public class ChatController {

    @Autowired
    private ChatService chatService;

    @Autowired
    private ChatSessionService sessionService;

    @Autowired
    private ChatMessageService messageService;

    /**
     * 发送消息并获取AI回复
     */
    @PostMapping("/message")
    public ApiResponse<ChatMessageDTO> sendMessage(@RequestBody ChatRequestDTO request) {
        // 使用SecurityUtils获取当前用户ID
        Long userId = SecurityUtils.getCurrentUserId();
        
        // 检查用户是否已认证
        if (userId == null) {
            return new ApiResponse<>(401, "用户未认证，请先登录", null);
        }
        
        ChatMessageDTO response = chatService.processChat(request, userId);
        return ApiResponse.ok(response);
    }

    /**
     * 获取用户的所有会话
     */
    @GetMapping("/sessions")
    public ApiResponse<List<ChatSessionDTO>> getSessions() {
        // 使用SecurityUtils获取当前用户ID
        Long userId = SecurityUtils.getCurrentUserId();
        
        // 检查用户是否已认证
        if (userId == null) {
            return new ApiResponse<>(401, "用户未认证，请先登录", null);
        }
        
        List<ChatSessionDTO> sessions = sessionService.getUserSessions(userId);
        return ApiResponse.ok(sessions);
    }

    /**
     * 获取会话中的所有消息
     */
    @GetMapping("/sessions/{sessionId}/messages")
    public ApiResponse<List<ChatMessageDTO>> getMessages(@PathVariable Long sessionId) {
        List<ChatMessageDTO> messages = messageService.getMessagesBySessionId(sessionId);
        return ApiResponse.ok(messages);
    }

    /**
     * 删除会话
     */
    @DeleteMapping("/sessions/{sessionId}")
    public ApiResponse<Void> deleteSession(@PathVariable Long sessionId) {
        sessionService.deleteSession(sessionId);
        return ApiResponse.ok();
    }

    /**
     * 更新会话标题
     */
    @PutMapping("/sessions/{sessionId}/title")
    public ApiResponse<Void> updateSessionTitle(@PathVariable Long sessionId, @RequestBody String title) {
        sessionService.updateSessionTitle(sessionId, title);
        return ApiResponse.ok();
    }
}