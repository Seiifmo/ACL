package s55_2821.t_7.seif_mohamed.controllers;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class WelcomeController {

    @Value("${USER_NAME:Seif_Mohamed_Local}")
    private String userName;

    @Value("${ID:55_2821}")
    private String id;

    @GetMapping("/welcome")
    public String welcome() {
        return "Hello " + userName + " " + id + ", from Notes API";
    }
}
