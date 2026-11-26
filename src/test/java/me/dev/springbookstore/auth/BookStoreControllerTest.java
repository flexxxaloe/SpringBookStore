package me.dev.springbookstore.auth;


import me.dev.springbookstore.books.BookStoreController;
import me.dev.springbookstore.books.BookStoreService;
import me.dev.springbookstore.security.JwtService;
import me.dev.springbookstore.security.SecurityConfig;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(BookStoreController.class)
@Import(SecurityConfig.class)
public class BookStoreControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private BookStoreService bookStoreService;

    @MockitoBean
    UserDetailsService userDetailsService;

    @MockitoBean
    JwtService jwtService;

    @Test
    @WithMockUser(username = "user", roles = "USER")
    void shouldNotDeleteBook() throws Exception {


        mockMvc.perform(
                delete("/catalog/1")
                        )
                .andExpect(status().isForbidden());

        verify(bookStoreService, never()).deleteBook(anyLong());
    }

    @Test
    @WithMockUser(username = "admin", roles = "ADMIN")
    void shouldDeleteBookAsAdmin() throws Exception {

        mockMvc.perform(
                        delete("/catalog/1")
                )
                .andExpect(status().isNoContent());

        verify(bookStoreService).deleteBook(1L);
    }
}
