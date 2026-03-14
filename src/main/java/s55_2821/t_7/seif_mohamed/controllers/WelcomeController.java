package s55_2821.t_7.seif_mohamed.controllers;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class WelcomeController {

    @Value("${USER_NAME}")
    private String USER_NAME;

    @Value("${ID}")
    private String ID;

    @GetMapping("/welcome")
    public String welcome() {
        return "Hello " + USER_NAME + " " + ID + ", from Notes API";
    }
}