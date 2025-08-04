package com.example.book.controllers;

import com.example.book.TestDataUtil;
import com.example.book.domain.dtos.AuthorDto;
import com.example.book.domain.entities.AuthorEntity;
import com.example.book.services.AuthorService;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.context.junit.jupiter.SpringExtension;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.assertj.MockMvcTester;
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;
import org.springframework.test.web.servlet.result.MockMvcResultMatchers;

@SpringBootTest
@ExtendWith(SpringExtension.class)
@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_EACH_TEST_METHOD)
@AutoConfigureMockMvc
public class AuthorControllerIntegrationTests {

    private MockMvc mockMvc;
    private ObjectMapper objectMapper;
    private AuthorService authorService;

    @Autowired
    public AuthorControllerIntegrationTests(MockMvc mockMvc, AuthorService authorService) {
        this.mockMvc = mockMvc;
        this.objectMapper = new ObjectMapper();
        this.authorService = authorService;
    }

    @Test
    public void testThatCreateAuthorSuccessfullyReturnsHttp201Created() throws Exception {
        AuthorEntity testAuthor1 = TestDataUtil.createTestAuthorA();
        testAuthor1.setId(null);
        String authorJson = objectMapper.writeValueAsString(testAuthor1);

        mockMvc.perform(
                MockMvcRequestBuilders.post("/authors")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(authorJson)
        ).andExpect(
                MockMvcResultMatchers.status().isCreated()
        );

    }

    @Test
    public void testThatCreateAuthorSuccessfullyReturnsSavedAuthor() throws Exception {
        AuthorEntity testAuthor1 = TestDataUtil.createTestAuthorA();
        testAuthor1.setId(null);
        String authorJson = objectMapper.writeValueAsString(testAuthor1);

        mockMvc.perform(
                MockMvcRequestBuilders.post("/authors")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(authorJson)
        ).andExpect(
                MockMvcResultMatchers.jsonPath("$.name").value("Abigail Rose")
        ).andExpect(
                MockMvcResultMatchers.jsonPath("$.age").value("80")
        ).andExpect(
                MockMvcResultMatchers.jsonPath("$.id").isNumber()
    );

    }

    @Test
    public void testThatListAuthorsReturnsHttpStatus200() throws Exception {
        mockMvc.perform(
                MockMvcRequestBuilders.get("/authors")
                        .contentType(MediaType.APPLICATION_JSON)
        ).andExpect(MockMvcResultMatchers.status().isOk());
    }

    @Test
    public void testThatListAuthorsReturnsList() throws Exception {
        mockMvc.perform(
                MockMvcRequestBuilders.get("/authors")
                        .contentType(MediaType.APPLICATION_JSON)
        ).andExpect(
                MockMvcResultMatchers.jsonPath("$[1].name").value("Abigail Rose")
        ).andExpect(
                MockMvcResultMatchers.jsonPath("$[1].age").value("80")
        ).andExpect(
                MockMvcResultMatchers.jsonPath("$[1].id").isNumber());
    }

    @Test
    public void testThatGetAuthorByIdReturnsHttpsStatusCode200OK() throws Exception{
        mockMvc.perform(
                MockMvcRequestBuilders.get("/authors/1")
                        .contentType(MediaType.APPLICATION_JSON)
        ).andExpect(
                MockMvcResultMatchers.status().isOk());
    }

    @Test
    public void testThatGetAuthorByIdReturnsAuthor() throws Exception{
        mockMvc.perform(
                MockMvcRequestBuilders.get("/authors/2")
                        .contentType(MediaType.APPLICATION_JSON)
        ).andExpect(
                MockMvcResultMatchers.jsonPath("$.name").value("Abigail Rose")
        ).andExpect(
                MockMvcResultMatchers.jsonPath("$.age").value("80")
        ).andExpect(
                MockMvcResultMatchers.jsonPath("$.id").isNumber());
    }

    @Test
    public void testThatFullUpdateAuthorReturnsHttpsStatusCode404NotFound() throws Exception{
        AuthorDto authorDto = TestDataUtil.createTestAuthorDtoA();
        String author = objectMapper.writeValueAsString(authorDto);
        mockMvc.perform(
                MockMvcRequestBuilders.put("/authors/190")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(author)
        ).andExpect(
                MockMvcResultMatchers.status().isNotFound());
    }

