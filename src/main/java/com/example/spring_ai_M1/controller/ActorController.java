package com.example.spring_ai_M1.controller;

import com.example.spring_ai_M1.dto.ActorFilms;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
public class ActorController {
    private final ChatClient chatClient;


    public ActorController(ChatClient.Builder chatClientBuilder) {
        this.chatClient = chatClientBuilder.build();
    }

    @GetMapping("/films")
    public String getActorFilmsAsString(){
        return chatClient.prompt()
                .user("Generate a filmography for Vijay Sethupathi for the year 2026")
                .call()
                .content();
    }

    @GetMapping("/filmography")
    public ActorFilms getActorFilms(@RequestParam String hero){
        return chatClient.prompt()
                .user(u->u.text("Generate a filmography for {hero} for the year 2025")
                        .param("hero",hero))
                .call()
                .entity(ActorFilms.class);
    }

    @GetMapping("/filmography-list")
    public List<ActorFilms> getActorFilmsList(){
        return chatClient.prompt()
                .user("Generate a filmography for the actors akshay kumar, dhanush and Vijay sethupathi for the year 2025")
                .call()
                .entity(new ParameterizedTypeReference<>() {});
    }
}
