/**
 * @author Kumar.Kunal
 * File: ContractAuditException.java
 * Project: ClearPact
 * Year: 2027
 */
package com.clearpact.exception;

public class ContractAuditException extends RuntimeException {

    public ContractAuditException(String message) {
        super(message);
    }

    public ContractAuditException(String message, Throwable cause) {
        super(message, cause);
    }
}