    @Test
    public void testThatFullUpdateAuthorReturnsHttpsStatusCode200WhenAuthorExists() throws Exception{
        AuthorEntity authorEntity = TestDataUtil.createTestAuthorA();
        AuthorEntity savedAuthor = authorService.save(authorEntity);

        AuthorDto authorDto = TestDataUtil.createTestAuthorDtoA();
        String author = objectMapper.writeValueAsString(authorDto);

        mockMvc.perform(
                MockMvcRequestBuilders.put("/authors/" + savedAuthor.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(author)
        ).andExpect(
                MockMvcResultMatchers.status().isOk());
    }

    @Test
    public void testThatFullUpdateUpdatesExistingAuthor() throws Exception{
        AuthorEntity authorEntity = TestDataUtil.createTestAuthorA();
        AuthorEntity savedAuthor = authorService.save(authorEntity);

        AuthorEntity updateAuthor = TestDataUtil.createTestAuthorB();
        updateAuthor.setId(savedAuthor.getId());
        String updateAuthorJson = objectMapper.writeValueAsString(updateAuthor);

        mockMvc.perform(
                MockMvcRequestBuilders.put("/authors/" + savedAuthor.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(updateAuthorJson)
        ).andExpect(
                MockMvcResultMatchers.jsonPath("$.name").value(updateAuthor.getName())
        ).andExpect(
                MockMvcResultMatchers.jsonPath("$.age").value(updateAuthor.getAge())
        ).andExpect(
                MockMvcResultMatchers.jsonPath("$.id").value(savedAuthor.getId()));
    }

    @Test
    public void testThatPartialUpdateOfAuthorReturnsHttpStatus200OK() throws Exception {
        AuthorEntity authorEntity = TestDataUtil.createTestAuthorA();
        AuthorEntity savedAuthor = authorService.save(authorEntity);

        AuthorDto authorDto = TestDataUtil.createTestAuthorDtoA();
        authorDto.setName("UPDATED");
        String author = objectMapper.writeValueAsString(authorDto);

        mockMvc.perform(
                MockMvcRequestBuilders.patch("/authors/" + savedAuthor.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(author)
        ).andExpect(
                MockMvcResultMatchers.status().isOk());
    }

    @Test
    public void testThatPartialUpdateOfAuthorReturnsUpdatedAuthor() throws Exception {
        AuthorEntity authorEntity = TestDataUtil.createTestAuthorA();
        AuthorEntity savedAuthor = authorService.save(authorEntity);

        AuthorDto authorDto = TestDataUtil.createTestAuthorDtoA();
        authorDto.setName("UPDATED_NEW");
//        authorDto.setAge(56);
        String author = objectMapper.writeValueAsString(authorDto);

        mockMvc.perform(
                MockMvcRequestBuilders.patch("/authors/" + savedAuthor.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(author)
        ).andExpect(
                MockMvcResultMatchers.jsonPath("$.name").value("UPDATED_NEW")
        ).andExpect(
                MockMvcResultMatchers.jsonPath("$.age").value(authorDto.getAge()));
//        ).andExpect(
//                MockMvcResultMatchers.jsonPath("$.id").value(56));
    }

    @Test
    public void testThatDeleteAuthorReturnsHttpStatus204NoContentWhenNoAuthorExists() throws Exception{
        mockMvc.perform(
                MockMvcRequestBuilders.delete("/authors/9090")
                        .contentType(MediaType.APPLICATION_JSON)
        ).andExpect(MockMvcResultMatchers.status().isNoContent());
    }

    @Test
    public void testThatDeleteAuthorReturnsHttpStatus204NoContentWhenAuthorExists() throws Exception{
        AuthorEntity authorEntity = TestDataUtil.createTestAuthorA();
        AuthorEntity savedAuthor = authorService.save(authorEntity);

        mockMvc.perform(
                MockMvcRequestBuilders.delete("/authors/"+savedAuthor.getId())
                        .contentType(MediaType.APPLICATION_JSON)
        ).andExpect(MockMvcResultMatchers.status().isNoContent());
    }
}
