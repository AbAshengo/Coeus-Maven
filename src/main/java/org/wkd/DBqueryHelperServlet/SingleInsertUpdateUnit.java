/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package org.wkd.DBqueryHelperServlet;

import org.wkd.customeModules.SqlConnectorWkd;
import javax.servlet.ServletRequest;
import javax.servlet.ServletResponse;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.io.PrintWriter;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;
import org.json.JSONObject;

/**
 *
 * @author jacko
 */
public class SingleInsertUpdateUnit{
    
    public HttpServletRequest unitHttpReq = null;
    public HttpServletResponse unitHttpResp = null;
    public Map<String, String[]> paramMap = null;
    
    public SingleInsertUpdateUnit(HttpServletRequest req, HttpServletResponse resp, Map<String, String[]> parameterMap){
        this.unitHttpReq = req;
        this.unitHttpResp = resp;
        this.paramMap = parameterMap;
    }
    
    public JSONObject requestResolution(String resolveTo, String actor, String Object){
        JSONObject resolveResult = new JSONObject();
        HashMap<String, String> feedResult = new HashMap<>();
        SqlConnectorWkd cursor = new SqlConnectorWkd();
        
        switch(resolveTo){
// ?callingFor=membership_request_resolution&arbitrer=AIM&target=AIM&resolveTo=Accept&circleLevel=inner/outer/inner most
            case "Accept":
                try{
                    ResultSet granter = cursor.simplePull("SELECT * FROM user_managment_yourcircle WHERE \"UID_id\" = '" + this.unitHttpReq.getParameter("arbitrer") + "' limit 1;", Boolean.TRUE, Boolean.FALSE);
                    
                    if(granter.next()){
                        while(granter.next()){
                            String pendingReqs = granter.getString("pending_membership");
                            ArrayList allPending = !pendingReqs.isEmpty() ? new ArrayList(Arrays.asList(pendingReqs.split(","))) : new ArrayList();
                            if(allPending.contains(this.unitHttpReq.getParameter("target").trim())){
                                allPending.remove(allPending.indexOf(this.unitHttpReq.getParameter("target").trim()));
                                String replaceWith = Arrays.toString(allPending.toArray()).replace("[", "").replace("]", "").replace(" ", "");
                                
                                int affectedRecord = cursor.simpleUpdate("UPDATE user_managment_yourcircle SET pending_membership = '" + replaceWith + "' where \"UID_id\" = '" + this.unitHttpReq.getParameter("arbitrer") + "';");
                                if(affectedRecord > 0){
                                    feedResult.put("outcome", "Data Update");
                                    feedResult.put("actor", String.format("%s>%s", this.unitHttpReq.getParameter("arbitrerName"), this.unitHttpReq.getParameter("targetName")));
                                    feedResult.put("respondingTo", "Membership Request Accept");
                                    feedResult.put("resolve", "Accept");
                                    resolveResult = new JSONObject(feedResult);
                                }
                            }
                        }
                    }
                }
                catch(SQLException sqEx){
                    sqEx.printStackTrace();
                }
                //int updates
            break;
            case "Decline":
                try {
                    ResultSet granter = cursor.simplePull("SELECT * FROM user_managment_yourcircle WHERE \"UID_id\" = '" + this.unitHttpReq.getParameter("arbitrer") + "' limit 1;", Boolean.TRUE, Boolean.FALSE);

                    if (granter.next()) {
                        while (granter.next()) {
                            String pendingReqs = granter.getString("pending_membership");
                            ArrayList allPending = !pendingReqs.isEmpty() ? new ArrayList(Arrays.asList(pendingReqs.split(","))) : new ArrayList();
                            if (allPending.contains(this.unitHttpReq.getParameter("target").trim())) {
                                allPending.remove(allPending.indexOf(this.unitHttpReq.getParameter("target").trim()));
                                String replaceWith = Arrays.toString(allPending.toArray()).replace("[", "").replace("]", "").replace(" ", "");

                                int affectedRecord = cursor.simpleUpdate("UPDATE user_managment_yourcircle SET pending_membership = '" + replaceWith + "' where \"UID_id\" = '" + this.unitHttpReq.getParameter("arbitrer") + "';");
                                if (affectedRecord > 0) {
                                    feedResult.put("outcome", "Data Update");
                                    feedResult.put("actor", String.format("%s>%s", this.unitHttpReq.getParameter("arbitrerName"), this.unitHttpReq.getParameter("targetName")));
                                    feedResult.put("respondingTo", "Membership Request Decline");
                                    feedResult.put("resolve", "Decline");
                                    resolveResult = new JSONObject(feedResult);
                                }
                            }
                        }
                    }
                } 
                catch (SQLException sqEx) {
                    sqEx.printStackTrace();
                }
            break;
            default:
                feedResult.put("outcome", "No Operation Performed");
                resolveResult = new JSONObject(feedResult);
            break;
        }
        
        return resolveResult;
    }
    
    public JSONObject deleteCommentRetorts(ServletRequest req, ServletResponse resp){
        JSONObject deleteRetortJSON = new JSONObject();
        try{
            SqlConnectorWkd cursor = new SqlConnectorWkd();
            String targetTable = "";
            switch(req.getParameter("table").trim()){
                case "commentTable":
                    targetTable = "user_managment_mainpost_comment";
                break;
                case "replyTable":
                    targetTable = "user_managment_mainpost_comment_reply";
                break;
                case "subreplyTable":
                    targetTable = "user_managment_mainpost_comment_subreply";
                break;
                case "nextSubreplyTable":
                    targetTable = "user_managment_mainpost_comment_subreply_next";
                break;
            }
            System.err.println("/ " + String.format("DELETE FROM %s WHERE id = %s;", targetTable, req.getParameter("commentID")) + " /");
            int deleteTransaction = cursor.simpleUpdate(String.format("DELETE FROM %s WHERE id = %s;", targetTable, req.getParameter("commentID")));
            
            if(deleteTransaction > 0){
                HashMap heraledMap = new HashMap();
                heraledMap.put("outcome", "success");
                heraledMap.put("deleted_post", req.getParameter("commentID"));
                
                deleteRetortJSON = new JSONObject(heraledMap);
                PrintWriter out = this.unitHttpResp.getWriter();
                out.write(deleteRetortJSON.toString());
                out.flush();
            }
        }
        catch(IOException | SQLException ioEx){
            ioEx.printStackTrace();
        }
        
        return deleteRetortJSON;
    }
}

