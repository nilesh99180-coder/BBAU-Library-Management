
package com.library.interfaces;

import java.sql.SQLException;
import java.util.List;

import com.library.model.OverdueBook;

public interface ReportOperations {

    List<OverdueBook> getOverdueBooks() throws SQLException;

}
