package org.wkd.customeModules;

import java.sql.DriverManager;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.ResultSetMetaData;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.concurrent.CompletableFuture;
import java.util.logging.Level;
import java.util.logging.Logger;
import javax.swing.Scrollable;
import org.postgresql.Driver;

public class SqlConnectorWkd {
    protected String url = "jdbc:postgresql://127.0.0.1:5432/WKDlocal?user=abenezer&password=Freedom66!&ssl=false";
    public static final Logger Logger_sqlite = Logger.getLogger(Logger.GLOBAL_LOGGER_NAME);
    public ArrayList<SQLException> exceptionsToIgnore; 
    //protected Driver pgDriver = new Driver();
    
    public ArrayList<SQLException> getexceptionsToIgnore(){
        return exceptionsToIgnore;
    }
    
    public Boolean setexceptionsToIgnore(ArrayList<SQLException> listOfSQLException){
        Boolean set = false;
        try{
            if(!listOfSQLException.isEmpty()) exceptionsToIgnore = listOfSQLException;
        }
        catch(Exception ex){
            set = false;
        }
        
        return set;
    }
    
    public SqlConnectorWkd(){
        try{
            DriverManager.registerDriver(new Driver());            
            System.out.println("HEADACH-0");
        }
        catch(SQLException sqlEx){
            Logger_sqlite.log(Level.WARNING, "Connection to the database failed.");
            sqlEx.printStackTrace();
            System.out.println("HEADACH-0_catch");
        }
    }
    
    public ResultSet simplePull(String sqlStatement, Boolean scrollable, Boolean updatable) throws SQLException{
        ResultSet simplePullSet = null;
        
        synchronized (this) {
            
            Connection conn = DriverManager.getConnection(this.url);            
            try{
                Statement St;
                if(scrollable & !updatable){                
                    St = conn.createStatement(ResultSet.TYPE_SCROLL_INSENSITIVE, ResultSet.CONCUR_READ_ONLY);
                }
                else if(updatable & scrollable){
                    St = conn.createStatement(ResultSet.TYPE_SCROLL_INSENSITIVE, ResultSet.CONCUR_UPDATABLE);
                }
                else{
                    St = conn.createStatement();
                }
            
                simplePullSet = St.executeQuery(sqlStatement);
                
            }
            catch(SQLException SQLex){
                SQLex.printStackTrace();
                Logger_sqlite.log(Level.WARNING, "SQL connection has encountered a problem. A retrival request for a chatCore record from chatCore Table couldn't be queried");
            }
            catch(Exception ex){
                ex.printStackTrace();
            }
            finally{
                conn.close();
            }
        }    
            
            return simplePullSet;
    } 
    
    public int simpleInsert(String sqlStatement) throws SQLException{
        int insertedRecordCount = 0;
        
        synchronized (this) {
            Connection conn = DriverManager.getConnection(this.url);; 
            try{                
                Statement St = conn.createStatement();
                St.executeUpdate(sqlStatement);                
            }
            catch(SQLException SQLex){
                SQLex.printStackTrace();
                Logger_sqlite.log(Level.WARNING, "SQL connection has encountered a problem. An insertion query into chatCore Table couldn't be fullfilled");
            }
            finally{
                conn.close();
            }
        }
        
        return insertedRecordCount;
    }
    
    public int simpleUpdate(String updateQueryStatment) throws SQLException{
        int updatedRecordCount = 0;
        Connection conn = DriverManager.getConnection(this.url);
        
        try {
            Statement updateStatment = conn.createStatement();
            System.out.println(String.format("Query :   ", updateQueryStatment));
            updatedRecordCount = updateStatment.executeUpdate(updateQueryStatment);            
        } 
        catch (SQLException SQLex) {
                System.out.println("Error code :   " + SQLex.getErrorCode() + "\t Error class :   " + SQLex.getClass().getName() + "\t Error state :   " + SQLex.getSQLState());
            if(exceptionsToIgnore.contains(SQLex)){
                return updatedRecordCount;
            }
            else{
                SQLex.printStackTrace();
                Logger_sqlite.log(Level.WARNING, "SQL connection has encountered a problem. An update request for a chatCore record from chatCore Table couldn't be queried");
            }
        }
        finally{
            conn.close();
        }
        
        return updatedRecordCount;
    }
   /* 
    public boolean invokeProcedure(){
        Connection conn = DriverManager.getConnection(this.url);
        
        try {
            Statement updateStatment = conn.createStatement();
            updateStatment.ge
            System.out.println(String.format("Query :   ", updateQueryStatment));
            updatedRecordCount = updateStatment.executeUpdate(updateQueryStatment);            
        } 
        catch (SQLException SQLex) {
                System.out.println("Error code :   " + SQLex.getErrorCode() + "\t Error class :   " + SQLex.getClass().getName() + "\t Error state :   " + SQLex.getSQLState());
            if(exceptionsToIgnore.contains(SQLex)){
                return updatedRecordCount;
            }
            else{
                SQLex.printStackTrace();
                Logger_sqlite.log(Level.WARNING, "SQL connection has encountered a problem. An update request for a chatCore record from chatCore Table couldn't be queried");
            }
        }
        finally{
            conn.close();
        }
                
    }
   */ 
    
    public boolean invokeProcedure(String procedureName){
        boolean executedProcedure = false;
        try{
            Connection conn = DriverManager.getConnection(this.url);
            Statement procedure = conn.createStatement();
            ResultSet procedureResponse = procedure.executeQuery(String.format("SELECT %s", procedureName));
            System.out.println(procedureResponse);
        }
        catch(SQLException SQLex){
            SQLex.printStackTrace();
        }
        
        return executedProcedure;
    }
    
    public ArrayList summonAllTableNames() throws SQLException{
        ArrayList<String> allTableNames = new ArrayList<>();
        Connection conn = DriverManager.getConnection(this.url);;
        
        try{                
            String[] types = {"TABLE"};
            ResultSet tablePull = conn.getMetaData().getTables(null, null, "%", types);
            while (tablePull.next()) {
                allTableNames.add(tablePull.getString("TABLE_NAME"));            
            }
        }
        catch(SQLException ex){
            System.err.println("/ SQL ERORR :  in pulling Table names / \n");
            ex.printStackTrace();
        }
        catch(Exception ex){
            System.err.println("/ ALL ERORR :  in pulling Table names / \n");
            ex.printStackTrace();
        }
        finally{
            conn.close();
        }
        
        return allTableNames;
    }
    
    public ArrayList summonTableFieldNames(String tableName) throws SQLException{
        ArrayList<String> allFieldNames = new ArrayList<>();
        Connection conn = DriverManager.getConnection(this.url);;
        
        try{
            Statement St = conn.createStatement();
            ResultSet singleRecord = St.executeQuery(String.format("SELECT * FROM %s LIMIT 1", tableName));
            ResultSetMetaData ResultMetaData = singleRecord.getMetaData();
            for(int i = 1; i <= ResultMetaData.getColumnCount(); i++){
                allFieldNames.add(ResultMetaData.getColumnName(i));
            }
            
        }
        catch(SQLException ex){
            ex.printStackTrace();
        }
        finally{
            conn.close();
        }
        
        return allFieldNames;
    }
    
    public static void main(String[] args) throws SQLException{
        //Pgrtest.
    }
    
}
