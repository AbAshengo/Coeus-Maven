/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package org.wkd.DBqueryHelperServlet;

import org.wkd.customeModules.SqlConnectorWkd;

import javax.servlet.ServletResponse;
import java.io.IOException;
import java.io.PrintWriter;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.HashMap;

import org.json.JSONObject;

/**
 *
 * @author jacko
 */
public class TargetedUserSearch {
    
    protected ServletResponse requesterEndpoint = null;
    protected String queryText = "";
    protected final String[] responseHeaders = {"Access-Control-Allow-Origin", "Access-Control-Allow-Credentials", "Access-Control-Allow-Methods", "Access-Control-Max-Age", "Access-Control-Allow-Headers", "Connection", "Keep-Alive"};
    
    public TargetedUserSearch(String queryString, ServletResponse servletResp){
        this.requesterEndpoint = servletResp;
        this.queryText = queryString;
    }
    
    public Boolean sendResult(){
        Boolean sendSuccessful = false;
        try{
//auth_user[username],  
//weeklydose_profileactivity_two [profile_pic, avator, join_profile_activity_id, ease_filler_city, ease_filler_country]
//weeklydose_profileactivity [logged_in]
            SqlConnectorWkd puller = new SqlConnectorWkd();
            ResultSet allMatching = puller.simplePull("SELECT id, username FROM auth_user WHERE username::text LIKE '" + this.queryText + "%' or username::text LIKE '%" + this.queryText + "%';", true, false);
            ArrayList<HashMap<String, String>> lookupResults = new ArrayList<>();
            
            while(allMatching.next()){
                int id = allMatching.getInt("id");
                ResultSet profileActvity = puller.simplePull("SELECT * FROM weeklydose_profileactivity_two inner join weeklydose_profileactivity on weeklydose_profileactivity_two.join_profile_activity_id = weeklydose_profileactivity.id WHERE weeklydose_profileactivity_two.profile_id = '" + String.valueOf(id) + "';", true, false);
                while(profileActvity.next()){
                    HashMap<String, String> parsedData = new HashMap<>();
                    parsedData.put("username", allMatching.getString("username"));
                    parsedData.put("profile_pic", profileActvity.getString("profile_pic"));
                    parsedData.put("tenure", profileActvity.getString("account_level"));
                    parsedData.put("loggedStatus", profileActvity.getString("logged_in"));
                    parsedData.put("id", String.valueOf(allMatching.getInt("id")));
                    lookupResults.add(parsedData);
                }
            }
            
            HashMap<String, ArrayList<HashMap<String, String>>> targetsPulled = new HashMap<>();
            targetsPulled.put("resultFrame", lookupResults);
            JSONObject targetsPulledJSON = new JSONObject(targetsPulled);
            
            requesterEndpoint.setContentType("application/json");
            
            PrintWriter out = requesterEndpoint.getWriter();
            out.write(targetsPulledJSON.toString());
            out.flush();
            sendSuccessful = true;
            System.out.println(targetsPulledJSON);
        }
        catch(IOException | SQLException ioEx){
            ioEx.printStackTrace();
            sendSuccessful = false;
        }
        
        return sendSuccessful;
    }
    
    public static void main(String[] args) throws SQLException{
        /*
        SqlConnectorWkd cursor = new SqlConnectorWkd();
        System.out.println(cursor.summonTableFieldNames("weeklydose_profileactivity")); 
        
        TargetedUserSearch jk = new TargetedUserSearch("ab", new ServletResponse() {
            @Override
            public String getCharacterEncoding() {
                throw new UnsupportedOperationException("Not supported yet."); // Generated from nbfs://nbhost/SystemFileSystem/Templates/Classes/Code/GeneratedMethodBody
            }

            @Override
            public String getContentType() {
                throw new UnsupportedOperationException("Not supported yet."); // Generated from nbfs://nbhost/SystemFileSystem/Templates/Classes/Code/GeneratedMethodBody
            }

            @Override
            public ServletOutputStream getOutputStream() throws IOException {
                throw new UnsupportedOperationException("Not supported yet."); // Generated from nbfs://nbhost/SystemFileSystem/Templates/Classes/Code/GeneratedMethodBody
            }

            @Override
            public PrintWriter getWriter() throws IOException {
                throw new UnsupportedOperationException("Not supported yet."); // Generated from nbfs://nbhost/SystemFileSystem/Templates/Classes/Code/GeneratedMethodBody
            }

            @Override
            public void setCharacterEncoding(String string) {
                throw new UnsupportedOperationException("Not supported yet."); // Generated from nbfs://nbhost/SystemFileSystem/Templates/Classes/Code/GeneratedMethodBody
            }

            @Override
            public void setContentLength(int i) {
                throw new UnsupportedOperationException("Not supported yet."); // Generated from nbfs://nbhost/SystemFileSystem/Templates/Classes/Code/GeneratedMethodBody
            }

            @Override
            public void setContentLengthLong(long l) {
                throw new UnsupportedOperationException("Not supported yet."); // Generated from nbfs://nbhost/SystemFileSystem/Templates/Classes/Code/GeneratedMethodBody
            }

            @Override
            public void setContentType(String string) {
                throw new UnsupportedOperationException("Not supported yet."); // Generated from nbfs://nbhost/SystemFileSystem/Templates/Classes/Code/GeneratedMethodBody
            }

            @Override
            public void setBufferSize(int i) {
                throw new UnsupportedOperationException("Not supported yet."); // Generated from nbfs://nbhost/SystemFileSystem/Templates/Classes/Code/GeneratedMethodBody
            }

            @Override
            public int getBufferSize() {
                throw new UnsupportedOperationException("Not supported yet."); // Generated from nbfs://nbhost/SystemFileSystem/Templates/Classes/Code/GeneratedMethodBody
            }

            @Override
            public void flushBuffer() throws IOException {
                throw new UnsupportedOperationException("Not supported yet."); // Generated from nbfs://nbhost/SystemFileSystem/Templates/Classes/Code/GeneratedMethodBody
            }

            @Override
            public void resetBuffer() {
                throw new UnsupportedOperationException("Not supported yet."); // Generated from nbfs://nbhost/SystemFileSystem/Templates/Classes/Code/GeneratedMethodBody
            }

            @Override
            public boolean isCommitted() {
                throw new UnsupportedOperationException("Not supported yet."); // Generated from nbfs://nbhost/SystemFileSystem/Templates/Classes/Code/GeneratedMethodBody
            }

            @Override
            public void reset() {
                throw new UnsupportedOperationException("Not supported yet."); // Generated from nbfs://nbhost/SystemFileSystem/Templates/Classes/Code/GeneratedMethodBody
            }

            @Override
            public void setLocale(Locale locale) {
                throw new UnsupportedOperationException("Not supported yet."); // Generated from nbfs://nbhost/SystemFileSystem/Templates/Classes/Code/GeneratedMethodBody
            }

            @Override
            public Locale getLocale() {
                throw new UnsupportedOperationException("Not supported yet."); // Generated from nbfs://nbhost/SystemFileSystem/Templates/Classes/Code/GeneratedMethodBody
            }
        });
        
        jk.sendResult();
        
        */
    }
}
