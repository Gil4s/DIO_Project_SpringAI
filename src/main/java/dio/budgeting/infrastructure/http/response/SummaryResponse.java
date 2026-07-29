package dio.budgeting.infrastructure.http.response;

import dio.budgeting.application.output.FinancialSummaryOutput;

import java.util.Map;

public record SummaryResponse(Map<String, Double> totalByCategory, double grandTotal, int totalTransactions) {
    public static SummaryResponse from(FinancialSummaryOutput output) {
        return new SummaryResponse(output.totalByCategory(), output.grandTotal(), output.totalTransactions());
    }
}
