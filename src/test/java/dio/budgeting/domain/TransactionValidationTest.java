package dio.budgeting.domain;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class TransactionValidationTest {

    @Test
    @DisplayName("Deve criar transação válida com sucesso")
    void should_createValidTransaction() {
        var transaction = new Transaction("Supermercado", 15000L, Category.GROCERIES);

        assertThat(transaction.getId()).isNotNull();
        assertThat(transaction.getDescription()).isEqualTo("Supermercado");
        assertThat(transaction.getAmount()).isEqualTo(15000L);
        assertThat(transaction.getCategory()).isEqualTo(Category.GROCERIES);
        assertThat(transaction.getCreatedAt()).isNotNull();
    }

    @Test
    @DisplayName("Deve lançar exceção quando o valor for menor ou igual a zero")
    void should_throwException_when_amountIsZeroOrNegative() {
        assertThatThrownBy(() -> new Transaction("Compra", 0L, Category.FOOD))
                .isInstanceOf(InvalidTransactionException.class)
                .hasMessageContaining("maior que zero");

        assertThatThrownBy(() -> new Transaction("Compra", -100L, Category.FOOD))
                .isInstanceOf(InvalidTransactionException.class)
                .hasMessageContaining("maior que zero");
    }

    @Test
    @DisplayName("Deve lançar exceção quando a descrição for nula ou vazia")
    void should_throwException_when_descriptionIsEmpty() {
        assertThatThrownBy(() -> new Transaction("", 1000L, Category.FOOD))
                .isInstanceOf(InvalidTransactionException.class)
                .hasMessageContaining("não pode ser vazia");

        assertThatThrownBy(() -> new Transaction("   ", 1000L, Category.FOOD))
                .isInstanceOf(InvalidTransactionException.class)
                .hasMessageContaining("não pode ser vazia");

        assertThatThrownBy(() -> new Transaction(null, 1000L, Category.FOOD))
                .isInstanceOf(InvalidTransactionException.class)
                .hasMessageContaining("não pode ser vazia");
    }

    @Test
    @DisplayName("Deve lançar exceção quando o valor exceder o limite máximo")
    void should_throwException_when_amountExceedsLimit() {
        assertThatThrownBy(() -> new Transaction("Carro novo", 1_000_001L, Category.AUTO))
                .isInstanceOf(InvalidTransactionException.class)
                .hasMessageContaining("excede o limite máximo");
    }
}
