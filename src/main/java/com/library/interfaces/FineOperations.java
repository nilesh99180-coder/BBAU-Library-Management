
package com.library.interfaces;

import java.sql.SQLException;
import java.util.List;

import com.library.model.FineRecord;
import com.library.model.FineSummary;

public interface FineOperations {

    FineSummary getFineSummary() throws SQLException;

    List<FineRecord> getAllFineRecords() throws SQLException;

    boolean collectFine(int transactionId) throws SQLException;
}
