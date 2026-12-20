package org.example.contract.common.error;

public class CaseNumberAlreadyExistsException extends RuntimeException{
    public CaseNumberAlreadyExistsException(String caseNumber) {super("Case with number=" + caseNumber + " already exists");}
}

