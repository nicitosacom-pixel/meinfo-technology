package technology.meinfo.studio;
import android.app.*;
import android.content.*;
import android.net.Uri;
import android.os.*;
import android.webkit.*;
import android.view.*;
import android.widget.Toast;
import java.io.*;
public class MainActivity extends Activity {
 WebView w;
 void toast(String message){runOnUiThread(()->Toast.makeText(this,message,Toast.LENGTH_LONG).show());}
 void outside(String target){
   try {startActivity(new Intent(Intent.ACTION_VIEW,Uri.parse(target)));}
   catch(Exception e){toast("Нет приложения для этой ссылки");}
 }
 public final class Studio {
  @JavascriptInterface public void exportApk(){runOnUiThread(()->{
   try{startActivityForResult(new Intent(Intent.ACTION_CREATE_DOCUMENT).addCategory(Intent.CATEGORY_OPENABLE).setType("application/vnd.android.package-archive").putExtra(Intent.EXTRA_TITLE,"MZDY-2.9.apk"),77);}
   catch(Exception e){toast("Не удалось открыть выбор папки");}
  });}
  @JavascriptInterface public void contact(String kind,String message){
   runOnUiThread(()->{
    String msg=message.substring(0,Math.min(1800,message.length()));
    switch(kind){
     case "chat": outside("https://t.me/NKTIIA_1"+(msg.isEmpty()?"":"?text="+Uri.encode(msg)));break;
     case "channel":outside("https://t.me/meinfoapp");break;
     case "web":outside("https://nicitosacom-pixel.github.io/meinfo-technology/");break;
     case "phone":try{startActivity(new Intent(Intent.ACTION_DIAL,Uri.parse("tel:+79340967744")));}catch(Exception e){toast("+7 934 096-77-44");}break;
     case "copy":((ClipboardManager)getSystemService(CLIPBOARD_SERVICE)).setPrimaryClip(ClipData.newPlainText("MEINFO",msg));toast("Заявка скопирована");break;
    }
   });
  }
  @JavascriptInterface public void bars(boolean light){runOnUiThread(()->{
   int color=light?0xfff6f5f3:0xff0a0a0d;Window win=getWindow();
   win.setStatusBarColor(color);win.setNavigationBarColor(color);
   if(Build.VERSION.SDK_INT>=30)win.getInsetsController().setSystemBarsAppearance(light?24:0,24);
   else win.getDecorView().setSystemUiVisibility(light?8208:0);
  });}
 }
 @Override public void onCreate(Bundle b){
  super.onCreate(b);w=new WebView(this);w.setBackgroundColor(0xff0a0a0d);
  w.setVerticalScrollBarEnabled(false);w.setHorizontalScrollBarEnabled(false);w.setOverScrollMode(View.OVER_SCROLL_NEVER);
  w.setOnApplyWindowInsetsListener((v,i)->{v.setPadding(i.getSystemWindowInsetLeft(),i.getSystemWindowInsetTop(),i.getSystemWindowInsetRight(),i.getSystemWindowInsetBottom());return i;});
  WebSettings s=w.getSettings();s.setJavaScriptEnabled(true);s.setDomStorageEnabled(true);s.setAllowFileAccess(false);s.setAllowContentAccess(false);s.setBlockNetworkLoads(true);
  w.setWebViewClient(new WebViewClient(){
    @Override public boolean shouldOverrideUrlLoading(WebView v, WebResourceRequest req){return true;}
    @Override public boolean shouldOverrideUrlLoading(WebView v,String url){return true;}
  });
  w.addJavascriptInterface(new Studio(),"Studio");setContentView(w);w.loadUrl("file:///android_asset/index.html");
 }
 @Override public void onActivityResult(int request,int result,Intent data){
  super.onActivityResult(request,result,data);
  if(request!=77||result!=RESULT_OK||data==null||data.getData()==null)return;
  Uri destination=data.getData();
  new Thread(()->{
   try{
    try(InputStream in=getAssets().open("MZDY-2.9.apk"); OutputStream out=getContentResolver().openOutputStream(destination,"wt")){
     byte[] buf=new byte[65536];int n;while((n=in.read(buf))!=-1)out.write(buf,0,n);
    }
    toast("MZDY-2.9.apk сохранён");
   } catch(Exception e){toast("Не удалось сохранить APK. Выбери другую папку.");}
  }).start();
 }
 @Override public void onBackPressed(){w.evaluateJavascript("window.backPage ? backPage() : false",x->{if(!"true".equals(x))finish();});}
}
