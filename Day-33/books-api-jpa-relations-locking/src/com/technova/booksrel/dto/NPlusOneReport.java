package com.technova.booksrel.dto;

public record NPlusOneReport(
        int bookCount,
        long nPlusOneSqlStatements,
        long fetchJoinSqlStatements,
        long queriesSaved
) {
}
