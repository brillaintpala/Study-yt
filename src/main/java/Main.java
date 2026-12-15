package in.studytube.focus;

import android.app.Activity;
import android.os.Bundle;
import android.webkit.*;
import java.io.*;
import java.net.*;
import java.util.concurrent.*;
import org.json.*;
import org.schabi.newpipe.extractor.*;
import org.schabi.newpipe.extractor.downloader.*;
import org.schabi.newpipe.extractor.stream.*;

public class Main extends Activity {
    WebView web;
    ExecutorService worker = Executors.newSingleThreadExecutor();
    volatile int generation;

    static class Http extends Downloader {
        public Response execute(Request r) throws IOException {
            HttpURLConnection c = (HttpURLConnection)new URL(r.url()).openConnection();
            try {
                c.setConnectTimeout(10000);
                c.setReadTimeout(15000);
                c.setRequestMethod(r.httpMethod());
                c.setRequestProperty("User-Agent", "Mozilla/5.0 (X11; Linux x86_64) AppleWebKit/537.36 Chrome/131.0.0.0 Safari/537.36");
                r.headers().forEach((key, values) -> c.setRequestProperty(key, String.join(", ", values)));
                if (r.dataToSend()!=null) {
                    c.setDoOutput(true);
                    try(OutputStream out=c.getOutputStream()){out.write(r.dataToSend());}
                }
                int code=c.getResponseCode();
                ByteArrayOutputStream body=new ByteArrayOutputStream();
                try(InputStream in=code>=400?c.getErrorStream():c.getInputStream()) {
                    byte[] buffer=new byte[8192];
                    if(in!=null) for(int n;(n=in.read(buffer))!=-1;) body.write(buffer,0,n);
                }
                return new Response(code,c.getResponseMessage(),c.getHeaderFields(),body.toString("UTF-8"),c.getURL().toString());
            } finally {c.disconnect();}
        }
    }

    void search(String query){
        int token=++generation;
        worker.execute(()->{
            if(token!=generation)return;
            JSONArray list=new JSONArray();
            try {
                var extractor=ServiceList.YouTube.getSearchExtractor(query+" lecture");
                extractor.fetchPage();
                for(Object item:extractor.getInitialPage().getItems()){
                    if(!(item instanceof StreamInfoItem v) || v.getStreamType()!=StreamType.VIDEO_STREAM)continue;
                    if(!Gate.allow(v.getUploaderName(),v.getName(),v.getDuration()))continue;
                    String id=android.net.Uri.parse(v.getUrl()).getQueryParameter("v");
                    if(id==null || !id.matches("[a-zA-Z0-9_-]{11}"))continue;
                    list.put(new JSONObject().put("id",id).put("title",v.getName()).put("channel",v.getUploaderName()).put("seconds",v.getDuration()));
                }
                send(token,list.toString());
            } catch(Exception e){send(token,"null");}
        });
    }
    void send(int token,String data){
        runOnUiThread(()->{if(token==generation)web.evaluateJavascript("receive("+data+")",null);});
    }
    public void onCreate(Bundle b){
        super.onCreate(b);
        NewPipe.init(new Http());
        web=new WebView(this);
        setContentView(web);
        web.getSettings().setJavaScriptEnabled(true);
        web.getSettings().setDomStorageEnabled(true);
        web.getSettings().setAllowFileAccess(false);
        web.setWebChromeClient(new WebChromeClient());
        web.setWebViewClient(new WebViewClient(){
            public boolean shouldOverrideUrlLoading(WebView w,WebResourceRequest r){
                if(!r.isForMainFrame())return !"www.youtube.com".equals(r.getUrl().getHost());
                if("study".equals(r.getUrl().getScheme())){
                    String q=r.getUrl().getQueryParameter("q");
                    if(q!=null && q.length()<=150)search(q);
                }
                return true;
            }
        });
        try(BufferedReader in=new BufferedReader(new InputStreamReader(getAssets().open("index.html")))){
            web.loadDataWithBaseURL("https://in.studytube.focus/",String.join("\n",in.lines().toArray(String[]::new)),"text/html","UTF-8",null);
        }catch(IOException e){throw new IllegalStateException(e);}
    }
    public void onBackPressed(){web.evaluateJavascript("back()",v->{if("false".equals(v))finish();});}
    protected void onPause(){web.onPause();super.onPause();}
    protected void onResume(){super.onResume();web.onResume();}
    protected void onDestroy(){generation++;worker.shutdownNow();web.destroy();super.onDestroy();}
}
