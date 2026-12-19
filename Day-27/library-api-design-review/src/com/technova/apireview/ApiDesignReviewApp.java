package com.technova.apireview;

import java.util.List;
import java.util.Set;
import java.util.regex.Pattern;

/**
 * Day 27: School Library REST API Design Review & 10-Endpoint Anti-Pattern Auditor.
 */
public final class ApiDesignReviewApp {

    private static final Pattern VERB_IN_PATH = Pattern.compile(
            "(?i)/(deletebook|getallstudents|createnewbook|updateloanstatus|book_list|returnbook|all|extend|search|pay)(/|$)"
    );
    private static final Set<String> VALID_METHODS = Set.of("GET", "POST", "PUT", "PATCH", "DELETE");

    public record EndpointCritique(
            int number,
            String badMethod,
            String badUri,
            String flawSummary,
            String fixedMethod,
            String fixedUri,
            int fixedStatus
    ) {
        public boolean fixedPassesRestLint() {
            if (!VALID_METHODS.contains(fixedMethod)) {
                return false;
            }
            if (!fixedUri.startsWith("/api/v1/")) {
                return false;
            }
            if (VERB_IN_PATH.matcher(fixedUri).find()) {
                return false;
            }
            String withoutParams = fixedUri.replaceAll("\\{[^}]+}", "");
            return withoutParams.equals(withoutParams.toLowerCase()) && !withoutParams.contains("_");
        }
    }

    public static List<EndpointCritique> allCritiques() {
        return List.of(
                new EndpointCritique(1, "GET", "/deleteBook?id=5",
                        "Safe GET mutates state + verb + query ID", "DELETE", "/api/v1/books/5", 204),
                new EndpointCritique(2, "POST", "/getAllStudents",
                        "POST for read + verb in URI", "GET", "/api/v1/students", 200),
                new EndpointCritique(3, "POST", "/books/createNewBook",
                        "Redundant verb createNewBook", "POST", "/api/v1/books", 201),
                new EndpointCritique(4, "GET", "/updateLoanStatus?loanId=9&status=RETURNED",
                        "GET mutation + verb + query payload", "PATCH", "/api/v1/loans/9", 200),
                new EndpointCritique(5, "GET", "/api/v1/Book_List",
                        "Mixed case + snake_case + _List suffix", "GET", "/api/v1/books", 200),
                new EndpointCritique(6, "POST", "/students/12/returnBook?bookId=3",
                        "RPC verb returnBook instead of loan resource", "PATCH", "/api/v1/loans/{loanId}", 200),
                new EndpointCritique(7, "DELETE", "/books/all/confirm",
                        "Unsafe bulk wipe + non-REST action", "DELETE", "/api/v1/books/{id}", 204),
                new EndpointCritique(8, "PUT", "/loans/45/extend?days=7",
                        "Verb /extend + PUT for partial + wrong 200", "PATCH", "/api/v1/loans/45", 200),
                new EndpointCritique(9, "POST", "/books/search",
                        "POST for search + 200 error wrapper", "GET", "/api/v1/books", 200),
                new EndpointCritique(10, "PATCH", "/fines/pay?fineId=8&amount=50",
                        "Verb /pay + query params + missing 201", "POST", "/api/v1/fines/8/payments", 201)
        );
    }

    public static void main(String[] args) {
        System.out.println("====================================================================================");
        System.out.println("  DAY 27: SCHOOL LIBRARY REST API DESIGN REVIEW & 10 BAD ENDPOINTS CRITIQUE");
        System.out.println("====================================================================================\n");

        System.out.println("=== 1. School Library REST API Resource Summary (5 Resources) ===");
        System.out.println("  /api/v1/books                 -> GET (200), POST (201+Loc), GET/PUT/PATCH/{id} (200), DELETE/{id} (204)");
        System.out.println("  /api/v1/authors/{id}/books    -> GET (200), POST (201+Location)");
        System.out.println("  /api/v1/students              -> GET/POST (200/201), GET /{id}/loans (200)");
        System.out.println("  /api/v1/loans                 -> POST (201+Location), PATCH /{id} (200 or 409)");
        System.out.println("  /api/v1/fines                 -> GET (200), POST /{id}/payments (201+Location)");

        System.out.println("\n=== 2. 10 Bad Endpoints Critiqued & Fixed (Automated REST Lint Check) ===");
        int passed = 0;
        for (EndpointCritique c : allCritiques()) {
            boolean ok = c.fixedPassesRestLint();
            if (ok) {
                passed++;
            }
            System.out.printf("  #%02d BAD : %-6s %-42s [%s]%n",
                    c.number(), c.badMethod(), c.badUri(), c.flawSummary());
            System.out.printf("      FIX : %-6s %-42s -> HTTP %d  [%s]%n",
                    c.fixedMethod(), c.fixedUri(), c.fixedStatus(), ok ? "REST-OK" : "FAIL");
        }

        System.out.println("\n====================================================================================");
        System.out.printf("  AUDIT COMPLETE: %d/10 Bad Endpoints Critiqued & Verified RESTful%n", passed);
        System.out.println("====================================================================================");
    }
}
