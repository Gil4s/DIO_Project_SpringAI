package dio.budgeting.application.output;

import java.util.Map;

public record FinancialSummaryOutput(
        Map<String, Double> totalByCategory,
        double grandTotal,
        int totalTransactions
) {
}
