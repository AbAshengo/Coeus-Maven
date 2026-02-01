
package org.wkd.DBqueryHelperServlet;

import org.wkd.customeModules.FileManagerWkd;
import org.wkd.customeModules.Httpwkd;
import org.wkd.customeModules.SqlConnectorWkd;
import javax.servlet.AsyncContext;
import javax.servlet.ServletRequest;
import javax.servlet.ServletResponse;
import javax.servlet.annotation.WebServlet;
import java.io.PrintWriter;
import java.sql.ResultSet;
import java.sql.SQLException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Base64;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.LinkedBlockingDeque;
import java.util.concurrent.TimeUnit;
import java.util.logging.Level;
import java.util.logging.Logger;
import org.json.JSONObject;

/**
 *
 * @author jacko
 */

@WebServlet(urlPatterns = "/occamquery", asyncSupported = true)
public class DBqueryHelperLedge extends HttpServlet {

    protected final String[] responseHeaders = {"Access-Control-Allow-Origin", "Access-Control-Allow-Credentials", "Access-Control-Allow-Methods", "Access-Control-Max-Age", "Access-Control-Allow-Headers", "Connection", "Keep-Alive"};
    protected Boolean isPostCountGreterThanZero = false;
    protected BlockingQueue<TargetedUserSearch> targetedSearchQueue = new LinkedBlockingDeque<>(1000);
    protected BlockingQueue<UnitUserPosts> pullTargetPostsQueue = new LinkedBlockingDeque<>(1000);
    protected static final Logger DBqueryHelperLogger = Logger.getLogger("DBqueryHelperLogger");
    /*
    protected void processRequest(HttpServletRequest req, HttpServletResponse resp)
                throws ServletException, IOException {
        System.err.println("@process parameter  \t" + req.getParameterMap() + "\n");
    }
    */

    @Override
    public void doOptions(HttpServletRequest Req, HttpServletResponse Resp) throws IOException{
        System.out.println("IS THIS WHAT options / doOptions DO??? \n");
        Resp.setHeader(this.responseHeaders[0], "*");
        Resp.setHeader(this.responseHeaders[1], "true");
        Resp.setHeader(this.responseHeaders[2], "POST, GET, OPTIONS");
        Resp.setHeader(this.responseHeaders[3], "3000");
        Resp.setHeader(this.responseHeaders[4], "*");
        Resp.setHeader(this.responseHeaders[5], "Keep-Alive");
        Resp.setHeader("isPostCountGreterThanZero", String.valueOf(this.isPostCountGreterThanZero));

    }

    public void setResponseHeader(HttpServletRequest Req, HttpServletResponse Resp, String contentType){
        try{
            if (Resp.getHeaderNames().contains(this.responseHeaders[0])) {
                Resp.setHeader(this.responseHeaders[0], Req.getHeader("Origin"));
            } else {
                Resp.setHeader(this.responseHeaders[0], Req.getHeader("Origin"));
            }
            Resp.setHeader(this.responseHeaders[1], "true");
            Resp.setHeader(this.responseHeaders[2], "POST, GET, OPTIONS, DELETE");
            Resp.setHeader(this.responseHeaders[3], "3000");
            Resp.setHeader(this.responseHeaders[4], "*");
            Resp.setHeader(this.responseHeaders[5], "Keep-Alive");
            Resp.setHeader("Access-Control-Expose-Headers", "*");
            Resp.setContentType(contentType);
        }
        catch(Exception ex){
            ex.printStackTrace();
        }
    }

