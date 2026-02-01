package org.wkd.customeModules;

import javax.servlet.ServletResponse;
import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.Arrays;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutionException;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.util.HashMap;



public class Httpwkd {
    
    protected final String[] responseHeaders = {"Access-Control-Allow-Origin", "Access-Control-Allow-Credentials", "Access-Control-Allow-Methods", "Access-Control-Max-Age", "Access-Control-Allow-Headers", "Connection", "Keep-Alive"};
    
    public Httpwkd() {
    }
    
    public HttpResponse getWKD(URI uris, Long timeouts) throws IOException, InterruptedException{
        HttpResponse resp = null;
        HttpRequest req = HttpRequest.newBuilder()
                .uri(uris)
                .timeout(Duration.ofSeconds(timeouts))
                .GET()//HttpRequest.BodyPublishers.ofString("chat_request_injection"))
                .build();
        //HttpServletRequest reqServlet = (HttpServletRequest)req;
        HttpClient client = HttpClient.newHttpClient();
        try{
            HttpResponse respReturn = client.send(req, HttpResponse.BodyHandlers.ofString());
            resp = respReturn;
        }
        catch(Exception ex){
            System.err.println("/ GET HTTP REQUEST EXCEPTION   /");
            ex.printStackTrace();
        }
        
        
        return resp;
    }
    
    public HttpResponse postWKD(URI uris, Long timeouts, String bodyToSend) throws IOException, InterruptedException{
        HttpClient client = HttpClient.newHttpClient();
        
        HttpRequest req = HttpRequest.newBuilder()
                .uri(uris)
                .timeout(Duration.ofSeconds(timeouts))
                .POST(HttpRequest.BodyPublishers.ofString(bodyToSend))
                .build();
        
        HttpResponse resp = client.send(req, HttpResponse.BodyHandlers.ofString());
        
        System.out.println(resp);
        return resp;
    }
    
    public HttpResponse getWKDAsync(URI uris, Long timeouts) throws IOException, InterruptedException, ExecutionException{
        // http://localhost:8900/chatwkd/sse_servlet/chatsse
        HttpResponse futureResponse;
        HttpRequest req = HttpRequest.newBuilder()
                .uri(uris)
                .timeout(Duration.ofSeconds(timeouts))
                .GET() //(HttpRequest.BodyPublishers.ofString("chat_request_injection"))
                .build();
        HttpClient client = HttpClient.newHttpClient();
        
        CompletableFuture getAsyncFuture= client.sendAsync(req, HttpResponse.BodyHandlers.ofString());
        
        synchronized(this){
            if(getAsyncFuture.isDone()){
                futureResponse = (HttpResponse) getAsyncFuture.get();
                System.out.println(futureResponse.body());
            }
            else{
                futureResponse = null;
            }
        }
        
        return futureResponse;
    }
    
    public HttpResponse postWKDAsync(URI uris, Long timeouts, String bodyToSend) throws IOException, InterruptedException, ExecutionException{
        HttpResponse futureResponse; 
        
        HttpClient client = HttpClient.newHttpClient();
        
        HttpRequest req = HttpRequest.newBuilder()
                .uri(uris)
                .timeout(Duration.ofSeconds(timeouts))
                .POST(HttpRequest.BodyPublishers.ofString(bodyToSend))
                .build();
        
        CompletableFuture getAsyncFuture= client.sendAsync(req, HttpResponse.BodyHandlers.ofString());
        
        synchronized(this){
            if(getAsyncFuture.isDone()){
                futureResponse = (HttpResponse) getAsyncFuture.get();
                System.out.println(futureResponse.body());
            }
            else{
                futureResponse = null;
            }
        }
        
        return futureResponse;
    }
    
    public HttpServletResponse setResponseHeader(HttpServletResponse httpServletResp, HttpServletRequest httpServletReq){
        httpServletResp = httpServletResp != null ? httpServletResp : null;
        if(httpServletResp != null){
            if (httpServletResp.getHeaderNames().contains(this.responseHeaders[0])) {
                httpServletResp.setHeader(this.responseHeaders[0], httpServletReq.getHeader("Origin"));
            } else {
                httpServletResp.addHeader(this.responseHeaders[0], httpServletReq.getHeader("Origin"));
            }
            httpServletResp.addHeader(this.responseHeaders[1], "true");
            httpServletResp.addHeader(this.responseHeaders[2], "POST, GET, OPTIONS, DELETE");
            httpServletResp.addHeader(this.responseHeaders[3], "3000");
            httpServletResp.addHeader(this.responseHeaders[4], "*");
            httpServletResp.addHeader(this.responseHeaders[5], "Keep-Alive");
            httpServletResp.addHeader("Access-Control-Expose-Headers", "*");
        }
        
        return httpServletResp;
    }

    public static void main(String[] args) throws IOException, InterruptedException{
        
    }
    
    
}
