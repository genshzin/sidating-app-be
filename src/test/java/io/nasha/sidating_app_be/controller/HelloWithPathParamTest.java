package io.nasha.sidating_app_be.controller;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;
import org.springframework.test.web.servlet.result.MockMvcResultMatchers;

@WebMvcTest(HelloWithPathParam.class)
public class HelloWithPathParamTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    public void testHelloWithPathParamEndpoint() throws Exception {
        String name = "Nasha";
        mockMvc.perform(MockMvcRequestBuilders.get("/" + name))
            .andExpect(MockMvcResultMatchers.status().isOk())
            .andExpect(MockMvcResultMatchers.view().name("hello"))
            .andExpect(MockMvcResultMatchers.model().attribute("title", "Spring Boot MVC Introduction"))
            .andExpect(MockMvcResultMatchers.model().attribute("message", "Hello " + name + " from Spring Boot MVC!"));
    }
}
