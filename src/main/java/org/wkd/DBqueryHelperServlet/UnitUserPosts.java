/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package org.wkd.DBqueryHelperServlet;

import org.wkd.customeModules.SqlConnectorWkd;
import javax.servlet.ServletRequest;
import javax.servlet.ServletResponse;
import java.io.IOException;
import java.io.PrintWriter;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.HashMap;

import org.json.JSONArray;

/**
 *
 * @author jacko
 */
public class UnitUserPosts {
    
    protected ServletRequest userRequest = null;
    protected ServletResponse userResponse = null;
    protected int IDpassed;
    
    public UnitUserPosts(ServletRequest req, ServletResponse resp, int userID){
        this.userRequest = req;
        this.userResponse = resp;
        this.IDpassed = userID;
    }
    
    public HashMap populatePushPosts(){
        HashMap transactionSuccess = new HashMap();
        ArrayList postData = new ArrayList();
        Long startTime = 0L;
        Long finishTime = 0L;

        try{
            SqlConnectorWkd cursor = new SqlConnectorWkd();
            startTime = System.currentTimeMillis();
            ResultSet posts = cursor.simplePull(String.format("SELECT *, auth_user.id as account_id FROM user_managment_main_post full JOIN weeklydose_profileactivity on user_managment_main_post.\"MposterActivity_id\" = weeklydose_profileactivity.id  full JOIN auth_user on user_managment_main_post.\"MposterID_id\"  = auth_user.id  WHERE user_managment_main_post.\"MposterID_id\" = '%s' order by user_managment_main_post.\"Mdate\" desc;", this.IDpassed), true, false);
            while (posts.next()) {
                HashMap unitPostData = new HashMap();

                unitPostData.put("id", posts.getInt("id"));
                unitPostData.put("MposterID", posts.getInt("account_id"));
                unitPostData.put("profile_pic", posts.getString("profile_pic"));
                unitPostData.put("Mtitle", posts.getString("Mtitle"));
                unitPostData.put("Mpost_type", posts.getString("Mpost_type"));
                unitPostData.put("Mdate", posts.getDate("Mdate"));
                unitPostData.put("title", posts.getString("Mtitle"));
                unitPostData.put("Mcontents", posts.getString("Mcontents"));
                unitPostData.put("Mvisits", posts.getInt("Mvisits"));
                unitPostData.put("Msurge_rate", posts.getInt("Msurge_rate"));
                unitPostData.put("Mtakes", posts.getInt("Mtakes"));
                unitPostData.put("Mtimer", posts.getInt("Mtimer"));
                unitPostData.put("Mlifespan", posts.getInt("Mlifespan"));
                unitPostData.put("validation", posts.getInt("validation"));
                unitPostData.put("decent", posts.getInt("decent"));
                unitPostData.put("Mpost_shared", posts.getInt("Mpost_shared"));
                unitPostData.put("Mlocation", posts.getString("Mlocation"));
                unitPostData.put("MVideo_post_description", posts.getString("MVideo_post_description"));
                unitPostData.put("MArticle_link", posts.getString("MArticle_link"));
                if (!posts.getString("Mpicture0").isEmpty()) {
                    unitPostData.put("Mpicture0", posts.getString("Mpicture0"));
                }
                if (!posts.getString("Mpicture1").isEmpty()) {
                    unitPostData.put("Mpicture1", posts.getString("Mpicture1"));
                }
                if (!posts.getString("Mpicture2").isEmpty()) {
                    unitPostData.put("Mpicture2", posts.getString("Mpicture2"));
                }
                if (!posts.getString("Mpicture3").isEmpty()) {
                    unitPostData.put("Mpicture3", posts.getString("Mpicture3"));
                }
                if (!posts.getString("Mpicture4").isEmpty()) {
                    unitPostData.put("Mpicture4", posts.getString("Mpicture4"));
                }
                if (!posts.getString("Mpicture5").isEmpty()) {
                    unitPostData.put("Mpicture5", posts.getString("Mpicture5"));
                }
                if (!posts.getString("Mvideo0").isEmpty()) {
                    unitPostData.put("Mvideo0", posts.getString("Mvideo0"));
                }
                if (!posts.getString("Mvideo1").isEmpty()) {
                    unitPostData.put("Mvideo1", posts.getString("Mvideo1"));
                }
                if (!posts.getString("Mvideo2").isEmpty()) {
                    unitPostData.put("Mvideo2", posts.getString("Mvideo2"));
                }

                postData.add(unitPostData);                
            }
            finishTime = System.currentTimeMillis();
            postData.add(String.valueOf((finishTime - startTime) / 1000));
            postData.add(String.valueOf((finishTime - startTime)));
            
            if (!postData.isEmpty()) {
                JSONArray postArrayJSON = new JSONArray(postData);

                PrintWriter out = this.userResponse.getWriter();
                out.write(postArrayJSON.toString());
                out.flush();
                transactionSuccess.put("outcome", "success");
                transactionSuccess.put("recordsPulled", String.valueOf(postData.size()));
                transactionSuccess.put("sqlCRUD_time_milliseconds", String.valueOf((finishTime - startTime)));
                transactionSuccess.put("sqlCRUD_time_seconds", String.valueOf((finishTime - startTime) / 1000));
            } else {
                transactionSuccess.put("outcome", "success");
                transactionSuccess.put("recordsPulled", String.valueOf(postData.size()));
                transactionSuccess.put("sqlCRUD_time_milliseconds", String.valueOf((finishTime - startTime)));
                transactionSuccess.put("sqlCRUD_time_seconds", String.valueOf((finishTime - startTime) / 1000));
            }

        }
        catch(IOException | SQLException ioEx){
            transactionSuccess.put("outcome", "failed");
            transactionSuccess.put("recordsPulled", "N/A");
            transactionSuccess.put("sqlCRUD_time_milliseconds", String.valueOf((finishTime - startTime)));
            transactionSuccess.put("sqlCRUD_time_seconds", String.valueOf((finishTime - startTime) / 1000));
            ioEx.printStackTrace();
        }
        
        return transactionSuccess;
    }
    
