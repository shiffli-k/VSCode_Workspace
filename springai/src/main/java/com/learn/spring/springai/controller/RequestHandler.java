package com.learn.spring.springai.controller;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class RequestHandler {

    private final Logger log = LoggerFactory.getLogger("RequestHandler");

    private final ChatClient ai;

    public RequestHandler(ChatClient.Builder springAi){
        this.ai = springAi.build();
    }

    @GetMapping(path = "/ai")
    public String getAIResponse(@RequestParam(name = "msg") String messageToSend){
        log.info("Prompting: " + messageToSend);
        String result = ai.prompt().user(messageToSend).call().content();
        log.info("Response from AI: " + result); 
        return result;
    }
}
