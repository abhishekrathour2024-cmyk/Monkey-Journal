
package com.ApniCompany.MonkeyJournal.exceptions;

public class JournalEntryNotFoundException extends RuntimeException {

    public JournalEntryNotFoundException() {
        super("Journal entry not found.");
    }
}
