package com.example.app.redisws.pubsub;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
public class PublishController {

    private final NewsPublisher publisher;

    public PublishController(NewsPublisher publisher) {
        this.publisher = publisher;
    }

    @GetMapping("/publishPage")
    public String index(Model model) {
        return "index";
    }

    @PostMapping("/publish")
    public String publish(@RequestParam("message") String message) {
        publisher.publish(message);
        return "redirect:/";
    }
}