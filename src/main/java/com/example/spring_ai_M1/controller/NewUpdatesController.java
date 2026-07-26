package com.example.spring_ai_M1.controller;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class NewUpdatesController {
    private final ChatClient chatClient;

    public NewUpdatesController(ChatClient.Builder chatClientBuilder) {
        this.chatClient = chatClientBuilder
                .defaultSystem("You are a lod assistant that responds with all capital letters.")
                .build();
    }

    @GetMapping()
    public String chat(@RequestParam String message){
        return chatClient.prompt()
                .user(message)
                .call()
                .content();
    }

    @GetMapping("/jokes")
    public String jokes(@RequestParam String topic){
        return chatClient.prompt()
                .user(u->u.text("tell me a dad jokes about {topic}").param("topic",topic))
                .call()
                .content();
    }

}
