package com.bookstore.bookstores.controller;


import com.bookstore.bookstores.dto.request.SachRequest;
import com.bookstore.bookstores.dto.request.SachUpdateRequest;
import com.bookstore.bookstores.dto.response.SachResponse;
import com.bookstore.bookstores.service.ISachService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/sach")

public class SachController {

    private final ISachService sachService;
    public SachController(ISachService sachService) {
        this.sachService = sachService;
    }

    @GetMapping
    public ResponseEntity<List<SachResponse>> findAll()  {
        return ResponseEntity.ok(sachService.danhSachSach());
    }


    @PostMapping
    public ResponseEntity<?> themSach(@Valid @RequestBody SachRequest sachRequest) {
    return ResponseEntity.status(HttpStatus.CREATED).body(sachService.themSach(sachRequest)) ;
    }

    @GetMapping("/{id}")
    public ResponseEntity <?> timIdSach(@PathVariable Long id) {
        return ResponseEntity.ok(sachService.timIdSach(id)) ;
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> capNhatSach(@PathVariable Long id, @RequestBody SachUpdateRequest sachUpdateRequest) {
        return ResponseEntity.ok(sachService.capNhatSach(id, sachUpdateRequest)) ;
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> xoaSach(@PathVariable Long id) {
        sachService.xoaSach(id);
        return ResponseEntity.noContent().build();
    }
}
