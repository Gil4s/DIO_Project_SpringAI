package dio.budgeting.application;

import dio.budgeting.application.input.PersistTransactionInput;
import dio.budgeting.domain.Category;
import dio.budgeting.domain.Transaction;
import dio.budgeting.domain.TransactionRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class PersistTransactionUseCaseTest {

    private TransactionRepository repository;
    private PersistTransactionUseCase useCase;

    @BeforeEach
    void setUp() {
        repository = Mockito.mock(TransactionRepository.class);
        useCase = new PersistTransactionUseCase(repository);
    }

    @Test
    @DisplayName("Deve persistir transação e retornar o output correto")
    void should_persistTransaction_and_returnOutput() {
        var input = new PersistTransactionInput("Almoço", 4500L, Category.FOOD);
        var expectedTransaction = new Transaction("Almoço", 4500L, Category.FOOD);

        when(repository.save(any(Transaction.class))).thenReturn(expectedTransaction);

        var output = useCase.execute(input);

        assertThat(output).isNotNull();
        assertThat(output.description()).isEqualTo("Almoço");
        assertThat(output.category()).isEqualTo("FOOD");
        assertThat(output.value()).isEqualTo(45.00);

        verify(repository).save(any(Transaction.class));
    }
}
