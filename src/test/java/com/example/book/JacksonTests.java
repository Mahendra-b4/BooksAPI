package com.example.book;

import com.example.book.domain.entities.BookEntity;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

public class JacksonTests {

//    @Test
//    public void testThatObjectMapperCanCreateJsonFromJavaObject() throws JsonProcessingException {
//        ObjectMapper objectMapper = new ObjectMapper();
//        BookEntity bookEntity = BookEntity.builder()
//                .isbn("123-34-456-67-789")
//                .title("Ramayanam")
////                .author("Valmiki")
//                .yearPublished("1999")
//                .build();
//
//        String result = objectMapper.writeValueAsString(bookEntity);
//        assertThat(result).isEqualTo("{\"isbn\":\"123-34-456-67-789\",\"title\":\"Ramayanam\",\"author\":\"Valmiki\",\"year\":\"1999\"}");
//    }

//    @Test
//    public void testThatObjectMapperCanCreateJavaObjectFromJson() throws JsonProcessingException {
//        ObjectMapper objectMapper = new ObjectMapper();
//        String json = "{\"foo\":\"bar\",\"isbn\":\"123-34-456-67-789\",\"title\":\"Ramayanam\",\"author\":\"Valmiki\",\"year\":\"1999\"}";
//        BookEntity bookEntity = BookEntity.builder()
//                .isbn("123-34-456-67-789")
//                .title("Ramayanam")
//                .author("Valmiki")
//                .yearPublished("1999")
//                .build();
//
//        BookEntity result = objectMapper.readValue(json, BookEntity.class);
//        assertThat(result).isEqualTo(bookEntity);
//    }
}
