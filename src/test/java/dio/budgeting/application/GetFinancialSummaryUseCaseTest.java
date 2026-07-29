package dio.budgeting.application;

import dio.budgeting.domain.Category;
import dio.budgeting.domain.Transaction;
import dio.budgeting.domain.TransactionRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

class GetFinancialSummaryUseCaseTest {

    private TransactionRepository repository;
    private GetFinancialSummaryUseCase useCase;

    @BeforeEach
    void setUp() {
        repository = Mockito.mock(TransactionRepository.class);
        useCase = new GetFinancialSummaryUseCase(repository);
    }

    @Test
    @DisplayName("Deve calcular o resumo financeiro agrupado por categoria")
    void should_calculateFinancialSummaryCorrectly() {
        var t1 = new Transaction("Mercado", 10000L, Category.GROCERIES);
        var t2 = new Transaction("Feira", 5000L, Category.GROCERIES);
        var t3 = new Transaction("Remédio", 3000L, Category.PHARMA);

        when(repository.findAll()).thenReturn(List.of(t1, t2, t3));

        var summary = useCase.execute();

        assertThat(summary).isNotNull();
        assertThat(summary.totalTransactions()).isEqualTo(3);
        assertThat(summary.grandTotal()).isEqualTo(180.00);
        assertThat(summary.totalByCategory()).containsEntry("GROCERIES", 150.00);
        assertThat(summary.totalByCategory()).containsEntry("PHARMA", 30.00);
    }

    @Test
    @DisplayName("Deve retornar resumo zerado quando não houver transações")
    void should_returnEmptySummary_when_noTransactions() {
        when(repository.findAll()).thenReturn(List.of());

        var summary = useCase.execute();

        assertThat(summary).isNotNull();
        assertThat(summary.totalTransactions()).isEqualTo(0);
        assertThat(summary.grandTotal()).isEqualTo(0.0);
        assertThat(summary.totalByCategory()).isEmpty();
    }
}
