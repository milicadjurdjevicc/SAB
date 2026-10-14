package rs.ac.bg.etf.sab.student;

import rs.ac.bg.etf.sab.operations.MoviesOperations;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class dm220049_MoviesOperations implements MoviesOperations {
    @Override
    public Integer addMovie(String s, Integer integer, String s1) {
        Connection conn = DB.getInstance().getConnection();
        try{
            conn.setAutoCommit(false);
            int id_filma = 0;
            //ubacivanje u tabelu film
            try (PreparedStatement ps = conn.prepareStatement("insert into Film (Naziv, Reziser) values (?, ?)", Statement.RETURN_GENERATED_KEYS)){
                ps.setString(1, s);
                ps.setString(2, s1);
                ps.executeUpdate();
                ResultSet rs = ps.getGeneratedKeys();
                if (rs.next()){
                    id_filma =  rs.getInt(1);
                }
                else{
                    conn.setAutoCommit(true);
                    return null;
                }
            }
            //ubacivanje u tabelu pripada
            try (PreparedStatement ps = conn.prepareStatement("insert into pripada (ID_filma , ID_zanra) values (?, ?)", Statement.RETURN_GENERATED_KEYS)){
                ps.setInt(1, id_filma);
                ps.setInt(2, integer);
                ps.executeUpdate();
                ResultSet rs = ps.getGeneratedKeys();
                if (rs.next()){
                    conn.commit();
                    conn.setAutoCommit(true);
                    return id_filma;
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
    public Integer updateMovieTitle(Integer integer, String s) {
        Connection conn = DB.getInstance().getConnection();
        try{
            try(PreparedStatement ps = conn.prepareStatement("select ID from Film where ID = ?")){
                ps.setInt(1, integer);
                ResultSet rs = ps.executeQuery();
                if (!rs.next()){
                    return null;
                }
            }
            try(PreparedStatement ps = conn.prepareStatement("update Film set naziv = ? where ID = ?")){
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
    public Integer addGenreToMovie(Integer integer, Integer integer1) {
        Connection conn = DB.getInstance().getConnection();
        try{
            //provera da li zanr postoji
            try(PreparedStatement ps = conn.prepareStatement("select ID from Zanr where ID = ?")){
                ps.setInt(1, integer1);
                ResultSet rs = ps.executeQuery();
                if (!rs.next()){
                    return null;
                }
            }
            //provera da li film postoji
            try(PreparedStatement ps = conn.prepareStatement("select ID from Film where ID = ?")){
                ps.setInt(1, integer);
                ResultSet rs = ps.executeQuery();
                if (!rs.next()){
                    return null;
                }
            }
            //provera da li film vec pripada zanru
            try(PreparedStatement ps = conn.prepareStatement("select * from pripada where ID_zanra = ? and ID_filma = ?")){
                ps.setInt(1, integer1);
                ps.setInt(2, integer);
                ResultSet rs = ps.executeQuery();
                if (rs.next()) return null;
            }
            try(PreparedStatement ps = conn.prepareStatement("insert into pripada (ID_zanra, ID_filma) values(?, ?)")){
                ps.setInt(1, integer1);
                ps.setInt(2, integer);
                if (ps.executeUpdate()>0) return integer;
            }
        }
        catch(SQLException e){
            return null;
        }
        return null;
    }

    @Override
    public Integer removeGenreFromMovie(Integer integer, Integer integer1) {
        Connection conn = DB.getInstance().getConnection();
        try{
            //provera da li zanr postoji
            try(PreparedStatement ps = conn.prepareStatement("select ID from Zanr where ID = ?")){
                ps.setInt(1, integer1);
                ResultSet rs = ps.executeQuery();
                if (!rs.next()){
                    return null;
                }
            }
            //provera da li film postoji
            try(PreparedStatement ps = conn.prepareStatement("select ID from Film where ID = ?")){
                ps.setInt(1, integer);
                ResultSet rs = ps.executeQuery();
                if (!rs.next()){
                    return null;
                }
            }
            //provera da li film pripada zanru
            try(PreparedStatement ps = conn.prepareStatement("select * from pripada where ID_zanra = ? and ID_filma = ?")){
                ps.setInt(1, integer1);
                ps.setInt(2, integer);
                ResultSet rs = ps.executeQuery();
                if (!rs.next()) return null;
            }
            try(PreparedStatement ps = conn.prepareStatement("delete from pripada where ID_filma = ? and ID_zanra = ?")){
                ps.setInt(1, integer);
                ps.setInt(2, integer1);
                if (ps.executeUpdate()>0) return integer;
            }
        }
        catch(SQLException e){
            return null;
        }
        return null;
    }

    @Override
    public Integer updateMovieDirector(Integer integer, String s) {
        Connection conn = DB.getInstance().getConnection();
        try{
            try(PreparedStatement ps = conn.prepareStatement("select ID from Film where ID = ?")){
                ps.setInt(1, integer);
                ResultSet rs = ps.executeQuery();
                if (!rs.next()){
                    return null;
                }
            }
            try(PreparedStatement ps = conn.prepareStatement("update Film set reziser  = ? where ID = ?")){
                ps.setString(1, s);
                ps.setInt(2, integer);
                if (ps.executeUpdate()>0){
                    return integer;
                }
            }
        }
        catch(SQLException e){
            return null;
        }
        return null;
    }

    @Override
    public Integer removeMovie(Integer integer) {
        Connection conn = DB.getInstance().getConnection();
        try{
            conn.setAutoCommit(false);
            //prvo da proveri da li film postoji
            try(PreparedStatement ps = conn.prepareStatement("select * from Film where ID = ?")){
                ps.setInt(1, integer);
                ResultSet rs = ps.executeQuery();
                if (!rs.next()) {
                    conn.setAutoCommit(true);
                    return null;
                }
            }
            //prvo treba da se izbrise iz ocene, ima, pripada i lista
            try(PreparedStatement ps = conn.prepareStatement("delete from  Pripada  where ID_filma= ?")){
                ps.setInt(1, integer);
                if (ps.executeUpdate()<0) {
                    conn.setAutoCommit(true);
                    return null;
                }
            }
            try(PreparedStatement ps = conn.prepareStatement("delete from  ima  where ID_filma = ?")){
                ps.setInt(1, integer);
                if (ps.executeUpdate()<0) {
                    conn.setAutoCommit(true);
                    return null;
                }
            }
            try(PreparedStatement ps = conn.prepareStatement("delete from  ocena  where ID_filma = ?")){
                ps.setInt(1, integer);
                if (ps.executeUpdate()<0) {
                    conn.setAutoCommit(true);
                    return null;
                }
            }
            try(PreparedStatement ps = conn.prepareStatement("delete from lista  where ID_filma = ?")){
                ps.setInt(1, integer);
                if (ps.executeUpdate()<0) {
                    conn.setAutoCommit(true);
                    return null;
                }
            }
            //treba i film da se izbrise
            try(PreparedStatement ps = conn.prepareStatement("delete from film where ID= ?")){
                ps.setInt(1, integer);
                if (ps.executeUpdate()>0) {
                    conn.commit();
                    conn.setAutoCommit(true);
                    return integer;
                }
            }
            conn.setAutoCommit(true);
        }catch (SQLException e) {
            return null;
        }
        return null;
    }

    @Override
    public List<Integer> getMovieIds(String s, String s1) {
        Connection conn = DB.getInstance().getConnection();
        List <Integer> ids = new ArrayList<>();
        try(PreparedStatement ps = conn.prepareStatement("select ID from Film where naziv = ? and reziser = ?")){
            ps.setString(1, s);
            ps.setString(2, s1);
            ResultSet rs = ps.executeQuery();
            while (rs.next()){
                ids.add(rs.getInt(1));
            }
            return ids;
        } catch (SQLException e) {
            return null;
        }
    }

    @Override
    public List<Integer> getAllMovieIds() {
        Connection conn = DB.getInstance().getConnection();
        List<Integer> ids = new ArrayList<>();
        try(PreparedStatement ps = conn.prepareStatement("select ID from Film")){
            ResultSet rs = ps.executeQuery();
            while (rs.next()){
                ids.add(rs.getInt(1));
            }
        } catch (SQLException e) {
            return null;
        }
        return ids;
    }

    @Override
    public List<Integer> getMovieIdsByGenre(Integer integer) {
        Connection conn = DB.getInstance().getConnection();
    List <Integer> ids = new ArrayList<>();
        try(PreparedStatement ps = conn.prepareStatement("select ID_filma from pripada where ID_zanra = ?")){
            ps.setInt(1, integer);
            ResultSet rs = ps.executeQuery();
            while (rs.next()){
                ids.add(rs.getInt(1));
            }
        }
        catch(SQLException e){
            return null;
        }
        return ids;
    }

    @Override
    public List<Integer> getGenreIdsForMovie(Integer integer) {
        Connection conn = DB.getInstance().getConnection();
        List <Integer> ids = new ArrayList<>();
        try(PreparedStatement ps = conn.prepareStatement("select ID_zanra from pripada where ID_filma = ?")){
            ps.setInt(1, integer);
            ResultSet rs = ps.executeQuery();
            while (rs.next()){
                ids.add(rs.getInt(1));
            }
        }
        catch(SQLException e){
            return null;
        }
        return ids;
    }

    @Override
    public List<Integer> getMovieIdsByDirector(String s) {
        Connection conn = DB.getInstance().getConnection();
        List <Integer> ids = new ArrayList<>();
        try(PreparedStatement ps = conn.prepareStatement("select ID from Film where reziser = ?")){
            ps.setString(1, s);
            ResultSet rs = ps.executeQuery();
            while (rs.next()){
                ids.add(rs.getInt(1));
            }
        }
        catch(SQLException e){
            return null;
        }
        return ids;
    }
}
