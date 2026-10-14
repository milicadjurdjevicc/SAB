package rs.ac.bg.etf.sab.student;

import rs.ac.bg.etf.sab.operations.UsersOperations;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;


public class dm220049_UsersOperations implements UsersOperations {
    @Override
    public Integer addUser(String s) {
        Connection conn = DB.getInstance().getConnection();
        Integer ret = null;
        try{
            //provera da li vec postoji korisnik sa tim korinsickim imenom
            try(PreparedStatement ps = conn.prepareStatement("select ID from Korisnik where korisnicko_ime = ?")){
                ps.setString(1, s);
                ResultSet rs = ps.executeQuery();
                if (rs.next()){
                    return null;
                }
            }
            try(PreparedStatement ps = conn.prepareStatement("insert into Korisnik (korisnicko_ime) values (?)", Statement.RETURN_GENERATED_KEYS)){
                ps.setString(1, s);
                if (ps.executeUpdate()>0){
                    ResultSet rs = ps.getGeneratedKeys();
                    if (rs.next()){
                        ret = rs.getInt(1);
                    }
                }
            }
            return ret;
        } catch (SQLException e) {
            System.out.println(e.getLocalizedMessage());
            return null;
        }
    }

    @Override
    public Integer updateUser(Integer integer, String s) {
       Connection conn = DB.getInstance().getConnection();
       Integer ret = null;
       try{
           //provera da li vec postoji korisnik sa tim korinsickim imenom
           try(PreparedStatement ps = conn.prepareStatement("select ID from korisnik where korisnicko_ime = ?")){
               ps.setString(1, s);
               ResultSet rs = ps.executeQuery();
               if (rs.next()){
                   return null;
               }
           }
           try(PreparedStatement ps = conn.prepareStatement("select * from Korisnik where ID = ?")){
               ps.setInt(1, integer);
               ResultSet rs = ps.executeQuery();
               if (!rs.next()){
                   return null;
               }
           }
           try(PreparedStatement ps= conn.prepareStatement("update Korisnik set korisnicko_ime = ? where ID = ?")){
               ps.setInt(2, integer);
               ps.setString(1, s);
               if (ps.executeUpdate()>0){
                   ret = integer;
               }
           }
           return ret;
       }
       catch(SQLException e){
           return null;
       }
    }

    @Override
    public Integer removeUser(Integer integer) {
        Connection conn = DB.getInstance().getConnection();
        Integer ret = null;
        try{
            conn.setAutoCommit(false);
            try(PreparedStatement ps = conn.prepareStatement("select * from Korisnik where ID = ?")){
                ps.setInt(1, integer);
                ResultSet rs = ps.executeQuery();
                if (!rs.next()){
                    conn.setAutoCommit(true);
                    return null;
                }
            }
            //obrisi i iz svih povezanih tabela
            //brisanje iz ocene
            try(PreparedStatement ps= conn.prepareStatement("delete from ocena  where ID_korisnika = ?")){
                ps.setInt(1, integer);
                ps.executeUpdate();
            }
            //brisanje iz liste
            try(PreparedStatement ps= conn.prepareStatement("delete from lista  where ID_korisnika = ?")){
                ps.setInt(1, integer);
                ps.executeUpdate();
            }
            //sada moze da se brise iz korisnika
            try(PreparedStatement ps= conn.prepareStatement("delete from korisnik  where ID = ?")){
                ps.setInt(1, integer);
                if (ps.executeUpdate()>0){
                    ret = integer;
                }
            }
            conn.commit();
            conn.setAutoCommit(true);
            return ret;
        }
        catch(SQLException e){
            return null;
        }
    }

    @Override
    public boolean doesUserExist(String s) {
        Connection conn = DB.getInstance().getConnection();
        try(PreparedStatement ps = conn.prepareStatement("select * from korisnik where korisnicko_ime = ?")){
            ps.setString(1, s);
            ResultSet rs = ps.executeQuery();
            if (rs.next()){
                return true;
            }
            return false;
        }
        catch(SQLException e){
            return false;
        }
    }

    @Override
    public Integer getUserId(String s) {
        Connection conn = DB.getInstance().getConnection();
        try(PreparedStatement ps = conn.prepareStatement("select ID from korisnik where korisnicko_ime = ?")){
            ps.setString(1, s);
            ResultSet rs = ps.executeQuery();
            if (rs.next()){
                return rs.getInt(1);
            }
            return null;
        }
        catch(SQLException e){
            return null;
        }
    }

    @Override
    public List<Integer> getAllUserIds() {
        Connection conn = DB.getInstance().getConnection();
        List<Integer>ret = new ArrayList<>();
        try(PreparedStatement ps = conn.prepareStatement("select ID from korisnik")){
            ResultSet rs = ps.executeQuery();
            while (rs.next()){
                ret.add(rs.getInt(1));
            }
            return ret;
        }
        catch (SQLException e){
            return null;
        }
    }

