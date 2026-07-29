package dio.budgeting.application;

import dio.budgeting.application.output.FinancialSummaryOutput;
import dio.budgeting.domain.Transaction;
import dio.budgeting.domain.TransactionRepository;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class GetFinancialSummaryUseCase {
    private final TransactionRepository transactionRepository;

    public GetFinancialSummaryUseCase(TransactionRepository transactionRepository) {
        this.transactionRepository = transactionRepository;
    }

    @Tool(name = "get-financial-summary", description = "Retorna um resumo financeiro com total de gastos agrupados por categoria e total geral")
    public FinancialSummaryOutput execute() {
        List<Transaction> transactions = transactionRepository.findAll();

        Map<String, Double> totalByCategory = transactions.stream()
                .collect(Collectors.groupingBy(
                        t -> t.getCategory().name(),
                        Collectors.summingDouble(t -> toReais(t.getAmount()))
                ));

        double grandTotal = transactions.stream()
                .mapToDouble(t -> toReais(t.getAmount()))
                .sum();

        return new FinancialSummaryOutput(
                totalByCategory,
                BigDecimal.valueOf(grandTotal).setScale(2, RoundingMode.HALF_UP).doubleValue(),
                transactions.size()
        );
    }

    private double toReais(long amountInCents) {
        return BigDecimal.valueOf(amountInCents)
                .divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_UP)
                .doubleValue();
    }
}
