package com.ownify.Controller;

import com.ownify.Entity.Message;
import com.ownify.Entity.User;
import com.ownify.Service.MessageService;
import com.ownify.Service.UserService;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * One-to-one messages between buyers and sellers, stored in the database.
 * Only small DTOs are returned so e-mail addresses and other account data never leak.
 */
@RestController
@RequestMapping("/api/messages")
public class MessageApiController {

    private static final int MAX_LENGTH = 2000;
    private static final String DEMO_STORE_EMAIL = "demo-store@ownify.local";

    @Autowired
    private MessageService messageService;

    @Autowired
    private UserService userService;

    private User currentUser(HttpSession session) {
        return (User) session.getAttribute("user");
    }

    private static String displayName(User u) {
        if (u == null) {
            return "Unknown";
        }
        String first = u.getFirstName() == null ? "" : u.getFirstName();
        String last = u.getLastName() == null ? "" : u.getLastName();
        return (first + " " + last).trim();
    }

    /** People the current user has talked to, newest conversation first. */
    @GetMapping("/conversations")
    public ResponseEntity<?> conversations(HttpSession session) {
        User me = currentUser(session);
        if (me == null) {
            return ResponseEntity.status(401).body(Map.of("error", "User not logged in"));
        }
        Map<Long, Map<String, Object>> byPartner = new LinkedHashMap<>();
        for (Message m : messageService.getUserMessages(me.getId())) { // newest first
            User partner = m.getSender() != null && m.getSender().getId().equals(me.getId()) ? m.getReceiver() : m.getSender();
            if (partner == null || byPartner.containsKey(partner.getId())) {
                continue;
            }
            Map<String, Object> c = new HashMap<>();
            c.put("userId", partner.getId());
            c.put("name", displayName(partner));
            c.put("lastMessage", m.getContent());
            c.put("createdAt", m.getCreatedAt());
            byPartner.put(partner.getId(), c);
        }
        return ResponseEntity.ok(new ArrayList<>(byPartner.values()));
    }

    /** The whole conversation with one user, oldest first. */
    @GetMapping("/with/{userId}")
    public ResponseEntity<?> conversation(@PathVariable Long userId, HttpSession session) {
        User me = currentUser(session);
        if (me == null) {
            return ResponseEntity.status(401).body(Map.of("error", "User not logged in"));
        }
        User partner = userService.findById(userId).orElse(null);
        if (partner == null) {
            return ResponseEntity.notFound().build();
        }
        List<Map<String, Object>> items = new ArrayList<>();
        for (Message m : messageService.getConversation(me.getId(), userId)) {
            Map<String, Object> item = new HashMap<>();
            item.put("id", m.getId());
            item.put("mine", m.getSender() != null && m.getSender().getId().equals(me.getId()));
            item.put("content", m.getContent());
            item.put("createdAt", m.getCreatedAt());
            items.add(item);
        }
        return ResponseEntity.ok(Map.of("partner", Map.of("id", partner.getId(), "name", displayName(partner)), "messages", items));
    }

    @PostMapping
    public ResponseEntity<?> send(@RequestBody Map<String, Object> body, HttpSession session) {
        User me = currentUser(session);
        if (me == null) {
            return ResponseEntity.status(401).body(Map.of("success", false, "error", "User not logged in"));
        }
        Object receiverId = body.get("receiverId");
        String content = body.get("content") == null ? "" : body.get("content").toString().trim();
        if (receiverId == null || content.isEmpty()) {
            return ResponseEntity.badRequest().body(Map.of("success", false, "error", "Receiver and message are required"));
        }
        if (content.length() > MAX_LENGTH) {
            return ResponseEntity.badRequest().body(Map.of("success", false, "error", "Message is too long"));
        }
        Long id;
        try {
            id = Long.valueOf(receiverId.toString());
        } catch (NumberFormatException e) {
            return ResponseEntity.badRequest().body(Map.of("success", false, "error", "Invalid receiver"));
        }
        if (id.equals(me.getId())) {
            return ResponseEntity.badRequest().body(Map.of("success", false, "error", "You can't message yourself"));
        }
        User receiver = userService.findById(id).orElse(null);
        if (receiver == null) {
            return ResponseEntity.badRequest().body(Map.of("success", false, "error", "Receiver not found"));
        }
        boolean firstContact = messageService.getConversation(me.getId(), receiver.getId()).isEmpty();
        Message saved = messageService.sendMessage(me, receiver, content);
        // The demo store has no real person behind it, so it answers the first message automatically
        if (firstContact && DEMO_STORE_EMAIL.equalsIgnoreCase(receiver.getEmail())) {
            messageService.sendMessage(receiver, me,
                "Thanks for your message! This is Ownify's demo store, so this reply is automatic. "
                + "Listings posted by real users get answers from their sellers right here.");
        }
        return ResponseEntity.ok(Map.of("success", true, "id", saved.getId()));
    }
}
