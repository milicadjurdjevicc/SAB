package rs.ac.bg.etf.sab.student;

import rs.ac.bg.etf.sab.operations.RatingsOperations;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class dm220049_RatingsOperations implements RatingsOperations {
    @Override
    public boolean addRating(Integer integer, Integer integer1, Integer integer2) {
        Connection conn = DB.getInstance().getConnection();
        boolean ret = false;
        try{
            conn.setAutoCommit(false);
            //prvo proveri da li postoji korisnik
            try(PreparedStatement ps = conn.prepareStatement("select * from Korisnik where ID = ?")){
                ps.setInt(1, integer);
                ResultSet rs = ps.executeQuery();
                if (!rs.next()){
                    conn.setAutoCommit(true);
                    return false;
                }
            }
            //proveri da li postoji film
            try(PreparedStatement ps = conn.prepareStatement("select * from Film where ID = ?")){
                ps.setInt(1, integer1);
                ResultSet rs = ps.executeQuery();
                if (!rs.next()){
                    conn.setAutoCommit(true);
                    return false;
                }
            }
            //proveri da li vec postoji ocena tog korisnika za taj film
            try(PreparedStatement ps = conn.prepareStatement("select * from Ocena where ID_korisnika = ? and ID_filma = ?")){
                ps.setInt(1, integer);
                ps.setInt(2, integer1);
                ResultSet rs = ps.executeQuery();
                if (rs.next()){
                    conn.setAutoCommit(true);
                    return false;
                }
            }
            //probaj da ubacis ocenu, ako ne bude moglo, trigger ce da je blokira
            try(PreparedStatement ps = conn.prepareStatement("insert into ocena (ID_korisnika, ID_filma, ocena) values (?, ?, ?)")){
                ps.setInt(1, integer);
                ps.setInt(2, integer1);
                ps.setInt(3, integer2);
                if (ps.executeUpdate()>0){
                    ret = true;
                }
            }
            conn.commit();

            //sada pozovi proceduru da poveca broj nagrada
            try(CallableStatement stmt = conn.prepareCall("{call SP_REWARD_USER_dm220049d(?, ?)}")){
                stmt.setInt(1, integer);
                stmt.setInt(2, integer1);
                stmt.execute();
            }
            conn.commit();
            conn.setAutoCommit(true);
            return ret;
        }
        catch(SQLException e){
            return false;
        }
    }

    @Override
    public boolean updateRating(Integer integer, Integer integer1, Integer integer2) {
        Connection conn = DB.getInstance().getConnection();
        boolean ret = false;
        try{
            //prvo proveri da li postoji korisnik
            try(PreparedStatement ps = conn.prepareStatement("select * from Korisnik where ID = ?")){
                ps.setInt(1, integer);
                ResultSet rs = ps.executeQuery();
                if (!rs.next()){
                    return false;
                }
            }
            //proveri da li postoji film
            try(PreparedStatement ps = conn.prepareStatement("select * from Film where ID = ?")){
                ps.setInt(1, integer1);
                ResultSet rs = ps.executeQuery();
                if (!rs.next()){
                    return false;
                }
            }
            //proveri da li vec postoji ocena tog korisnika za taj film
            try(PreparedStatement ps = conn.prepareStatement("select * from Ocena where ID_korisnika = ? and ID_filma = ?")){
                ps.setInt(1, integer);
                ps.setInt(2, integer1);
                ResultSet rs = ps.executeQuery();
                if (!rs.next()){
                    return false;
                }
            }
            //probaj da ubacis ocenu, ako ne bude moglo, trigger ce da je blokira
            try(PreparedStatement ps = conn.prepareStatement("update ocena set ocena = ? where ID_korisnika = ? and ID_filma = ?")){
                ps.setInt(2, integer);
                ps.setInt(3, integer1);
                ps.setInt(1, integer2);
                if (ps.executeUpdate()>0){
                    ret = true;
                }
            }
            return ret;
        }
        catch(SQLException e){
            return false;
        }
    }

    @Override
    public boolean removeRating(Integer integer, Integer integer1) {
        Connection conn = DB.getInstance().getConnection();
        boolean ret = false;
        try{
            //prvo proveri da li postoji korisnik
            try(PreparedStatement ps = conn.prepareStatement("select * from Korisnik where ID = ?")){
                ps.setInt(1, integer);
                ResultSet rs = ps.executeQuery();
                if (!rs.next()){
                    return false;
                }
            }
            //proveri da li postoji film
            try(PreparedStatement ps = conn.prepareStatement("select * from Film where ID = ?")){
                ps.setInt(1, integer1);
                ResultSet rs = ps.executeQuery();
                if (!rs.next()){
                    return false;
                }
            }
            //proveri da li vec postoji ocena tog korisnika za taj film
            try(PreparedStatement ps = conn.prepareStatement("select * from Ocena where ID_korisnika = ? and ID_filma = ?")){
                ps.setInt(1, integer);
                ps.setInt(2, integer1);
                ResultSet rs = ps.executeQuery();
                if (!rs.next()){
                    return false;
                }
            }
            //probaj da ubacis ocenu, ako ne bude moglo, trigger ce da je blokira
            try(PreparedStatement ps = conn.prepareStatement("delete from ocena where ID_korisnika = ? and ID_filma = ?")){
                ps.setInt(1, integer);
                ps.setInt(2, integer1);
                if (ps.executeUpdate()>0){
                    ret = true;
                }
            }
            return ret;
        }
        catch(SQLException e){
            return false;
        }
    }

    @Override
    public Integer getRating(Integer integer, Integer integer1) {
        Connection conn = DB.getInstance().getConnection();
        Integer ret = null;
        try(PreparedStatement ps = conn.prepareStatement("select ocena from ocena where ID_korisnika = ? and ID_filma = ?")){
            ps.setInt(1, integer);
            ps.setInt(2, integer1);
            ResultSet rs = ps.executeQuery();
            if (rs.next()){
                ret = rs.getInt(1);
            }
            return ret;
        }
        catch(SQLException e){
            return null;
        }
    }

    @Override
    public List<Integer> getRatedMoviesByUser(Integer integer) {
        List<Integer> ret = new ArrayList<>();
        Connection conn = DB.getInstance().getConnection();
        try(PreparedStatement ps = conn.prepareStatement("select ID_filma from ocena where ID_korisnika = ?")){
            ps.setInt(1, integer);
            ResultSet rs = ps.executeQuery();
            while (rs.next()){
                ret.add(rs.getInt(1));
            }
            return ret;
        }
        catch(SQLException e){
            return ret;
        }
    }

    @Override
    public List<Integer> getUsersWhoRatedMovie(Integer integer) {
        List<Integer> ret = new ArrayList<>();
        Connection conn = DB.getInstance().getConnection();
        try(PreparedStatement ps = conn.prepareStatement("Select ID_korisnika from ocena where ID_filma = ?")){
            ps.setInt(1, integer);
            ResultSet rs = ps.executeQuery();
            while (rs.next()){
                ret.add(rs.getInt(1));
            }
            return ret;
        }
        catch(SQLException e){
            return null;
        }
    }
}
