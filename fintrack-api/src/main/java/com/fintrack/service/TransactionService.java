package com.fintrack.service;

import com.fintrack.dto.request.TransactionRequest;
import com.fintrack.dto.response.TransactionResponse;
import com.fintrack.entity.Transaction;
import com.fintrack.entity.User;
import com.fintrack.enums.Category;
import com.fintrack.enums.TransactionType;
import com.fintrack.exception.ResourceNotFoundException;
import com.fintrack.repository.TransactionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;

@Service
@RequiredArgsConstructor
public class TransactionService {

    private final TransactionRepository transactionRepository;

    public Page<TransactionResponse> findAll(
            User user,
            TransactionType type,
            Category category,
            LocalDate startDate,
            LocalDate endDate,
            Pageable pageable
    ) {
        return transactionRepository
                .findAllByUserIdWithFilters(user.getId(), type, category, startDate, endDate, pageable)
                .map(TransactionResponse::from);
    }

    public TransactionResponse findById(User user, Long id) {
        Transaction transaction = transactionRepository.findByIdAndUserId(id, user.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Transaction", id));
        return TransactionResponse.from(transaction);
    }

    @Transactional
    public TransactionResponse create(User user, TransactionRequest request) {
        Transaction transaction = Transaction.builder()
                .description(request.description())
                .amount(request.amount())
                .type(request.type())
                .category(request.category())
                .transactionDate(request.transactionDate())
                .notes(request.notes())
                .user(user)
                .build();

        return TransactionResponse.from(transactionRepository.save(transaction));
    }

    @Transactional
    public TransactionResponse update(User user, Long id, TransactionRequest request) {
        Transaction transaction = transactionRepository.findByIdAndUserId(id, user.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Transaction", id));

        transaction.setDescription(request.description());
        transaction.setAmount(request.amount());
        transaction.setType(request.type());
        transaction.setCategory(request.category());
        transaction.setTransactionDate(request.transactionDate());
        transaction.setNotes(request.notes());

        return TransactionResponse.from(transactionRepository.save(transaction));
    }

    @Transactional
    public void delete(User user, Long id) {
        Transaction transaction = transactionRepository.findByIdAndUserId(id, user.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Transaction", id));
        transactionRepository.delete(transaction);
    }
}
