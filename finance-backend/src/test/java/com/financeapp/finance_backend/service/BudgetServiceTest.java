
package com.financeapp.finance_backend.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.when;

import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.financeapp.finance_backend.enums.TransactionType;
import com.financeapp.finance_backend.exception.ResourceNotFoundException;
import com.financeapp.finance_backend.model.Budget;
import com.financeapp.finance_backend.model.User;
import com.financeapp.finance_backend.repository.BudgetRepository;
import com.financeapp.finance_backend.repository.TransactionRepository;
import com.financeapp.finance_backend.repository.UserRepository;

@ExtendWith(MockitoExtension.class)
class BudgetServiceTest {

    @Mock
    private BudgetRepository budgetRepository;

    @Mock
    private UserRepository userRepository;

    @Mock
    private TransactionRepository transactionRepository;

    @InjectMocks
    private BudgetService budgetService;

    @Test
    void getBudgetForMonth_shouldReturnBudgetDetails() {

        // Arrange
        User user = new User();
        user.setId(1L);

        Budget budget = new Budget();
        budget.setId(10L);
        budget.setUser(user);
        budget.setMonth(12);
        budget.setYear(2026);
        budget.setAmount(10000.0);

        when(budgetRepository.findByUserIdAndMonthAndYear(1L, 12, 2026))
                .thenReturn(Optional.of(budget));

        when(transactionRepository.sumAmountByUserAndTypeAndDateRange(
                1L, TransactionType.EXPENSE,
                java.time.LocalDate.of(2026, 12, 1),
                java.time.LocalDate.of(2026, 12, 31)))
                .thenReturn(3000.0);

        // Act
        var result = budgetService.getBudgetForMonth(1L, 12, 2026);

        // Assert
        assertEquals(10L, result.getId());
        assertEquals(10000.0, result.getAmount());
        assertEquals(3000.0, result.getTotalExpense());
        assertEquals(7000.0, result.getRemaining());
        assertEquals(30.0, result.getUsedPercentage());
        assertEquals("SAFE", result.getStatus());
    }

    @Test
void getBudgetForMonth_shouldThrowExceptionWhenBudgetNotFound() {

    // Arrange
    when(budgetRepository.findByUserIdAndMonthAndYear(1L, 12, 2026))
            .thenReturn(Optional.empty());

    // Act & Assert
    assertThrows(
            ResourceNotFoundException.class,
            () -> budgetService.getBudgetForMonth(1L, 12, 2026)
    );
}
}
