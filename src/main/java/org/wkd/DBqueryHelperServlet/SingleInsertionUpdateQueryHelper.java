/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/JSP_Servlet/Servlet.java to edit this template
 */
package org.wkd.DBqueryHelperServlet;

import org.wkd.customeModules.Httpwkd;
import org.wkd.customeModules.SqlConnectorWkd;
import javax.servlet.AsyncContext;
import java.io.IOException;
import java.io.PrintWriter;
import javax.servlet.ServletException;
import javax.servlet.ServletRequest;
import javax.servlet.ServletResponse;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.logging.Level;
import java.util.logging.Logger;
import org.json.JSONObject;

/**
 *
 * @author jacko
 */
// @WebServlet(urlPatterns = "/SingleIUQuery", asyncSupported = true)
public class SingleInsertionUpdateQueryHelper extends HttpServlet {

    protected static BlockingQueue<SingleInsertUpdateUnit> membershipRequestQueue = new LinkedBlockingQueue<>(1000);
    protected static BlockingQueue<SingleInsertUpdateUnit> membershipRequestResolutionQueue = new LinkedBlockingQueue<>(1000);
    protected static BlockingQueue<SingleInsertUpdateUnit> commentDeleteRequestQueue = new LinkedBlockingQueue<>(1000);
    
    protected void processRequest(HttpServletRequest request, HttpServletResponse response) {
       
    }
    
    @Override
    public void doOptions(HttpServletRequest request, HttpServletResponse response){
        System.out.println("This is Options call");
        try{
            Httpwkd options = new Httpwkd();
            response = options.setResponseHeader(response, request);
            response.setContentType("application/json");

            HashMap allowables = new HashMap();
            allowables.put("allowedTransaction", "Options, GET, POST, PUT, DELETE");
            PrintWriter out = response.getWriter();
            out.append(allowables.toString());
            out.flush();
        }
        catch(IOException ioEx){
            ioEx.printStackTrace();
        }
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        if(request.getParameter("callType").trim().equals("delete_comment")){
            response.setContentType("application/json");
            response = new Httpwkd().setResponseHeader(response, request);
            AsyncContext deleteAsync = request.startAsync();
            SingleInsertUpdateUnit deleteCommentInstance = new SingleInsertUpdateUnit(request, response, request.getParameterMap());
            try {
                commentDeleteRequestQueue.put(deleteCommentInstance);
                while(!commentDeleteRequestQueue.isEmpty()){
                    JSONObject transactTracker = commentDeleteRequestQueue.take().deleteCommentRetorts(deleteAsync.getRequest(), deleteAsync.getResponse());
                    if(transactTracker.get("outcome") == "success"){
                       deleteAsync.complete();
                    }
                }
            } catch (InterruptedException ex) {
                Logger.getLogger(SingleInsertionUpdateQueryHelper.class.getName()).log(Level.SEVERE, null, ex);
            }
            
        }
    }


    @Override
    protected void doPost(HttpServletRequest Req, HttpServletResponse Resp)
            throws ServletException, IOException {
        switch (Req.getParameter("callingFor")) {
            case "membership_request": 
                try {
                    membershipRequestQueue.put(new SingleInsertUpdateUnit(Req, Resp, Req.getParameterMap()));
                    
                    while(!membershipRequestQueue.isEmpty()){
                        SingleInsertUpdateUnit firstIn = membershipRequestQueue.take();
                        HttpServletResponse headerConfigedResp = new Httpwkd().setResponseHeader(firstIn.unitHttpResp, firstIn.unitHttpReq);
                        AsyncContext asyncMembershipRequest = firstIn.unitHttpReq.startAsync(Req, headerConfigedResp);
                        ServletRequest ReqParsed = asyncMembershipRequest.getRequest();
                        ServletResponse RespParsed = asyncMembershipRequest.getResponse();
                        
                        SqlConnectorWkd cursor = new SqlConnectorWkd();
                        ResultSet pendingRequest = cursor.simplePull("SELECT pending_membership FROM user_managment_yourcircle WHERE \"UID_id\" = '" + ReqParsed.getParameter("circleOwner") + "' limit 1;", Boolean.TRUE, Boolean.FALSE);
                        while (pendingRequest.next()) {
                            String alreadySubmittedText = pendingRequest.getString("pending_membership");
                            List<String> alreadySubmittedArray = !alreadySubmittedText.isBlank() ? Arrays.asList(alreadySubmittedText.split(",")) : (ArrayList)new ArrayList<>();
                            if (alreadySubmittedArray.isEmpty() | !alreadySubmittedArray.isEmpty() & !alreadySubmittedArray.contains(ReqParsed.getParameter("reqSubmitter"))) {
                                if(alreadySubmittedText.contains("-")) alreadySubmittedText = "";
                                alreadySubmittedText += ReqParsed.getParameter("reqSubmitter").trim() + ",";
                                int requestResolution = cursor.simpleUpdate("UPDATE user_managment_yourcircle SET pending_membership = '" + alreadySubmittedText + "' where \"UID_id\" = '" + ReqParsed.getParameter("circleOwner") + "';");

                                if (requestResolution > 0) {
                                    try {
                                        HashMap<String, String> membershipReqResult = new HashMap<>();
                                        membershipReqResult.put("outcome", "data updated");
                                        membershipReqResult.put("interest", ReqParsed.getParameter("reqSubmitterName"));
                                        membershipReqResult.put("granter", ReqParsed.getParameter("circleOwnerName"));

                                        JSONObject membershipReqResultJSON = new JSONObject(membershipReqResult);
                                        RespParsed.setContentType("application/json");
                                        PrintWriter out = RespParsed.getWriter();
                                        out.write(membershipReqResultJSON.toString());
                                        out.flush();
                                        asyncMembershipRequest.complete();
                                    } 
                                    catch (IOException ioEx) {
                                        ioEx.printStackTrace();
                                    }
                                }
                            } 
                            else {
                                try {
                                    HashMap<String, String> membershipReqResult = new HashMap<>();
                                    membershipReqResult.put("outcome", "already submitted");
                                    membershipReqResult.put("interest", ReqParsed.getParameter("reqSubmitterName"));
                                    membershipReqResult.put("granter", ReqParsed.getParameter("circleOwnerName"));

                                    JSONObject membershipReqResultJSON = new JSONObject(membershipReqResult);
                                    RespParsed.setContentType("application/json");
                                    PrintWriter out = RespParsed.getWriter();
                                    out.write(membershipReqResultJSON.toString());
                                    out.flush();
                                    asyncMembershipRequest.complete(); 
                                } 
                                catch (IOException ioEx) {
                                    System.out.println("  6  ");
                                    HashMap<String, String> membershipReqResult = new HashMap<>();
                                    membershipReqResult.put("outcome", "data Failed");
                                    membershipReqResult.put("interest", ReqParsed.getParameter("reqSubmitterName"));
                                    membershipReqResult.put("granter", ReqParsed.getParameter("circleOwnerName"));

                                    JSONObject membershipReqResultJSON = new JSONObject(membershipReqResult);
                                    RespParsed.setContentType("application/json");
                                    PrintWriter out = RespParsed.getWriter();
                                    out.write(membershipReqResultJSON.toString());
                                    out.flush();
                                    
                                    asyncMembershipRequest.complete();
                                }
                            }
                        }
                    }    
                }
                catch(SQLException | InterruptedException sqEX){
                    System.out.println("  5  ");
                    sqEX.printStackTrace();
                }
                
                break;

            default:
                throw new AssertionError();
        }
    }

    @Override
    public String getServletInfo() {
        return "Short description";
    }// </editor-fold>

}
