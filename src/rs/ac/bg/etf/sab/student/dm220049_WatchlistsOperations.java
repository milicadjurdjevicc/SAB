package rs.ac.bg.etf.sab.student;

import rs.ac.bg.etf.sab.operations.WatchlistsOperations;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class dm220049_WatchlistsOperations implements WatchlistsOperations {
    @Override
    public boolean addMovieToWatchlist(Integer integer, Integer integer1) {
        Connection conn = DB.getInstance().getConnection();
        try{
            //prvo proveri da li postoji korisnik i da li postoji film
            try(PreparedStatement ps= conn.prepareStatement("select * from korisnik where id = ?")){
                ps.setInt(1, integer);
                ResultSet rs = ps.executeQuery();
                if (!rs.next()){
                    return false;
                }
            }
            try(PreparedStatement ps= conn.prepareStatement("select * from film where id = ?")){
                ps.setInt(1, integer1);
                ResultSet rs = ps.executeQuery();
                if (!rs.next()){
                    return false;
                }
            }
            //sad proveri da li film vec postoji u listi
            try(PreparedStatement ps = conn.prepareStatement("select * from lista where ID_korisnika = ? and ID_filma = ?")){
                ps.setInt(1, integer);
                ps.setInt(2, integer1);
                ResultSet rs = ps.executeQuery();
                if (rs.next()){
                    return false;
                }
            }
            try(PreparedStatement ps = conn.prepareStatement("insert into lista(ID_korisnika, ID_filma) values (?,?)")){
                ps.setInt(1, integer);
                ps.setInt(2, integer1);
                if (ps.executeUpdate()<=0){
                    return false;
                }
            }
            return true;
        }
        catch(SQLException e){
            return false;
        }
    }

    @Override
    public boolean removeMovieFromWatchlist(Integer integer, Integer integer1) {
        //ne mora silne provere, samo ako uspe ili ne uspe brisanje
        Connection conn = DB.getInstance().getConnection();
        try(PreparedStatement ps = conn.prepareStatement("delete from lista where ID_filma = ? and ID_korisnika = ?")){
            ps.setInt(2, integer);
            ps.setInt(1, integer1);
            if (ps.executeUpdate()>0){
                return true;
            }
            return false;
        }
        catch (SQLException e){
            return false;
        }
    }

    @Override
    public boolean isMovieInWatchlist(Integer integer, Integer integer1) {
        Connection conn = DB.getInstance().getConnection();
        try(PreparedStatement ps = conn.prepareStatement("select * from lista where ID_filma =? and ID_korisnika =?")){
            ps.setInt(2, integer);
            ps.setInt(1, integer1);
            ResultSet rs = ps.executeQuery();
            if (rs.next()){
                return true;
            }
        }
        catch (SQLException e){
            return false;
        }
        return false;
    }

    @Override
    public List<Integer> getMoviesInWatchlist(Integer integer) {
        List<Integer> ret = new ArrayList<>();
        Connection conn = DB.getInstance().getConnection();
        try(PreparedStatement ps = conn.prepareStatement("select ID_filma from lista where ID_korisnika = ?")){
            ps.setInt(1, integer);
            ResultSet rs = ps.executeQuery();
            while (rs.next()){
                ret.add(rs.getInt(1));
            }
        }
        catch(SQLException e){
            return ret;
        }
        return ret;
    }

    @Override
    public List<Integer> getUsersWithMovieInWatchlist(Integer integer) {
        List<Integer> ret = new ArrayList<>();
        Connection conn = DB.getInstance().getConnection();
        try(PreparedStatement ps = conn.prepareStatement("select ID_korisnika from lista where ID_filma = ?")){
            ps.setInt(1, integer);
            ResultSet rs = ps.executeQuery();
            while (rs.next()){
                ret.add(rs.getInt(1));
            }
        }
        catch(SQLException e){
            return ret;
        }
        return ret;
    }
}