    public HashMap leveledCircleMemberPosts(SqlConnectorWkd puller, String queryInString, ResultSet allCircleMembers, Integer postCountLimit) throws SQLException{
        String[] memberInnerMostLevelList = allCircleMembers.getString("inner_most_circle_str_array").split(" ");
        String[] memberInnerLevelList = allCircleMembers.getString("inner_circle_str_array").split(" ");
        String[] memberOuterLevelList = allCircleMembers.getString("outer_circle_str_array").split(" ");
        HashMap<String, ArrayList<ResultSet>> circleMemberIDPostPair = new HashMap<>();
        HashMap<String, ArrayList<HashMap<String, String>>> posterIDPostesPair = new HashMap<>();
        if(memberInnerMostLevelList != null & memberInnerMostLevelList.length > 0){
            for (String memberID : memberInnerMostLevelList) {
                ArrayList<HashMap<String, String>> parsedMemberPosts = new ArrayList<>();
                if (!memberID.isBlank()) {
                    ResultSet userProFileActivity = puller.simplePull(String.format("SELECT * from weeklydose_profileactivity_two WHERE profile_id = %s LIMIT 1;", memberID.trim()), true, false);
                    String userProfilePic = userProFileActivity.next()? String.valueOf(userProFileActivity.getString("profile_pic")) : null;
                    ResultSet memberPost = puller.simplePull(String.format(queryInString, memberID, postCountLimit), true, false);
                    if(memberPost.next() & this.isPostCountGreterThanZero == false) this.isPostCountGreterThanZero = true;

                    while (memberPost.next()) {
                        HashMap<String, String> postFieldValuePair = new HashMap<>();
                        LocalDateTime Mpostdt = LocalDateTime.parse(String.valueOf(memberPost.getDate("Mdate")) + "T" + String.valueOf(memberPost.getTime("Mdate")));
                        DateTimeFormatter dtFormater = DateTimeFormatter.ofPattern("MMM dd, yyyy, HH:mm a");
                        String MpostdtStr  = Mpostdt.format(dtFormater);
                        postFieldValuePair.put("MposterID", memberID); postFieldValuePair.put("profile_pic", userProfilePic); postFieldValuePair.put("MpostID", String.valueOf(memberPost.getInt("id"))); postFieldValuePair.put("Mpost_type", memberPost.getString("Mdate")); postFieldValuePair.put("Mdate", MpostdtStr); postFieldValuePair.put("Mtitle", memberPost.getString("Mtitle")); postFieldValuePair.put("Mcontents", memberPost.getString("Mcontents")); postFieldValuePair.put("Mvisits", String.valueOf(memberPost.getInt("Mvisits"))); postFieldValuePair.put("Msurge_rate", String.valueOf(memberPost.getInt("Msurge_rate"))); postFieldValuePair.put("validation", String.valueOf(memberPost.getInt("validation"))); postFieldValuePair.put("decent", String.valueOf(memberPost.getInt("decent"))); postFieldValuePair.put("Mtakes", String.valueOf(memberPost.getInt("Mtakes"))); postFieldValuePair.put("Mpost_shared", String.valueOf(memberPost.getInt("Mpost_shared"))); postFieldValuePair.put("Mvisits", String.valueOf(memberPost.getInt("Mvisits")));
                        parsedMemberPosts.add(postFieldValuePair);
                    }
                    posterIDPostesPair.put(memberID, parsedMemberPosts);
                }
            }
            //System.out.println(circleMemberIDPostPair);
        }

        if(memberInnerLevelList != null & memberInnerLevelList.length > 0){
            for (String memberID : memberInnerLevelList) {
                ArrayList<HashMap<String, String>> parsedMemberPosts = new ArrayList<>();
                if (!memberID.isBlank()) {
                    ResultSet userProFileActivity = puller.simplePull(String.format("SELECT * from weeklydose_profileactivity_two WHERE profile_id = %s LIMIT 1;", memberID.trim()), true, false);
                    String userProfilePic = userProFileActivity.next() ? String.valueOf(userProFileActivity.getString("profile_pic")) : null;
                    ResultSet memberPost = puller.simplePull(String.format(queryInString, memberID, postCountLimit), true, false);
                    if(memberPost.next() & this.isPostCountGreterThanZero == false) this.isPostCountGreterThanZero = true;

                    while (memberPost.next()) {
                        HashMap<String, String> postFieldValuePair = new HashMap<>();LocalDateTime Mpostdt = LocalDateTime.parse(String.valueOf(memberPost.getDate("Mdate")) + "T" + String.valueOf(memberPost.getTime("Mdate")));
                        DateTimeFormatter dtFormater = DateTimeFormatter.ofPattern("MMM dd, yyyy, HH:mm a");
                        String MpostdtStr  = Mpostdt.format(dtFormater);
                        postFieldValuePair.put("MposterID", memberID); postFieldValuePair.put("profile_pic", userProfilePic); postFieldValuePair.put("MpostID", String.valueOf(memberPost.getInt("id"))); postFieldValuePair.put("Mpost_type", memberPost.getString("Mdate")); postFieldValuePair.put("Mdate", MpostdtStr); postFieldValuePair.put("Mtitle", memberPost.getString("Mtitle")); postFieldValuePair.put("Mcontents", memberPost.getString("Mcontents")); postFieldValuePair.put("Mvisits", String.valueOf(memberPost.getInt("Mvisits"))); postFieldValuePair.put("Msurge_rate", String.valueOf(memberPost.getInt("Msurge_rate"))); postFieldValuePair.put("validation", String.valueOf(memberPost.getInt("validation"))); postFieldValuePair.put("decent", String.valueOf(memberPost.getInt("decent"))); postFieldValuePair.put("Mtakes", String.valueOf(memberPost.getInt("Mtakes"))); postFieldValuePair.put("Mpost_shared", String.valueOf(memberPost.getInt("Mpost_shared"))); postFieldValuePair.put("Mvisits", String.valueOf(memberPost.getInt("Mvisits")));
                        parsedMemberPosts.add(postFieldValuePair);
                    }
                    posterIDPostesPair.put(memberID, parsedMemberPosts);
                }
            }
            //System.out.println(circleMemberIDPostPair);
        }

        if(memberOuterLevelList != null & memberOuterLevelList.length > 0){
            for (String memberID : memberOuterLevelList) {
                ArrayList<HashMap<String, String>> parsedMemberPosts = new ArrayList<>();
                if (!memberID.isBlank()) {
                    ResultSet userProFileActivity = puller.simplePull(String.format("SELECT * from weeklydose_profileactivity_two WHERE profile_id = %s LIMIT 1;", memberID.trim()), true, false);
                    String userProfilePic = userProFileActivity.next() ? String.valueOf(userProFileActivity.getString("profile_pic")) : null;
                    ResultSet memberPost = puller.simplePull(String.format(queryInString, memberID, postCountLimit), true, false);
                    if(memberPost.next() & this.isPostCountGreterThanZero == false) this.isPostCountGreterThanZero = true;

                    while (memberPost.next()) {
                        HashMap<String, String> postFieldValuePair = new HashMap<>();LocalDateTime Mpostdt = LocalDateTime.parse(String.valueOf(memberPost.getDate("Mdate")) + "T" + String.valueOf(memberPost.getTime("Mdate")));
                        DateTimeFormatter dtFormater = DateTimeFormatter.ofPattern("MMM dd, yyyy, HH:mm a");
                        String MpostdtStr  = Mpostdt.format(dtFormater);
                        postFieldValuePair.put("MposterID", memberID); postFieldValuePair.put("profile_pic", userProfilePic); postFieldValuePair.put("MpostID", String.valueOf(memberPost.getInt("id"))); postFieldValuePair.put("Mpost_type", memberPost.getString("Mdate")); postFieldValuePair.put("Mdate", MpostdtStr); postFieldValuePair.put("Mtitle", memberPost.getString("Mtitle")); postFieldValuePair.put("Mcontents", memberPost.getString("Mcontents")); postFieldValuePair.put("Mvisits", String.valueOf(memberPost.getInt("Mvisits"))); postFieldValuePair.put("Msurge_rate", String.valueOf(memberPost.getInt("Msurge_rate"))); postFieldValuePair.put("validation", String.valueOf(memberPost.getInt("validation"))); postFieldValuePair.put("decent", String.valueOf(memberPost.getInt("decent"))); postFieldValuePair.put("Mtakes", String.valueOf(memberPost.getInt("Mtakes"))); postFieldValuePair.put("Mpost_shared", String.valueOf(memberPost.getInt("Mpost_shared"))); postFieldValuePair.put("Mvisits", String.valueOf(memberPost.getInt("Mvisits")));
                        parsedMemberPosts.add(postFieldValuePair);
                    }
                    posterIDPostesPair.put(memberID, parsedMemberPosts);
                }
            }
            //System.out.println(circleMemberIDPostPair);
        }

        return posterIDPostesPair;
    }

