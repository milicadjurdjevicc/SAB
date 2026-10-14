package rs.ac.bg.etf.sab.student;

import rs.ac.bg.etf.sab.operations.GenresOperations;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class dm220049_GenresOperations implements GenresOperations {
    @Override
    public Integer addGenre(String s) {
        Connection conn = DB.getInstance().getConnection();
        try{
            //proverava da li postoji vec zanr sa tim nazivom
            try (PreparedStatement ps = conn.prepareStatement("select * from Zanr where naziv = ?"))
            {   ps.setString(1, s);
                ResultSet rs = ps.executeQuery();
                if (rs.next()){
                    return null;
                }
            }
            try (PreparedStatement ps1 = conn.prepareStatement("insert into Zanr (Naziv) values (?)", Statement.RETURN_GENERATED_KEYS)){
                ps1.setString(1, s);
                ps1.executeUpdate();
                ResultSet rs = ps1.getGeneratedKeys();
                if (rs.next()){
                    return rs.getInt(1);
                }
            }
        } catch (SQLException e) {
            return null;
        }
        return null;
    }

    @Override
    public Integer updateGenre(Integer integer, String s) {
        Connection conn = DB.getInstance().getConnection();
        try{
            //provera da li postoji zanr
            try (PreparedStatement ps = conn.prepareStatement("select * from Zanr where ID = ?")) {
                ps.setInt(1, integer);
                ResultSet rs = ps.executeQuery();
                if (!rs.next()) {
                    return null;
                }
            }
            try(PreparedStatement ps= conn.prepareStatement("update Zanr set Naziv = ? where ID = ?")){
                ps.setString(1, s);
                ps.setInt(2, integer);
                if (ps.executeUpdate()>0) return integer;
            }
        }
        catch (SQLException e) {
            return null;
        }
        return null;
    }

    @Override
    public Integer removeGenre(Integer integer) {
        Connection conn = DB.getInstance().getConnection();
        try{
            conn.setAutoCommit(false);
            try (PreparedStatement ps = conn.prepareStatement("select * from Zanr where ID = ?")){
                ps.setInt(1, integer);
                ResultSet rs = ps.executeQuery();
                if (!rs.next()){
                    conn.setAutoCommit(true);
                    return null;
                }
            } catch (SQLException e) {
                conn.setAutoCommit(true);
                return null;
            }
            //prvo izbacivanje iz tabele pripada koja ima referencu na zanr
            try(PreparedStatement ps = conn.prepareStatement("delete from  Pripada  where ID_zanra = ?")){
                ps.setInt(1, integer);
                if (ps.executeUpdate()<0){
                    conn.setAutoCommit(true);
                    return null;
                }
            }
            try(PreparedStatement ps = conn.prepareStatement("delete from  Zanr  where ID = ?")){
                ps.setInt(1, integer);
                if (ps.executeUpdate()>0) {
                    conn.commit();
                    conn.setAutoCommit(true);
                    return integer;
                }
            }
            conn.setAutoCommit(true);
        }
        catch (SQLException e) {
            return null;
        }
        return null;
    }

    @Override
    public boolean doesGenreExist(String s) {
        Connection conn = DB.getInstance().getConnection();
        try (PreparedStatement ps = conn.prepareStatement("select * from Zanr where Naziv = ?")){
            ps.setString(1, s);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                return true;
            }
        }
        catch (SQLException e){
            return false;
        }
        return false;
    }

    @Override
    public Integer getGenreId(String s) {
        Connection conn = DB.getInstance().getConnection();
        try (PreparedStatement ps = conn.prepareStatement("select * from Zanr where Naziv = ?")){
            ps.setString(1, s);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                return rs.getInt(1);
            }
        }
        catch (SQLException e){
            return null;
        }
        return null;
    }

    @Override
    public List<Integer> getAllGenreIds() {
        Connection conn = DB.getInstance().getConnection();
        List<Integer> ids = new ArrayList<>();
        try (PreparedStatement ps = conn.prepareStatement("select ID from Zanr")){
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                ids.add(rs.getInt(1));
            }
        }
        catch (SQLException e){
            return null;
        }
        return ids;
    }
}
