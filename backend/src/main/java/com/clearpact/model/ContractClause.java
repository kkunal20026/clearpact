/**
 * @author Kumar.Kunal
 * File: ContractClause.java
 * Project: ClearPact
 * Year: 2027
 */
package com.clearpact.model;

public record ContractClause(
        String clauseId,
        int clauseNumber,
        String heading,
        int pageNumber,
        String text
) {
}
