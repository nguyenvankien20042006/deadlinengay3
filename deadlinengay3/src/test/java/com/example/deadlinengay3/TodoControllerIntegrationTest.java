package com.example.deadlinengay3;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.flash;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.model;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest
@AutoConfigureMockMvc
class TodoControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void todosShouldRedirectToWelcomeWhenSessionMissing() throws Exception {
        mockMvc.perform(get("/todos"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/welcome"));
    }

    @Test
    void saveOwnerShouldRedirectToTodos() throws Exception {
        mockMvc.perform(post("/owner").param("ownerName", "Quyet"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/todos"));
    }

    @Test
    void saveTodoShouldReturnValidationErrorsForPastDate() throws Exception {
        MockHttpSession session = new MockHttpSession();
        session.setAttribute("ownerName", "Quyet");

        mockMvc.perform(post("/todos")
                        .session(session)
                        .param("content", "Hoc Spring")
                        .param("dueDate", "2020-01-01")
                        .param("status", "PENDING")
                        .param("priority", "HIGH"))
                .andExpect(status().isOk())
                .andExpect(view().name("todos"))
                .andExpect(model().attributeHasFieldErrors("todo", "dueDate"));
    }

    @Test
    void deleteMissingTodoShouldSetFlashMessage() throws Exception {
        MockHttpSession session = new MockHttpSession();
        session.setAttribute("ownerName", "Quyet");

        mockMvc.perform(post("/todos/delete/999").session(session))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/todos"))
                .andExpect(flash().attribute("message", "todo.message.notFound"));
    }
}