    @Override
    protected void doGet(HttpServletRequest Req, HttpServletResponse Resp){
        if(Req.getParameter("getUserPosts").trim().equals("1")){
            try{
                int postsOf = Integer.parseInt(Req.getParameter("poster"));
                HttpServletResponse headerConfigedResp = new Httpwkd().setResponseHeader(Resp, Req);
                AsyncContext asyncPullPosts = Req.startAsync(Req, headerConfigedResp);
                ServletRequest asyncPostReq = asyncPullPosts.getRequest();
                ServletResponse asyncPostResp = asyncPullPosts.getResponse();
                asyncPostResp.setContentType("application/json");

                UnitUserPosts postOwner = new UnitUserPosts(asyncPostReq, asyncPostResp, postsOf);
                pullTargetPostsQueue.put(postOwner);

                while(!pullTargetPostsQueue.isEmpty()){
                    // outcome   recordsPulled   sqlCRUD_time_milliseconds   sqlCRUD_time_seconds
                    HashMap postPullFate = pullTargetPostsQueue.take().populatePushPosts();
                    if(postPullFate.get("outcome").equals("success")){
                        DBqueryHelperLogger.log(Level.FINE, String.format("@DBqueryHelperLedge class, @@UnitUserPosts class, User page post has been queried properly. A total of %s post records have been pulled and sent to client.", String.valueOf(postPullFate.get("recordsPulled"))));
                    }
                    else if(postPullFate.get("outcome").equals("failed")){
                        DBqueryHelperLogger.log(Level.SEVERE, "@DBqueryHelperLedge class, @@UnitUserPosts class, User page post wasn't queried properly.");
                    }
                }

                asyncPullPosts.complete();
            }
            catch(Exception ex){
                ex.printStackTrace();
            }
        }

    }

