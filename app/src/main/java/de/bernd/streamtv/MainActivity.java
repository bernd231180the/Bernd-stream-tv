package de.bernd.streamtv;

import android.app.*;
import android.os.*;
import android.content.*;
import android.graphics.Color;
import android.net.Uri;
import android.view.*;
import android.widget.*;
import java.io.*;
import java.net.*;
import java.util.*;

public class MainActivity extends Activity {
  static class Channel { String name, group, url; Channel(String n,String g,String u){name=n;group=g;url=u;} }
  ArrayList<Channel> channels=new ArrayList<>(); ArrayList<Channel> visible=new ArrayList<>();
  LinearLayout root, sidebar, listing; VideoView video; TextView status; String filter="Alle";
  Set<String> favorites=new HashSet<>();
  int bg=Color.rgb(12,17,27), panel=Color.rgb(24,32,46), accent=Color.rgb(49,124,245);
  @Override public void onCreate(Bundle b){super.onCreate(b);getWindow().getDecorView().setSystemUiVisibility(5894); favorites.addAll(getPreferences(0).getStringSet("favorites",new HashSet<String>())); showHome();}
  TextView label(String s,int size){ TextView t=new TextView(this);t.setText(s);t.setTextSize(size);t.setTextColor(Color.WHITE);t.setPadding(18,14,18,14);return t; }
  Button button(String s,Runnable r){Button b=new Button(this);b.setText(s);b.setTextColor(Color.WHITE);b.setBackgroundTintList(android.content.res.ColorStateList.valueOf(panel));b.setOnClickListener(v->r.run());b.setOnFocusChangeListener((v,f)->b.setBackgroundTintList(android.content.res.ColorStateList.valueOf(f?accent:panel)));return b;}
  void showHome(){
    root=new LinearLayout(this);root.setOrientation(LinearLayout.VERTICAL);root.setBackgroundColor(bg);setContentView(root);
    LinearLayout header=new LinearLayout(this);header.setGravity(Gravity.CENTER_VERTICAL);root.addView(header);
    header.addView(label("BERND STREAM TV",24),new LinearLayout.LayoutParams(0,-2,1));
    header.addView(button("M3U laden",this::askUrl));header.addView(button("Favoriten",()->{filter="Favoriten";refresh();}));header.addView(button("Alle Sender",()->{filter="Alle";refresh();}));
    status=label("M3U-Adresse eingeben, um zu starten",13);root.addView(status);
    LinearLayout body=new LinearLayout(this);root.addView(body,new LinearLayout.LayoutParams(-1,0,1));
    ScrollView left=new ScrollView(this);body.addView(left,new LinearLayout.LayoutParams(250,-1));sidebar=new LinearLayout(this);sidebar.setOrientation(1);left.addView(sidebar);
    ScrollView middle=new ScrollView(this);body.addView(middle,new LinearLayout.LayoutParams(350,-1));listing=new LinearLayout(this);listing.setOrientation(1);middle.addView(listing);
    video=new VideoView(this);body.addView(video,new LinearLayout.LayoutParams(0,-1,1));video.setOnErrorListener((mp,what,extra)->{status.setText("Wiedergabefehler: Stream oder Format nicht unterstützt");return true;});
    String saved=getPreferences(0).getString("m3u","");if(!saved.isEmpty())load(saved);else refresh();
  }
  void askUrl(){EditText input=new EditText(this);input.setSingleLine();input.setHint("https://anbieter.example/playlist.m3u");input.setText(getPreferences(0).getString("m3u",""));new AlertDialog.Builder(this).setTitle("M3U-Playlist URL").setView(input).setPositiveButton("Laden",(d,w)->{String u=input.getText().toString().trim();if(u.startsWith("https://")||u.startsWith("http://")){getPreferences(0).edit().putString("m3u",u).apply();load(u);}else Toast.makeText(this,"Bitte HTTP- oder HTTPS-Adresse eingeben",Toast.LENGTH_LONG).show();}).setNegativeButton("Abbrechen",null).show();}
  void load(String url){status.setText("Playlist wird geladen ...");new Thread(()->{try{HttpURLConnection c=(HttpURLConnection)new URL(url).openConnection();c.setConnectTimeout(12000);c.setReadTimeout(15000);c.setInstanceFollowRedirects(true);try(InputStream in=c.getInputStream()){BufferedReader reader=new BufferedReader(new InputStreamReader(in,"UTF-8"));ArrayList<Channel> parsed=new ArrayList<>();String line,name=null,group="Sonstige";while((line=reader.readLine())!=null && parsed.size()<20000){line=line.trim();if(line.startsWith("#EXTINF")){int comma=line.indexOf(',');name=comma>=0?line.substring(comma+1).trim():"Unbenannter Sender";group=attr(line,"group-title");if(group.isEmpty())group="Sonstige";}else if(!line.isEmpty()&&!line.startsWith("#")&&name!=null){if(line.startsWith("http://")||line.startsWith("https://"))parsed.add(new Channel(name,group,line));name=null;}}runOnUiThread(()->{channels=parsed;filter="Alle";status.setText(parsed.size()+" Sender geladen");refresh();});}finally{c.disconnect();}}catch(Exception e){runOnUiThread(()->status.setText("Playlist konnte nicht geladen werden: "+e.getMessage()));}}).start();}
  String attr(String line,String key){String pattern=key+"=\"";int a=line.indexOf(pattern);if(a<0)return "";a+=pattern.length();int b=line.indexOf('"',a);return b<0?"":line.substring(a,b);}
  void refresh(){if(listing==null)return;sidebar.removeAllViews();listing.removeAllViews();HashSet<String> groups=new HashSet<>();sidebar.addView(button("Alle",()->{filter="Alle";refresh();}));sidebar.addView(button("★ Favoriten",()->{filter="Favoriten";refresh();}));for(Channel c:channels)groups.add(c.group);ArrayList<String> sorted=new ArrayList<>(groups);Collections.sort(sorted);for(String g:sorted)sidebar.addView(button(g,()->{filter=g;refresh();}));visible.clear();for(Channel c:channels)if(filter.equals("Alle")||filter.equals(c.group)||(filter.equals("Favoriten")&&favorites.contains(c.url)))visible.add(c);listing.addView(label(filter+" ("+visible.size()+")",18));for(Channel c:visible){LinearLayout row=new LinearLayout(this);row.setOrientation(LinearLayout.HORIZONTAL);listing.addView(row);Button play=button(c.name,()->play(c));row.addView(play,new LinearLayout.LayoutParams(0,-2,1));row.addView(button(favorites.contains(c.url)?"★":"☆",()->{if(!favorites.add(c.url))favorites.remove(c.url);getPreferences(0).edit().putStringSet("favorites",new HashSet<>(favorites)).apply();refresh();}));} }
  void play(Channel c){try{status.setText("Jetzt: "+c.name);video.stopPlayback();video.setVideoURI(Uri.parse(c.url));video.start();}catch(Exception e){status.setText("Fehler: "+e.getMessage());}}
  @Override public void onBackPressed(){if(video!=null&&video.isPlaying()){video.stopPlayback();status.setText("Wiedergabe beendet");}else super.onBackPressed();}
  @Override protected void onDestroy(){if(video!=null)video.stopPlayback();super.onDestroy();}
}
