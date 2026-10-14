package rs.ac.bg.etf.sab.student;

import rs.ac.bg.etf.sab.operations.TagsOperations;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class dm220049_TagsOperations implements TagsOperations {
    @Override
    public Integer addTag(Integer integer, String s) {
        Connection conn = DB.getInstance().getConnection();
        try{
            conn.setAutoCommit(false);
            //proveri da li postoji film
            try(PreparedStatement ps = conn.prepareStatement("select * from film where ID = ?")){
                ps.setInt(1, integer);
                ResultSet rs = ps.executeQuery();
                if (!rs.next()){
                    conn.setAutoCommit(true);
                    return null;
                }
            }
            int tag_id = -1;
            //proveri da li tag postoji
            try(PreparedStatement ps = conn.prepareStatement("select * from oznaka where oznaka = ?")){
                ps.setString(1, s);
                ResultSet rs = ps.executeQuery();
                if (rs.next()){
                    tag_id = rs.getInt(1);
                }
            }
            if (tag_id!=-1){
                //proveri da li vec pripada
                try(PreparedStatement ps = conn.prepareStatement("select * from ima where ID_filma = ? and ID_oznake = ?")){
                    ps.setInt(1, integer);
                    ps.setInt(2, tag_id);
                    ResultSet rs = ps.executeQuery();
                    if (rs.next()){
                        conn.setAutoCommit(true);
                        return null;
                    }
                }
            }
            else{
                //napravi i oznaku
                try(PreparedStatement ps = conn.prepareStatement("insert into oznaka (oznaka) values (?)", Statement.RETURN_GENERATED_KEYS)){
                    ps.setString(1, s);
                    if(ps.executeUpdate()>0){
                        ResultSet rs = ps.getGeneratedKeys();
                        rs.next();
                        tag_id = rs.getInt(1);
                    }
                    else{
                        conn.setAutoCommit(true);
                        return null;
                    }
                }
            }
            //sadas ubaci u ima
            try(PreparedStatement ps = conn.prepareStatement("insert into ima (ID_filma, ID_oznake) values (?, ?)")){
                ps.setInt(1, integer);
                ps.setInt(2, tag_id);
                if (ps.executeUpdate()<=0){
                    conn.setAutoCommit(true);
                    return null;
                }
            }
            conn.commit();
            conn.setAutoCommit(true);
            return integer;
        }
        catch(SQLException e){
            return null;
        }
    }

    @Override
    public Integer removeTag(Integer integer, String s) {
        Connection conn = DB.getInstance().getConnection();
        try{
            //proveri da li postoji film
            try(PreparedStatement ps = conn.prepareStatement("select * from film where ID = ?")){
                ps.setInt(1, integer);
                ResultSet rs = ps.executeQuery();
                if (!rs.next()){
                    return null;
                }
            }
            int tag_id = -1;
            //proveri da li tag postoji
            try(PreparedStatement ps = conn.prepareStatement("select * from oznaka where oznaka = ?")){
                ps.setString(1, s);
                ResultSet rs = ps.executeQuery();
                if (rs.next()){
                    tag_id = rs.getInt(1);
                }
                else{
                    return null;
                }
            }
            //proveri da li pripada
            try(PreparedStatement ps = conn.prepareStatement("select * from ima where ID_filma = ? and ID_oznake = ?")){
                ps.setInt(1, integer);
                ps.setInt(2, tag_id);
                ResultSet rs = ps.executeQuery();
                if (!rs.next()){
                    return null;
                }
            }
            //sadas izbaci iz ima
            try(PreparedStatement ps = conn.prepareStatement("delete from ima where ID_filma = ? and ID_oznake = ?")){
                ps.setInt(1, integer);
                ps.setInt(2, tag_id);
                if (ps.executeUpdate()<=0){
                    return null;
                }
            }
            return integer;
        }
        catch(SQLException e){
            return null;
        }
    }

    @Override
    public int removeAllTagsForMovie(Integer integer) {
        Connection conn = DB.getInstance().getConnection();
        try{
            //proveri da li film postoji
            try(PreparedStatement ps = conn.prepareStatement("select * from film where ID = ?")){
                ps.setInt(1, integer);
                ResultSet rs = ps.executeQuery();
                if (!rs.next()){
                    return 0;
                }
            }
            int rows;
            try(PreparedStatement ps = conn.prepareStatement("delete from ima where ID_filma= ?")){
                ps.setInt(1, integer);
                rows = ps.executeUpdate();
            }
            return rows;
        }
        catch(SQLException e){
            return 0;
        }
    }

    @Override
    public boolean hasTag(Integer integer, String s) {
        Connection conn = DB.getInstance().getConnection();
        try{
            try(PreparedStatement ps = conn.prepareStatement("select * from film where ID = ?")){
                ps.setInt(1, integer);
                ResultSet rs = ps.executeQuery();
                if (!rs.next()){
                    return false;
                }
            }
            int tag_id;
            try(PreparedStatement ps = conn.prepareStatement("select * from oznaka where oznaka = ?")){
                ps.setString(1, s);
                ResultSet rs = ps.executeQuery();
                if (!rs.next()){
                    return false;
                }
                tag_id = rs.getInt(1);
            }
            try(PreparedStatement ps = conn.prepareStatement("select * from ima where ID_filma = ? and ID_oznake=  ?")){
                ps.setInt(1, integer);
                ps.setInt(2, tag_id);
                ResultSet rs = ps.executeQuery();
                if (!rs.next()){
                    return false;
                }
                return true;
            }
        }
        catch (SQLException e){
            return  false;
        }
    }

    @Override
    public List<String> getTagsForMovie(Integer integer) {
        List<String> ret = new ArrayList<>();
        Connection conn = DB.getInstance().getConnection();
        try{
            //prvo proveri da li ima filma
            try(PreparedStatement ps = conn.prepareStatement("select * from film where ID = ?")){
                ps.setInt(1, integer);
                ResultSet rs = ps.executeQuery();
                if (!rs.next()){
                    return ret;
                }
            }
            try(PreparedStatement ps = conn.prepareStatement("select oznaka from oznaka, ima where ima.ID_oznake = oznaka.ID and ima.ID_filma = ?")){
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
    public List<Integer> getMovieIdsByTag(String s) {
        List<Integer> ret = new ArrayList<>();
        Connection conn = DB.getInstance().getConnection();
        try{
            int tag_id;
            try(PreparedStatement ps = conn.prepareStatement("select ID from oznaka where oznaka = ?")){
                ps.setString(1, s);
                ResultSet rs = ps.executeQuery();
                if (!rs.next()){
                    return ret;
                }
                tag_id = rs.getInt(1);
            }
            try(PreparedStatement ps = conn.prepareStatement("select ID_filma from ima where ID_oznake = ?")){
                ps.setInt(1, tag_id);
                ResultSet rs = ps.executeQuery();
                while (rs.next()){
                    ret.add(rs.getInt(1));
                }
            }
        }
        catch(SQLException e){
            return ret;
        }
        return ret;
    }

    @Override
    public List<String> getAllTags() {
        List<String> ret = new ArrayList<>();
        Connection conn = DB.getInstance().getConnection();
        try(PreparedStatement ps = conn.prepareStatement("select oznaka from oznaka")){
            ResultSet rs = ps.executeQuery();
            while(rs.next()){
                ret.add(rs.getString(1));
            }

        } catch (SQLException e) {
            return ret;
        }
        return ret;
    }
}
