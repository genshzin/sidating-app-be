package io.nasha.sidating_app_be.controller;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

/**
 * A simple controller to demonstrate Spring Boot MVC basics.
 */
@Controller
public class HelloWorldController {

    /**
     * Handles GET requests for the root path
     * @param model the Model to add attributes to
     * @return the view name
     */
    @GetMapping({"/hello"})
    public String hello(Model model) {
        model.addAttribute("message", "Hello World from Spring Boot MVC!");
        model.addAttribute("title", "Spring Boot MVC Introduction");
        return "hello";
    }
}
