package dio.budgeting.domain;

import lombok.Getter;

import java.time.LocalDateTime;

@Getter
public class Transaction {
    private final TransactionId id;
    private final String description;
    private final long amount;
    private final Category category;
    private final LocalDateTime createdAt;

    public static final long MAX_AMOUNT = 1_000_000L; // R$ 10.000,00 (em centavos)

    public Transaction(String description, long amount, Category category) {
        this(new TransactionId(), description, amount, category, LocalDateTime.now());
    }

    public Transaction(TransactionId id, String description, long amount, Category category, LocalDateTime createdAt) {
        validate(description, amount, category);
        this.id = id != null ? id : new TransactionId();
        this.description = description.trim();
        this.amount = amount;
        this.category = category != null ? category : Category.OTHER;
        this.createdAt = createdAt != null ? createdAt : LocalDateTime.now();
    }

    private static void validate(String description, long amount, Category category) {
        if (description == null || description.trim().isEmpty()) {
            throw new InvalidTransactionException("A descrição da transação não pode ser vazia.");
        }
        if (amount <= 0) {
            throw new InvalidTransactionException("O valor da transação deve ser maior que zero.");
        }
        if (amount > MAX_AMOUNT) {
            throw new InvalidTransactionException("O valor da transação excede o limite máximo permitido de R$ 10.000,00.");
        }
    }
}

