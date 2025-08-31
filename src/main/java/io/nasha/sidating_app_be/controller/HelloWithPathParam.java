package io.nasha.sidating_app_be.controller;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.ui.Model;

@Controller
public class HelloWithPathParam {

    @GetMapping("/{name}")
    public String helloWithPathParam(@PathVariable("name") String name, Model model) {
        model.addAttribute("title", "Spring Boot MVC Introduction");
        model.addAttribute("message", "Hello " + name + " from Spring Boot MVC!");
        return "hello";
    }
}