    public static void main(String[] args){
//[account_emailaddress, account_emailconfirmation, auth_group, auth_group_permissions, auth_permission, auth_user, auth_user_groups, auth_user_user_permissions, django_admin_log, django_content_type, django_migrations, django_session, django_site, learning_catagory, learning_catagory_filters, learning_common_core, learning_content_mapping, learning_country_profile, learning_cstore_live_data, learning_product_treand_tracker, learning_statichelp, learning_system_generic_responses, learning_system_limits, learning_urisdispenser, socialaccount_socialaccount, socialaccount_socialapp, socialaccount_socialapp_sites, socialaccount_socialtoken, user_managment_beter, user_managment_c_store, user_managment_c_store_announcement, user_managment_c_store_announcement_audience, user_managment_c_store_collab, user_managment_c_store_collab_members, user_managment_c_store_coowners, user_managment_c_store_deals, user_managment_c_store_message_center, user_managment_c_store_reward, user_managment_c_store_subscription, user_managment_cart_manager, user_managment_crew, user_managment_crew_all_excursion, user_managment_crew_connect, user_managment_crew_connect_group_mailbox_owners, user_managment_crew_crew_members, user_managment_crew_excursion_progress, user_managment_crew_role_apportunities, user_managment_crew_role_apportunities_target_excursions, user_managment_deals_centroid, user_managment_deals_centroid_patron, user_managment_excursion, user_managment_excursion_owner, user_managment_hobby, user_managment_hobby_fellowHobbists, user_managment_layaway_centroid, user_managment_layaway_centroid_patron, user_managment_main_post, user_managment_main_post_decended_by, user_managment_main_post_shared_by, user_managment_main_post_validated_by, user_managment_mainpost_comment, user_managment_mainpost_comment_comment_decended_by, user_managment_mainpost_comment_comment_validated_by, user_managment_mainpost_comment_reply, user_managment_mainpost_comment_reply_reply_decended_by, user_managment_mainpost_comment_reply_reply_validated_by, user_managment_mainpost_comment_subreply, user_managment_mentorship, user_managment_mentorship_participants, user_managment_post_takes, user_managment_product, user_managment_product_cluster, user_managment_product_watch, user_managment_profile_crew_activity, user_managment_profile_crew_activity_crew_active_member_of, user_managment_profile_crew_activity_crew_built_by, user_managment_profile_crew_activity_crew_decoupled_from, user_managment_profile_crew_activity_crew_nolonger_member_of, user_managment_projectissue, user_managment_projects, user_managment_projects_collaborators, user_managment_reviews, user_managment_reward_centroid, user_managment_reward_centroid_patron, user_managment_sell, user_managment_stash, user_managment_stash_catagory, user_managment_stash_inventory, user_managment_stash_report, user_managment_stash_request, user_managment_stash_session, user_managment_stash_stash_conceal, user_managment_stash_stash_pre_approved, user_managment_subscription_centroid, user_managment_subscription_centroid_patron, user_managment_transaction, user_managment_userpagemetrics, user_managment_waysandmeans, user_managment_yourcircle, user_managment_yourcircle_ascension, user_managment_yourcircle_blocked, user_managment_yourcircle_descension, user_managment_yourcircle_inner_circle, user_managment_yourcircle_inner_most_circle, user_managment_yourcircle_outer_circle, user_managment_yourcircle_tracers, user_managment_yourcircle_traces, weeklydoseSockethandler_chatcontent, weeklydoseSockethandler_chatcore, weeklydoseSockethandler_chatcore_allother, weeklydoseSockethandler_socketmod, weeklydose_account, weeklydose_chatdata, weeklydose_chatname, weeklydose_chatname_chat_participants, weeklydose_comment, weeklydose_dailyentry, weeklydose_newsite, weeklydose_profileactivity, weeklydose_profileactivity_two, weeklydose_recommnded, weeklydose_userlocation, weeklydose_usermiscellaneoussaves, weeklydose_usernoncachedactionhistory, weeklydose_wdmail]                    
            
// [id, MpostID, Mpost_type, Mdate, Mtitle, Mcontents, Mpicture0, Mpicture1, Mpicture2, Mpicture3, Mpicture4, 
// Mpicture5, Mvideo0, Mvideo1, Mvideo2, Mvisits, Msurge_rate, Mtakes, Mtimer, Mlifespan, Mlocation, validation,
// decent, Mpost_shared, MVideo_post_description, MArticle_link, MposterID_id, MposterActivity_id]

// [id, MpostID, Mpost_type, Mdate, Mtitle, Mcontents, Mpicture0, Mpicture1, Mpicture2, Mpicture3, Mpicture4, Mpicture5, Mvideo0, Mvideo1, Mvideo2, Mvisits, Msurge_rate, Mtakes, Mtimer, Mlifespan, Mlocation, validation, decent, Mpost_shared, MVideo_post_description, MArticle_link, MposterID_id, MposterActivity_id, id, profile_pic, avator, image_test, AIM, logged_in, privacy, visibility, account_level, profile_id, id, password, last_login, is_superuser, username, first_name, last_name, email, is_staff, is_active]
        /*try{
        SqlConnectorWkd cursor = new SqlConnectorWkd();
        System.out.println(cursor.summonTableFieldNames("user_managment_main_post"));
        }
        catch(SQLException S){
            S.printStackTrace();
        }
        */        
    }
}