    @Override
    public List<Integer> getRecommendedMoviesFromFavoriteGenres(Integer integer) {
        List<Integer> ret = new ArrayList<>();
        Connection conn = DB.getInstance().getConnection();
        try{
            //prvo pronadji omiljene zanrove kojima je korisnik dao prosevnu ocenu vecu od 8
            List<Integer> omiljeni = new ArrayList<>();
            try(PreparedStatement ps = conn.prepareStatement("select ID from zanr where  " +
                    "(select avg(ocena) from ocena, pripada " +
                    "where ocena.ID_korisnika = ? and ocena.ID_filma = pripada.ID_filma and zanr.ID = pripada.ID_zanra " +
                    "group by pripada.ID_zanra)>= 8")){
                ps.setInt(1, integer);
                ResultSet rs = ps.executeQuery();
                while (rs.next()){
                    omiljeni.add(rs.getInt(1));
                }
            }
            if (omiljeni.isEmpty()) return ret;

            //mora da se iterira kroz svaki od dohvacenih zanrova
            for (Integer zanr_id:omiljeni){
                //pronadji filmove koji pripadaju tom zanru, korisnik ih nema u listi i nije ih ocenio i imaju ocenu 7.5 i imaju 4 oocene
                try(PreparedStatement ps = conn.prepareStatement("select pripada.ID_filma from pripada, ocena " +
                        "where pripada.ID_zanra = ? and pripada.ID_filma = ocena.ID_filma " +
                        "and (select count(*) from ocena where ID_filma = pripada.ID_filma) >= 4 " +
                        "and (select avg(ocena) from ocena where ID_filma = pripada.ID_filma) >= 7.5 " +
                        "and pripada.ID_filma not in (select ID_filma from ocena where ID_korisnika = ?) " +
                        "and pripada.ID_filma not in (select ID_filma from lista where ID_korisnika = ?)")){
                    ps.setInt(1, zanr_id);
                    ps.setInt(2, integer);
                    ps.setInt(3, integer);
                    ResultSet rs = ps.executeQuery();
                    while (rs.next()){
                        ret.add(rs.getInt(1));
                    }
                }
                //nadji filmove koji pripadaju tom zanru i koji imaju manje od 4 ocene i prosecnu ocenu 9
                try(PreparedStatement ps = conn.prepareStatement("select pripada.ID_filma from pripada, ocena " +
                        "where pripada.ID_zanra = ? and pripada.ID_filma = ocena.ID_filma " +
                        "and (select count (*) from ocena where ID_filma = pripada.ID_filma) < 4 " +
                        "and (select avg(ocena) from ocena where ID_filma = pripada.ID_filma) >= 9 " +
                        "and pripada.ID_filma not in (select ID_filma from ocena where ID_korisnika = ?) " +
                        "and pripada.ID_filma not in (select ID_filma from lista where ID_korisnika = ?)")){
                    ps.setInt(1, zanr_id);
                    ps.setInt(2, integer);
                    ps.setInt(3, integer);
                    ResultSet rs = ps.executeQuery();
                    while (rs.next()){
                        ret.add(rs.getInt(1));
                    }
                }
            }
        }
        catch(SQLException e){
            System.out.println(e.getLocalizedMessage());
            return ret;
        }
        return ret;
    }

    @Override
    public Integer getRewards(Integer integer) {
        Connection conn = DB.getInstance().getConnection();
        int ret = 0;
        try(PreparedStatement ps = conn.prepareStatement("select broj_nagrada from korisnik where ID = ?")){
            ps.setLong(1, integer);
            ResultSet rs = ps.executeQuery();
            if (rs.next()){
                ret = rs.getInt(1);
            }
        }
        catch(SQLException e){
            return ret;
        }
        return ret;
    }

    @Override
    public List<String> getThematicSpecializations(Integer integer) {
        List<String> ret = new ArrayList<>();
        Connection conn = DB.getInstance().getConnection();
        try{
            try(PreparedStatement ps = conn.prepareStatement("select distinct(oznaka) from oznaka where " +
                    "(select count(*) from ocena, ima where ocena.ID_filma = ima.ID_filma " +
                    "and ocena >= 8 and ID_korisnika = ? and ima.ID_oznake = oznaka.ID)>=2")){
                ps.setInt(1, integer);
                ResultSet rs = ps.executeQuery();
                while (rs.next()){
                    ret.add(rs.getString(1));
                }
            }

        }
        catch(SQLException e){
            return ret;
        }
        return ret;
    }

    @Override
    public String getUserDescription(Integer integer) {
        Connection conn = DB.getInstance().getConnection();
        try{
            int broj_ocena = 0, broj_tagova = 0;
            try(PreparedStatement ps = conn.prepareStatement("select count(*) from ocena where ID_korisnika = ?")){
                ps.setInt(1, integer);
                ResultSet rs = ps.executeQuery();
                if (rs.next()){
                    broj_ocena = rs.getInt(1);
                }
            }
            if (broj_ocena<10){
                return "undefined";
            }
            try(PreparedStatement ps = conn.prepareStatement("select count(distinct(oznaka)) from oznaka, ocena, ima" +
                    " where oznaka.ID = ima.ID_oznake and ocena.ID_filma = ima.ID_filma and ocena.ID_korisnika = ?")){
                ps.setInt(1, integer);
                ResultSet rs = ps.executeQuery();
                if (rs.next()){
                    broj_tagova = rs.getInt(1);
                }
            }
            if (broj_tagova >= 10) {
                return "curious";
            }
            else{
                return "focused";
            }
        }
        catch (SQLException e){
            return null;
        }
    }
}
