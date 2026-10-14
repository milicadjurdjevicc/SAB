package rs.ac.bg.etf.sab.student;

import rs.ac.bg.etf.sab.operations.GeneralOperations;

import java.sql.*;

public class dm220049_GeneralOperations implements GeneralOperations {

    @Override
    public void eraseAll() {

        Connection conn = DB.getInstance().getConnection();
        try {
            Statement stmt = conn.createStatement();
            stmt.execute("delete from pripada");
            stmt.execute("delete from ima");
            stmt.execute("delete from ocena");
            stmt.execute("delete from lista");
            stmt.execute("delete from oznaka");
            stmt.execute("delete from film");
            stmt.execute("delete from zanr");
            stmt.execute("delete from ocena");
            stmt.execute("delete from korisnik");
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }
}
