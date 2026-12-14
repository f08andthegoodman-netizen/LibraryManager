package com.library.model;

public class Magazine extends LibraryItem {
    private int issueNumber;

    public Magazine(String id, String title, int year, int issueNumber) {
        super(id, title, year);
        setIssueNumber(issueNumber);
    }

    public int getIssueNumber() {
        return issueNumber;
    }

    public void setIssueNumber(int issueNumber) {
        if (issueNumber <= 0) {
            throw new IllegalArgumentException("Issue number must be positive.");
        }
        this.issueNumber = issueNumber;
    }

    @Override
    public String getDetails() {
        return String.format(
                "Magazine [ID: %s]\nTitle: %s\nYear: %d\nIssue #: %d",
                getId(), getTitle(), getYear(), issueNumber
        );
    }
}