package org.example;

import jakarta.annotation.security.RolesAllowed;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.security.Principal;

import static org.example.SecurityConfiguration.ADMIN_ROLE;

@RestController
public class Controller {
    @RequestMapping(path = "/test")
    @RolesAllowed(ADMIN_ROLE)
    public ResponseEntity<String> hello(Principal principal) {
        return ResponseEntity.ok("Hello World");
    }
}
