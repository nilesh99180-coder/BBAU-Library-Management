
package com.library.model;

import java.sql.Date;

public class TransactionRecord {

    private int transactionId;
    private String studentName;
    private String rollNumber;
    private String bookTitle;
    private Date issueDate;
    private Date returnDate;
    private String status;

    public TransactionRecord(int transactionId, String studentName,
            String rollNumber, String bookTitle, Date issueDate,
            Date returnDate, String status) {

        this.transactionId = transactionId;
        this.studentName = studentName;
        this.rollNumber = rollNumber;
        this.bookTitle = bookTitle;
        this.issueDate = issueDate;
        this.returnDate = returnDate;
        this.status = status;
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

    public Date getReturnDate() {
        return returnDate;
    }

    public String getStatus() {
        return status;
    }
}
