
package com.library.model;

import java.sql.Date;

public class OverdueBook {

    private int transactionId;
    private String studentName;
    private String rollNumber;
    private String bookTitle;
    private Date issueDate;
    private int overdueDays;

    public OverdueBook(int transactionId, String studentName,
            String rollNumber, String bookTitle,
            Date issueDate, int overdueDays) {

        this.transactionId = transactionId;
        this.studentName = studentName;
        this.rollNumber = rollNumber;
        this.bookTitle = bookTitle;
        this.issueDate = issueDate;
        this.overdueDays = overdueDays;
    }

    public int getTransactionId() {
        return transactionId;
    }

    public String getStudentName() {
        return studentName;
    }

    public String getRollNumber() {
        return rollNumber;
    }

    public String getBookTitle() {
        return bookTitle;
    }

    public Date getIssueDate() {
        return issueDate;
    }

    public int getOverdueDays() {
        return overdueDays;
    }

    public double getEstimatedFine() {
        return overdueDays * 10.0;
    }
}
