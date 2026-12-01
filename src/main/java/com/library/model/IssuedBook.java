
package com.library.model;

import java.sql.Date;

public class IssuedBook {

    private int transactionId;
    private String title;
    private String author;
    private Date issueDate;
    private Date dueDate;
    private Date returnDate;
    private String status;
    private int lateDays;

    public IssuedBook(int transactionId, String title, String author,
            Date issueDate, Date dueDate, Date returnDate,
            String status, int lateDays) {

        this.transactionId = transactionId;
        this.title = title;
        this.author = author;
        this.issueDate = issueDate;
        this.dueDate = dueDate;
        this.returnDate = returnDate;
        this.status = status;
        this.lateDays = lateDays;
    }

    public int getTransactionId() {
        return transactionId;
    }

    public String getTitle() {
        return title;
    }

    public String getAuthor() {
        return author;
    }

    public Date getIssueDate() {
        return issueDate;
    }

    public Date getDueDate() {
        return dueDate;
    }

    public Date getReturnDate() {
        return returnDate;
    }

    public String getStatus() {
        return status;
    }

    public int getLateDays() {
        return lateDays;
    }

    public int getFine() {
        return lateDays * 10;
    }
}
