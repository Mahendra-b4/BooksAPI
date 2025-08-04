package com.example.book.controllers;

import com.example.book.domain.dtos.BookDto;
import com.example.book.domain.entities.BookEntity;
import com.example.book.mappers.Mapper;
import com.example.book.services.BookService;
import lombok.extern.java.Log;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@RestController
@Log
public class BookController {

    private Mapper<BookEntity, BookDto> bookMapper;
    private BookService bookService;

    public BookController(Mapper<BookEntity, BookDto> bookMapper, BookService bookService) {
        this.bookMapper = bookMapper;
        this.bookService = bookService;
    }

    @PutMapping(path = "/books/{isbn}")
    public ResponseEntity<BookDto> createUpdateBook(
            @PathVariable("isbn") String isbn,
            @RequestBody BookDto bookDto
            ){

        BookEntity book= bookMapper.mapFrom(bookDto);
        boolean bookExists = bookService.isExists(isbn);
        BookEntity savedBookEntity = bookService.createUpdateBook(isbn, book);
        BookDto savedBookDto = bookMapper.mapTo(savedBookEntity);

        if(bookExists){
            return new ResponseEntity<>(savedBookDto, HttpStatus.OK);
        }
        else {
            return new ResponseEntity<>(savedBookDto, HttpStatus.CREATED);
        }
    }

    @PatchMapping(path = "/books/{isbn}")
    public ResponseEntity<BookDto> partialUpdateBoo(@PathVariable("isbn") String isbn,
                                                    @RequestBody BookDto bookDto){
        if(!bookService.isExists(isbn)){
            return new ResponseEntity<>(HttpStatus.NOT_FOUND);
        }
        BookEntity bookEntity = bookMapper.mapFrom(bookDto);

        BookEntity updatedBook = bookService.partialUpdateBook(isbn, bookEntity);

        return new ResponseEntity<>(bookMapper.mapTo(updatedBook), HttpStatus.OK);
    }

//    @GetMapping(path = "/books")
//    public List<BookDto> listBooks(){
//        List<BookEntity> books = bookService.findAll();
//        return books.stream()
//                .map(bookMapper::mapTo)
//                .collect(Collectors.toList());
//    }

    @GetMapping(path = "/books")
    public Page<BookDto> listBooks(Pageable pageable){
        Page<BookEntity> booksAll = bookService.findAll(pageable);

        return booksAll.map(bookMapper::mapTo);
    }

    @GetMapping(path = "/books/{isbn}")
    public ResponseEntity<BookDto> getBookById(@PathVariable("isbn") String isbn){
        Optional<BookEntity> foundBook = bookService.findById(isbn);

        return foundBook.map(bookEntity -> {
            BookDto bookDto = bookMapper.mapTo(bookEntity);
            System.out.println("name = "+bookDto.getTitle());
            return new ResponseEntity<>(bookDto, HttpStatus.OK);
        }).orElse(new ResponseEntity<>(HttpStatus.NOT_FOUND));
    }

    @DeleteMapping(path = "/books/{isbn}")
    public ResponseEntity deleteBook(@PathVariable("isbn") String isbn){
        bookService.deleteBook(isbn);

        return new ResponseEntity(HttpStatus.NO_CONTENT);
    }

//    @GetMapping(path = "/books")
//    public BookEntity retreveBook(){
//        return BookEntity.builder()
//                .isbn("123-34-456-67-789")
//                .title("Ramayanam")
////                .authorEntity("Valmiki")
//                .yearPublished("1999")
//                .build();
//    }
//
//    @PostMapping(path = "/books")
//    public BookEntity createBook(@RequestBody final BookEntity bookEntity){
//        log.info("Got Book: "+ bookEntity.toString());
//        return bookEntity;
//    }
}
