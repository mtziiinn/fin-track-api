package com.fintrack.controller;

import com.fintrack.dto.request.DepositRequest;
import com.fintrack.dto.request.GoalRequest;
import com.fintrack.dto.response.GoalResponse;
import com.fintrack.entity.User;
import com.fintrack.service.GoalService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/goals")
@RequiredArgsConstructor
public class GoalController {

    private final GoalService goalService;

    @GetMapping
    public ResponseEntity<Page<GoalResponse>> findAll(
            @AuthenticationPrincipal User user,
            @PageableDefault(size = 10, sort = "createdAt", direction = Sort.Direction.DESC) Pageable pageable
    ) {
        return ResponseEntity.ok(goalService.findAll(user, pageable));
    }

    @GetMapping("/{id}")
    public ResponseEntity<GoalResponse> findById(
            @AuthenticationPrincipal User user,
            @PathVariable Long id
    ) {
        return ResponseEntity.ok(goalService.findById(user, id));
    }

    @PostMapping
    public ResponseEntity<GoalResponse> create(
            @AuthenticationPrincipal User user,
            @Valid @RequestBody GoalRequest request
    ) {
        return ResponseEntity.status(HttpStatus.CREATED).body(goalService.create(user, request));
    }

    @PutMapping("/{id}")
    public ResponseEntity<GoalResponse> update(
            @AuthenticationPrincipal User user,
            @PathVariable Long id,
            @Valid @RequestBody GoalRequest request
    ) {
        return ResponseEntity.ok(goalService.update(user, id, request));
    }

    @PatchMapping("/{id}/deposit")
    public ResponseEntity<GoalResponse> deposit(
            @AuthenticationPrincipal User user,
            @PathVariable Long id,
            @Valid @RequestBody DepositRequest request
    ) {
        return ResponseEntity.ok(goalService.deposit(user, id, request));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(
            @AuthenticationPrincipal User user,
            @PathVariable Long id
    ) {
        goalService.delete(user, id);
        return ResponseEntity.noContent().build();
    }
}