    @Override
    protected void doPost(HttpServletRequest Req, HttpServletResponse Resp){
        try{
            SqlConnectorWkd puller = new SqlConnectorWkd();
            // user_managment_yourcircle     user_managment_main_post
            if(Req.getParameter("callingFor").trim().equals("get_circle_members_post")){
                try{
                    synchronized (puller) {
                        HashMap<String, ArrayList<HashMap<String, String>>> allPulledRecords = new HashMap<>();
                        ResultSet allCircleMembers = puller.simplePull(String.format("SELECT * FROM user_managment_yourcircle WHERE \"UID_id\" = %s", Req.getParameter("circlesFor")), true, false);

                        while (allCircleMembers.next()) {
                            try {
                                ResultSet RecordCountlimitRecord = puller.simplePull("SELECT * FROM learning_system_limits WHERE variable = 'circle_members_pulled_posts_count_limit' LIMIT 1;", true, false);
                                Integer RecordCountLimit = RecordCountlimitRecord.next() ? RecordCountlimitRecord.getInt("upper_cap") : 3;
                                allPulledRecords = this.leveledCircleMemberPosts(puller, "SELECT * from user_managment_main_post WHERE \"MposterID_id\" = %s ORDER BY \"Mdate\" DESC LIMIT %s;", allCircleMembers, RecordCountLimit);
                            }
                            catch (SQLException SqlEx) {
                                SqlEx.printStackTrace();
                            }
                        }
                        //System.out.println(allPulledRecords);

                        Resp.setContentType("application/json");
                        //[id, MpostID, Mpost_type, Mdate, Mtitle, Mcontents, Mpicture0, Mpicture1, Mpicture2, Mpicture3, Mpicture4, Mpicture5, Mvideo0, Mvideo1, Mvideo2, Mvisits, Msurge_rate, Mtakes, Mtimer, Mlifespan, Mlocation, validation, decent, Mpost_shared, MVideo_post_description, MArticle_link, MposterID_id, MposterActivity_id]

                        JSONObject allPostesJSON = new JSONObject(allPulledRecords);


                        PrintWriter out = Resp.getWriter();

                        if (Resp.getHeaderNames().contains(this.responseHeaders[0])) {
                            Resp.setHeader(this.responseHeaders[0], Req.getHeader("Origin"));
                        } else {
                            Resp.setHeader(this.responseHeaders[0], Req.getHeader("Origin"));
                        }

                        Resp.setHeader(this.responseHeaders[1], "true");
                        Resp.setHeader(this.responseHeaders[2], "POST, GET, OPTIONS, DELETE");
                        Resp.setHeader(this.responseHeaders[3], "3000");
                        Resp.setHeader(this.responseHeaders[4], "*");
                        Resp.setHeader(this.responseHeaders[5], "Keep-Alive");
                        Resp.setHeader("Access-Control-Expose-Headers", "*");
                        Resp.addHeader("isPostCountGreterThanZero", String.valueOf(this.isPostCountGreterThanZero));

                        out.append(allPostesJSON.toString());
                        out.flush();
                        System.out.println(allPostesJSON);
                    }
                }
                catch(SQLException sqlEx){
                    sqlEx.printStackTrace();
                    Logger.getLogger(Logger.GLOBAL_LOGGER_NAME).log(Level.WARNING, "@DBqueryHelper :: DBqueryHelperLedge(Servlet) | Couldn't pull circle members posts for the user in the request parameter.");
                }
            }
            else if(Req.getParameter("callingFor").trim().equals("targetedLookup")){
                if (Resp.getHeaderNames().contains(this.responseHeaders[0])) {
                    Resp.setHeader(this.responseHeaders[0], Req.getHeader("Origin"));
                } else {
                    Resp.setHeader(this.responseHeaders[0], Req.getHeader("Origin"));
                }
                Resp.setHeader(this.responseHeaders[1], "true");
                Resp.setHeader(this.responseHeaders[2], "POST, GET, OPTIONS, DELETE");
                Resp.setHeader(this.responseHeaders[3], "3000");
                Resp.setHeader(this.responseHeaders[4], "*");
                Resp.setHeader(this.responseHeaders[5], "Keep-Alive");
                Resp.setHeader("Access-Control-Expose-Headers", "*");
                Resp.setContentType("application/json");

                AsyncContext targetedAyncContext = Req.startAsync(Req, Resp);
                ServletRequest asyncReq = targetedAyncContext.getRequest();
                ServletResponse asyncResp = targetedAyncContext.getResponse();
                TargetedUserSearch incomingSearch = new TargetedUserSearch(asyncReq.getParameter("target"), asyncResp);
                targetedSearchQueue.put(incomingSearch);
                while(!targetedSearchQueue.isEmpty()){
                    TargetedUserSearch firstIn = targetedSearchQueue.poll(5, TimeUnit.SECONDS);
                    Boolean targetResultSent = firstIn.sendResult();
                    if(targetResultSent == true) targetedAyncContext.complete();
                }
            }
            else if(Req.getParameter("callingFor").trim().equals("setServerRecognitionKey")){
                Boolean successful = false;
                JSONObject body = new JSONObject(Req.getReader().read());
                System.out.println("\n \t setServerRecognitionKey is receving HTTP call. \n");
                if(!body.isEmpty()){
                    String dest = body.getString("dest");
                    String recognitionKey = body.getString(Base64.getEncoder().encodeToString(body.getString("key").getBytes()));

                    FileManagerWkd fileMgr = new FileManagerWkd(dest);
                    successful = fileMgr.write(recognitionKey);

                    JSONObject recognitionKeyResponse = new JSONObject(Map.of("responder", "DBqueryHelper", "requester", "authServer", "outcome", successful, "time", LocalDateTime.now().toString()));

                    System.out.println("\n \t setServerRecognitionKey  dest :::   " + dest + " \t recognitionKey :::   " + recognitionKey + "\n");
                    System.out.println("\n \t setServerRecognitionKey JSON response :::   " +  recognitionKeyResponse.toString() + "\n");
                    setResponseHeader(Req, Resp, "application/json");

                    AsyncContext targetedAyncContext = Req.startAsync(Req, Resp);
                    ServletRequest asyncReq = targetedAyncContext.getRequest();
                    ServletResponse asyncResp = targetedAyncContext.getResponse();

                    PrintWriter out = asyncResp.getWriter();
                    out.write(recognitionKeyResponse.toString());
                    out.flush();
                }
            }
        }
        catch(Exception ex){
            ex.printStackTrace();
        }
    }

    /**
     * Returns a short description of the servlet.
     *
     * @return a String containing servlet description
     */
    @Override
    public String getServletInfo() {
        return "Short description";
    }// </editor-fold>

}
