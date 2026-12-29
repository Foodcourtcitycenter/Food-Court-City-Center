package com.foodcourtcitycentre.app;

import android.app.Activity;
import android.os.Bundle;
import android.os.Handler;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.view.Gravity;
import android.webkit.*;
import android.content.Intent;
import android.net.Uri;
import android.widget.*;

public class MainActivity extends Activity {
 private static final String SITE="https://food-court-city-center.onrender.com";
 private WebView web;
 private TextView bt,bs;
 private Handler handler=new Handler();
 private int slide=0;
 private String[] titles={"NEW YEAR SPECIAL OFFERS","CRUNCHY CHICKEN BUCKETS","YOUR FAVOURITE FOOD, ONE PLACE"};
 private String[] subs={"Delicious deals starting from Rs. 350","Big buckets. Bigger happiness!","Order now from Food Court City Centre"};
 private GradientDrawable shape(int c,int r){GradientDrawable d=new GradientDrawable();d.setColor(c);d.setCornerRadius(r);return d;}
 private TextView label(String s,int z,int c,boolean bold){TextView t=new TextView(this);t.setText(s);t.setTextSize(z);t.setTextColor(c);if(bold)t.setTypeface(null,Typeface.BOLD);return t;}
 private LinearLayout col(){LinearLayout l=new LinearLayout(this);l.setOrientation(1);return l;}
 @Override public void onCreate(Bundle b){super.onCreate(b);getWindow().setStatusBarColor(Color.rgb(20,27,42));getWindow().setNavigationBarColor(Color.rgb(20,27,42));home();rotate();}
 private void home(){
  LinearLayout root=col();root.setBackgroundColor(0xfff5f6f8);
  LinearLayout head=new LinearLayout(this);head.setGravity(Gravity.CENTER_VERTICAL);head.setPadding(18,15,18,15);head.setBackgroundColor(0xff141b2a);
  TextView logo=label("FOOD COURT\nCITY CENTRE",19,Color.WHITE,true);head.addView(logo,new LinearLayout.LayoutParams(0,-2,1));
  TextView search=label("⌕  Search food",14,Color.WHITE,false);search.setPadding(14,10,14,10);search.setBackground(shape(0xff30394b,40));head.addView(search);search.setOnClickListener(v->page(SITE+"#menu"));root.addView(head);
  ScrollView sc=new ScrollView(this);LinearLayout body=col();body.setPadding(16,16,16,20);
  LinearLayout banner=col();banner.setPadding(20,23,20,20);banner.setBackground(shape(0xffad2a26,22));
  bt=label(titles[0],21,Color.WHITE,true);bs=label(subs[0],14,Color.WHITE,false);bs.setPadding(0,8,0,14);banner.addView(bt);banner.addView(bs);
  TextView go=label("ORDER NOW   →",13,0xff252525,true);go.setGravity(Gravity.CENTER);go.setPadding(14,11,14,11);go.setBackground(shape(Color.WHITE,30));banner.addView(go);go.setOnClickListener(v->page(SITE+"#menu"));body.addView(banner);
  section(body,"Explore Categories","View all",SITE+"#menu");
  String[][] cats={{"🍳","Breakfast"},{"🍗","Crunchy Station"},{"🍕","Pizza"},{"🍔","Burgers"},{"☕","Coffee"},{"🍜","Korean Food"}};
  LinearLayout items=new LinearLayout(this);
  for(String[] c:cats){LinearLayout tile=col();tile.setGravity(Gravity.CENTER);tile.setPadding(8,12,8,12);tile.setBackground(shape(Color.WHITE,16));TextView e=label(c[0],25,Color.BLACK,false);e.setGravity(Gravity.CENTER);TextView n=label(c[1],11,0xff202838,true);n.setGravity(Gravity.CENTER);tile.addView(e);tile.addView(n);LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(112,88);p.setMargins(0,0,9,0);items.addView(tile,p);tile.setOnClickListener(v->page(SITE+"#menu"));}
  HorizontalScrollView hs=new HorizontalScrollView(this);hs.setHorizontalScrollBarEnabled(false);hs.addView(items);body.addView(hs);
  section(body,"Hot Offers  🔥","All offers",SITE+"#new-offers");
  offer(body,"TUESDAY OFFER","Chicken Lolly 20 pcs Bucket","Rs. 999");
  offer(body,"FRIDAY OFFER","8pcs Fried Chicken Bucket","Rs. 1,049");
  offer(body,"NEW YEAR SPECIAL","Burger Trio Offer","Rs. 899");
  section(body,"Order from Food Court","Full menu",SITE+"#menu");
  TextView menu=label("🍽   Browse the full menu, add to cart and checkout",14,0xff202838,true);menu.setPadding(17,19,17,19);menu.setBackground(shape(Color.WHITE,16));body.addView(menu);menu.setOnClickListener(v->page(SITE+"#menu"));
  TextView contact=label("📍 City Centre Mall, Kamalpokhari, Kathmandu\n☎ 014011579   |   WhatsApp: +977 976-8510414\nOpen daily 10:00 AM – 9:30 PM",12,0xff626a77,false);contact.setPadding(4,22,4,12);body.addView(contact);
  sc.addView(body);root.addView(sc,new LinearLayout.LayoutParams(-1,0,1));
  LinearLayout nav=new LinearLayout(this);nav.setBackgroundColor(Color.WHITE);String[] names={"⌂\nHome","▦\nMenu","🛒\nCart","☰\nOrders"};String[] urls={"",SITE+"#menu",SITE+"#cart",SITE+"#menu"};
  for(int i=0;i<4;i++){final int k=i;TextView n=label(names[i],12,i==0?0xffad2a26:0xff626a77,true);n.setGravity(Gravity.CENTER);n.setPadding(5,10,5,9);nav.addView(n,new LinearLayout.LayoutParams(0,-2,1));n.setOnClickListener(v->{if(k==0)home();else page(urls[k]);});}
  root.addView(nav);setContentView(root);web=null;
 }
 private void section(LinearLayout p,String s,String a,String url){LinearLayout l=new LinearLayout(this);l.setGravity(Gravity.CENTER_VERTICAL);l.setPadding(2,20,2,10);l.addView(label(s,18,0xff192131,true),new LinearLayout.LayoutParams(0,-2,1));TextView t=label(a+"  ›",12,0xffad2a26,true);l.addView(t);t.setOnClickListener(v->page(url));p.addView(l);}
 private void offer(LinearLayout p,String tag,String item,String price){LinearLayout c=new LinearLayout(this);c.setGravity(Gravity.CENTER_VERTICAL);c.setPadding(15,14,15,14);c.setBackground(shape(Color.WHITE,16));LinearLayout info=col();info.addView(label(tag,10,0xffad2a26,true));TextView it=label(item,15,0xff202838,true);it.setPadding(0,5,0,0);info.addView(it);c.addView(info,new LinearLayout.LayoutParams(0,-2,1));c.addView(label(price,16,0xffad2a26,true));LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(-1,-2);lp.setMargins(0,0,0,9);p.addView(c,lp);c.setOnClickListener(v->page(SITE+"#new-offers"));}
 private void rotate(){handler.postDelayed(new Runnable(){public void run(){slide=(slide+1)%titles.length;if(bt!=null){bt.setText(titles[slide]);bs.setText(subs[slide]);}handler.postDelayed(this,3500);}},3500);}
 private void page(String url){web=new WebView(this);web.getSettings().setJavaScriptEnabled(true);web.getSettings().setDomStorageEnabled(true);web.setWebChromeClient(new WebChromeClient());web.setWebViewClient(new WebViewClient(){@Override public boolean shouldOverrideUrlLoading(WebView v,WebResourceRequest r){Uri u=r.getUrl();if(u.getHost()!=null&&u.getHost().equals("food-court-city-center.onrender.com"))return false;try{startActivity(new Intent(Intent.ACTION_VIEW,u));}catch(Exception ignored){}return true;}});setContentView(web);web.loadUrl(url);}
 @Override public void onBackPressed(){if(web!=null&&web.canGoBack())web.goBack();else home();}
}