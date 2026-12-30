package com.foodcourtcitycentre.app;

import android.app.Activity;
import android.os.Bundle;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.content.Intent;
import android.net.Uri;
import android.view.Gravity;
import android.view.View;
import android.widget.*;
import org.json.JSONArray;
import java.util.*;

public class MainActivity extends Activity {
 private JSONArray menu=new JSONArray();
 private ArrayList<String> categories=new ArrayList<>();
 private LinkedHashMap<String,Integer> cart=new LinkedHashMap<>();
 private String screen="home", selectedCategory="";
 private LinearLayout root,body;
 private final int ink=0xff241f20, muted=0xff77716e, red=0xffa92727, orange=0xffef8b35, cream=0xfffff8f1, white=0xffffffff, line=0xffeee5dc;
 private GradientDrawable shape(int color,int radius){GradientDrawable d=new GradientDrawable();d.setColor(color);d.setCornerRadius(dp(radius));return d;}
 private int dp(int n){return (int)(n*getResources().getDisplayMetrics().density+.5f);}
 private TextView text(String s,int size,int color,boolean bold){TextView t=new TextView(this);t.setText(s);t.setTextSize(size);t.setTextColor(color);if(bold)t.setTypeface(Typeface.create("sans-serif-medium",Typeface.NORMAL));else t.setTypeface(Typeface.create("sans-serif",Typeface.NORMAL));t.setIncludeFontPadding(true);return t;}
 private LinearLayout vertical(){LinearLayout l=new LinearLayout(this);l.setOrientation(1);return l;}
 private LinearLayout horizontal(){LinearLayout l=new LinearLayout(this);l.setGravity(Gravity.CENTER_VERTICAL);return l;}
 private void padding(View v,int a,int b,int c,int d){v.setPadding(dp(a),dp(b),dp(c),dp(d));}
 private LinearLayout.LayoutParams margin(int bottom){LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(-1,-2);p.bottomMargin=dp(bottom);return p;}
 @Override public void onCreate(Bundle b){super.onCreate(b);getWindow().setStatusBarColor(0xff751b20);getWindow().setNavigationBarColor(0xff751b20);getWindow().getDecorView().setSystemUiVisibility(0);loadMenu();showHome();showNewYearOffer();}
 private void showNewYearOffer(){
  LinearLayout panel=vertical();
  GradientDrawable bg=new GradientDrawable(GradientDrawable.Orientation.TL_BR,new int[]{0xff71151b,0xffa51f25,0xffe78a31});
  bg.setCornerRadius(dp(22));panel.setBackground(bg);padding(panel,20,18,20,20);
  LinearLayout top=horizontal();
  TextView brand=text("FOOD COURT  •  CITY CENTRE",10,0xffffe4bd,true);
  top.addView(brand,new LinearLayout.LayoutParams(0,-2,1));
  TextView close=text("×",28,white,true);close.setGravity(Gravity.CENTER);top.addView(close,new LinearLayout.LayoutParams(dp(34),dp(34)));
  panel.addView(top);
  TextView festive=text("✨  HAPPY NEW YEAR  ✨",11,0xffffdc9a,true);festive.setGravity(Gravity.CENTER);padding(festive,0,12,0,3);panel.addView(festive);
  TextView heading=text("NEW YEAR\nOFFER",30,white,true);heading.setGravity(Gravity.CENTER);panel.addView(heading);
  TextView chicken=text("🍗",62,white,true);chicken.setGravity(Gravity.CENTER);padding(chicken,0,3,0,3);panel.addView(chicken);
  TextView item=text("8 PCS FRIED CHICKEN BUCKET",13,0xffffe6b8,true);item.setGravity(Gravity.CENTER);panel.addView(item);
  TextView old=text("Rs. 1649",18,0xffffd7ce,true);old.setGravity(Gravity.CENTER);old.setPaintFlags(old.getPaintFlags()|android.graphics.Paint.STRIKE_THRU_TEXT_FLAG);padding(old,0,8,0,0);panel.addView(old);
  TextView price=text("Rs. 1049",38,0xffffdf57,true);price.setGravity(Gravity.CENTER);panel.addView(price);
  TextView save=text("SAVE 37%",12,0xff7b1b1f,true);save.setGravity(Gravity.CENTER);padding(save,12,8,12,8);save.setBackground(shape(0xffffdf57,22));LinearLayout saveWrap=horizontal();saveWrap.setGravity(Gravity.CENTER);padding(saveWrap,0,7,0,13);saveWrap.addView(save);panel.addView(saveWrap);
  TextView cta=text("ORDER NOW  →",13,0xff7b1b1f,true);cta.setGravity(Gravity.CENTER);padding(cta,16,13,16,13);cta.setBackground(shape(white,24));panel.addView(cta);
  android.app.AlertDialog dialog=new android.app.AlertDialog.Builder(this).setView(panel).setCancelable(true).create();
  close.setOnClickListener(v->dialog.dismiss());
  cta.setOnClickListener(v->{dialog.dismiss();String c=findCategory("Crunchy Station");if(c!=null)showItems(c);else showCategories();});
  dialog.show();if(dialog.getWindow()!=null){dialog.getWindow().setBackgroundDrawableResource(android.R.color.transparent);dialog.getWindow().setLayout(getResources().getDisplayMetrics().widthPixels-dp(36),-2);}
 }

 private void loadMenu(){try{java.io.InputStream in=getAssets().open("menu.json");java.io.ByteArrayOutputStream out=new java.io.ByteArrayOutputStream();byte[] buf=new byte[4096];int n;while((n=in.read(buf))>0)out.write(buf,0,n);in.close();menu=new JSONArray(out.toString("UTF-8"));for(int i=0;i<menu.length();i++){String c=menu.getJSONArray(i).getString(0);if(!categories.contains(c))categories.add(c);}}catch(Exception e){Toast.makeText(this,"Menu could not be loaded",Toast.LENGTH_LONG).show();}}
 private void shell(){root=vertical();root.setBackgroundColor(cream);LinearLayout top=horizontal();padding(top,18,13,18,13);top.setBackgroundColor(0xff7f2025);
  ImageView logo=new ImageView(this);try{logo.setImageResource(R.drawable.ic_launcher);}catch(Exception ignored){}logo.setScaleType(ImageView.ScaleType.CENTER_CROP);GradientDrawable clip=shape(white,15);logo.setBackground(clip);logo.setClipToOutline(true);top.addView(logo,new LinearLayout.LayoutParams(dp(43),dp(43)));
  LinearLayout brand=vertical();padding(brand,11,0,0,0);brand.addView(text("FOOD COURT",17,white,true));brand.addView(text("CITY CENTRE  •  KATHMANDU",9,0xffffd9c1,true));top.addView(brand,new LinearLayout.LayoutParams(0,-2,1));
  TextView cartBtn=text("🛒  "+cartCount(),14,white,true);cartBtn.setGravity(Gravity.CENTER);padding(cartBtn,12,10,12,10);cartBtn.setBackground(shape(0xffa83a36,22));top.addView(cartBtn);cartBtn.setOnClickListener(v->showCart());root.addView(top);
  ScrollView scroll=new ScrollView(this);scroll.setFillViewport(true);body=vertical();padding(body,16,16,16,24);scroll.addView(body);root.addView(scroll,new LinearLayout.LayoutParams(-1,0,1));
  LinearLayout nav=horizontal();nav.setBackgroundColor(white);nav.setElevation(dp(10));String[] icons={"⌂","▦","🛒"};String[] labels={"Home","Menu","Cart"};String[] keys={"home","categories","cart"};for(int i=0;i<3;i++){final String k=keys[i];LinearLayout cell=vertical();cell.setGravity(Gravity.CENTER);padding(cell,4,7,4,7);TextView icon=text(icons[i],25,screen.equals(k)?red:muted,true);icon.setGravity(Gravity.CENTER);cell.addView(icon,new LinearLayout.LayoutParams(-1,dp(31)));TextView label=text(labels[i],13,screen.equals(k)?red:muted,true);label.setGravity(Gravity.CENTER);cell.addView(label);nav.addView(cell,new LinearLayout.LayoutParams(0,dp(62),1));cell.setOnClickListener(v->{if(k.equals("home"))showHome();else if(k.equals("categories"))showCategories();else showCart();});}root.addView(nav);setContentView(root);}
 private int cartCount(){int n=0;for(int q:cart.values())n+=q;return n;}
 private void heading(String title,String sub){LinearLayout h=vertical();TextView t=text(title,20,ink,true);h.addView(t);if(sub!=null){TextView s=text(sub,12,muted,false);padding(s,0,3,0,0);h.addView(s);}padding(h,1,13,1,10);body.addView(h);}
 private void showHome(){screen="home";shell();
  LinearLayout hero=vertical();padding(hero,20,20,20,20);
  GradientDrawable heroBg=new GradientDrawable(GradientDrawable.Orientation.TL_BR,new int[]{0xff741b21,0xffa52c2c,0xffe47a37});heroBg.setCornerRadius(dp(24));hero.setBackground(heroBg);hero.setElevation(dp(3));
  LinearLayout badge=horizontal();TextView dot=text("●",9,0xffffd5a8,true);badge.addView(dot);TextView eyebrow=text("  WELCOME TO FOOD COURT CITY CENTRE",9,0xffffe2ca,true);badge.addView(eyebrow);hero.addView(badge);
  TextView title=text("Good food.\nGreat moments.",29,white,true);padding(title,0,13,0,7);hero.addView(title);
  hero.addView(text("Discover your favourites, freshly made for every craving.",12,0xffffeee7,false));
  LinearLayout action=horizontal();padding(action,0,18,0,0);TextView cta=text("EXPLORE MENU  →",11,0xff812127,true);cta.setGravity(Gravity.CENTER);padding(cta,15,11,15,11);cta.setBackground(shape(0xfffff4e9,24));action.addView(cta);hero.addView(action);hero.setOnClickListener(v->showCategories());body.addView(hero,margin(16));
  LinearLayout strip=horizontal();strip.setBackground(shape(white,15));padding(strip,13,12,13,12);
  LinearLayout hours=vertical();hours.addView(text("OPEN DAILY",9,red,true));padding(hours,0,3,0,0);hours.addView(text("10 AM – 9:30 PM",12,ink,true));strip.addView(hours,new LinearLayout.LayoutParams(0,-2,1));
  View divider=new View(this);divider.setBackgroundColor(line);strip.addView(divider,new LinearLayout.LayoutParams(dp(1),dp(31)));
  LinearLayout location=vertical();padding(location,13,0,0,0);location.addView(text("FIND US",9,red,true));padding(location,0,3,0,0);location.addView(text("Kamalpokhari, Kathmandu",11,ink,true));strip.addView(location,new LinearLayout.LayoutParams(0,-2,1));body.addView(strip,margin(19));
  heading("Explore food stations","A delicious choice for every mood");String[] quick={"Breakfast","Crunchy Station","Pizza","Burger","Coffee","Korean"};int shown=0;for(String c:quick){String found=findCategory(c);if(found!=null)categoryCard(found,shown++);}
  TextView all=text("VIEW ALL FOOD STATIONS  →",11,red,true);padding(all,2,8,2,18);body.addView(all);all.setOnClickListener(v->showCategories());
  heading("Today’s highlights","Special picks from Food Court City Centre");offer("TUESDAY SPECIAL","Chicken Lolly 20 pcs Bucket","Rs. 999");offer("FRIDAY SPECIAL","8pcs Fried Chicken Bucket","Rs. 1,049");offer("NEW YEAR SPECIAL","Burger Trio Offer","Rs. 899");
  LinearLayout contact=vertical();GradientDrawable contactBg=new GradientDrawable(GradientDrawable.Orientation.TL_BR,new int[]{0xff292326,0xff4a2929});contactBg.setCornerRadius(dp(18));contact.setBackground(contactBg);padding(contact,17,16,17,16);contact.addView(text("COME HUNGRY. LEAVE HAPPY.",10,0xffffc58e,true));padding(contact,0,7,0,0);contact.addView(text("Food Court City Centre",17,white,true));padding(contact,0,5,0,0);contact.addView(text("City Centre Mall, Kamalpokhari, Kathmandu",11,0xffeee4df,false));padding(contact,0,8,0,0);contact.addView(text("Call 014011579  •  WhatsApp +977 976-8510414",10,0xffffd8c4,true));body.addView(contact);
 }
 private String findCategory(String wanted){for(String c:categories)if(c.equalsIgnoreCase(wanted)||c.toLowerCase(Locale.ROOT).contains(wanted.toLowerCase(Locale.ROOT)))return c;return null;}
 private void categoryCard(String c,int index){LinearLayout tile=horizontal();tile.setBackground(shape(white,16));tile.setElevation(dp(2));padding(tile,15,16,14,16);String[] emojis={"🍳","🍗","🍕","🍔","☕","🍜","🥗","🍰"};TextView ico=text(emojis[index%emojis.length],22,ink,true);tile.addView(ico);LinearLayout info=vertical();padding(info,12,0,0,0);info.addView(text(c,14,ink,true));info.addView(text(itemCount(c)+" menu items",10,muted,false));tile.addView(info,new LinearLayout.LayoutParams(0,-2,1));tile.addView(text("›",25,red,true));body.addView(tile,margin(9));tile.setOnClickListener(v->showItems(c));}
 private int itemCount(String c){int n=0;for(int i=0;i<menu.length();i++)try{if(menu.getJSONArray(i).getString(0).equals(c))n++;}catch(Exception ignored){}return n;}
 private void offer(String tag,String item,String price){LinearLayout card=horizontal();card.setBackground(shape(white,14));padding(card,14,13,14,13);LinearLayout info=vertical();info.addView(text(tag,9,red,true));padding(info,0,4,0,0);info.addView(text(item,14,ink,true));card.addView(info,new LinearLayout.LayoutParams(0,-2,1));TextView p=text(price,15,red,true);card.addView(p);body.addView(card,margin(8));}
 private void showCategories(){screen="categories";shell();heading("All categories","Choose a station to explore its menu");int i=0;for(String c:categories)categoryCard(c,i++);}
 private void showItems(String category){screen="items";selectedCategory=category;shell();TextView back=text("←  ALL CATEGORIES",11,red,true);padding(back,1,0,0,14);body.addView(back);back.setOnClickListener(v->showCategories());heading(category,itemCount(category)+" delicious choices");for(int i=0;i<menu.length();i++)try{JSONArray a=menu.getJSONArray(i);if(a.getString(0).equals(category))itemRow(a.getString(1),a.getInt(2));}catch(Exception ignored){}}
 private void itemRow(String name,int price){LinearLayout wrap=vertical();LinearLayout card=horizontal();card.setGravity(Gravity.CENTER_VERTICAL);padding(card,15,18,15,18);LinearLayout info=vertical();info.setGravity(Gravity.CENTER_VERTICAL);TextView title=text(name,16,ink,true);title.setMaxLines(4);info.addView(title);padding(info,0,6,0,0);info.addView(text("Rs. "+price,15,ink,true));card.addView(info,new LinearLayout.LayoutParams(0,-2,1));TextView add=text("ADD",15,0xff398b52,true);add.setGravity(Gravity.CENTER);padding(add,23,12,23,12);GradientDrawable outline=shape(white,15);outline.setStroke(dp(1),0xff79aa85);add.setBackground(outline);LinearLayout.LayoutParams ap=new LinearLayout.LayoutParams(dp(112),dp(48));ap.leftMargin=dp(12);card.addView(add,ap);wrap.addView(card);View divider=new View(this);divider.setBackgroundColor(0xffeeeeee);wrap.addView(divider,new LinearLayout.LayoutParams(-1,dp(1)));body.addView(wrap);add.setOnClickListener(v->{String key=name+"|"+price;cart.put(key,cart.containsKey(key)?cart.get(key)+1:1);add.setText("ADDED ✓");add.setTextColor(0xff398b52);Toast.makeText(this,"Added to your cart",Toast.LENGTH_SHORT).show();});}
 private void showCart(){screen="cart";shell();heading("Your cart","Review your order before placing");if(cart.isEmpty()){LinearLayout empty=vertical();empty.setGravity(Gravity.CENTER);padding(empty,15,45,15,45);empty.addView(text("🛍",38,ink,true));padding(empty,0,12,0,0);empty.addView(text("Your cart is waiting",18,ink,true));padding(empty,0,6,0,0);empty.addView(text("Explore the menu and add your favourites.",12,muted,false));TextView browse=text("BROWSE MENU  →",12,red,true);padding(browse,0,20,0,0);empty.addView(browse);browse.setOnClickListener(v->showCategories());body.addView(empty);return;}
  int total=0;for(String key:new ArrayList<>(cart.keySet())){String[] p=key.split("\\|");String name=p[0];int price=Integer.parseInt(p[1]),q=cart.get(key);total+=price*q;LinearLayout r=horizontal();r.setBackground(shape(white,13));padding(r,12,12,12,12);LinearLayout details=vertical();details.addView(text(name,13,ink,true));padding(details,0,4,0,0);details.addView(text("Rs. "+price+" each",11,muted,false));r.addView(details,new LinearLayout.LayoutParams(0,-2,1));TextView minus=text("−",19,red,true);minus.setGravity(Gravity.CENTER);r.addView(minus);TextView qty=text(" "+q+" ",14,ink,true);qty.setGravity(Gravity.CENTER);r.addView(qty);TextView plus=text("+",19,red,true);plus.setGravity(Gravity.CENTER);r.addView(plus);body.addView(r,margin(8));minus.setOnClickListener(v->{int n=cart.get(key)-1;if(n<=0)cart.remove(key);else cart.put(key,n);showCart();});plus.setOnClickListener(v->{cart.put(key,cart.get(key)+1);showCart();});}
  LinearLayout totalCard=vertical();totalCard.setBackground(shape(white,15));padding(totalCard,16,15,16,15);LinearLayout tr=horizontal();tr.addView(text("Order total",14,ink,true),new LinearLayout.LayoutParams(0,-2,1));tr.addView(text("Rs. "+total,21,red,true));totalCard.addView(tr);padding(totalCard,0,7,0,0);totalCard.addView(text("Delivery charges, if any, can be confirmed on WhatsApp.",10,muted,false));body.addView(totalCard,margin(14));
  TextView order=text("PLACE ORDER  →",13,white,true);order.setGravity(Gravity.CENTER);padding(order,16,16,16,16);order.setBackground(shape(0xff218c50,28));body.addView(order);order.setOnClickListener(v->showCustomerForm());}

 private void showCustomerForm(){
  LinearLayout form=vertical();padding(form,18,10,18,4);
  EditText name=new EditText(this);name.setSingleLine(true);name.setHint("Customer name");form.addView(name);
  EditText phone=new EditText(this);phone.setSingleLine(true);phone.setInputType(3);phone.setHint("Mobile number");form.addView(phone);
  Spinner type=new Spinner(this);type.setAdapter(new ArrayAdapter<String>(this,android.R.layout.simple_spinner_dropdown_item,new String[]{"Pickup","Delivery"}));form.addView(type);
  EditText address=new EditText(this);address.setHint("Delivery address");address.setMinLines(2);form.addView(address);
  type.setOnItemSelectedListener(new android.widget.AdapterView.OnItemSelectedListener(){public void onNothingSelected(android.widget.AdapterView<?> p){} public void onItemSelected(android.widget.AdapterView<?> p,View v,int pos,long id){address.setVisibility(pos==1?View.VISIBLE:View.GONE);}});
  new android.app.AlertDialog.Builder(this).setTitle("Complete your order").setView(form).setNegativeButton("Cancel",null).setPositiveButton("Place order", (d,w)->{
   String nm=name.getText().toString().trim(),ph=phone.getText().toString().trim(),ot=type.getSelectedItem().toString(),ad=ot.equals("Pickup")?"Pickup at Food Court City Centre":address.getText().toString().trim();
   if(nm.isEmpty()||ph.isEmpty()||ad.isEmpty()){Toast.makeText(this,"Please enter name, phone and delivery address.",Toast.LENGTH_LONG).show();return;}
   submitNativeOrder(nm,ph,ot,ad);
  }).show();
 }
 private void submitNativeOrder(String name,String phone,String type,String address){
  final JSONArray items=new JSONArray();int total=0;
  try{for(String key:cart.keySet()){String[] p=key.split("\\|");int price=Integer.parseInt(p[1]),qty=cart.get(key);org.json.JSONObject item=new org.json.JSONObject();item.put("name",p[0]);item.put("price",price);item.put("quantity",qty);items.put(item);total+=price*qty;}}catch(Exception e){Toast.makeText(this,"Could not prepare order.",Toast.LENGTH_LONG).show();return;}
  final int orderTotal=total;
  new android.os.AsyncTask<Void,Void,String>(){
   protected String doInBackground(Void... v){java.net.HttpURLConnection con=null;try{con=(java.net.HttpURLConnection)new java.net.URL("https://food-court-city-center.onrender.com/api/orders").openConnection();con.setRequestMethod("POST");con.setRequestProperty("Content-Type","application/json; charset=UTF-8");con.setConnectTimeout(15000);con.setReadTimeout(15000);con.setDoOutput(true);org.json.JSONObject data=new org.json.JSONObject();data.put("customer_name",name);data.put("phone",phone);data.put("order_type",type);data.put("address",address);data.put("notes","Order placed from Android app");data.put("items",items);con.getOutputStream().write(data.toString().getBytes("UTF-8"));java.io.InputStream in=con.getResponseCode()<400?con.getInputStream():con.getErrorStream();java.io.ByteArrayOutputStream out=new java.io.ByteArrayOutputStream();byte[] b=new byte[2048];int n;while((n=in.read(b))>0)out.write(b,0,n);in.close();return new String(out.toByteArray(),"UTF-8");}catch(Exception e){return "{\"error\":\"Network error. Please try again.\"}";}finally{if(con!=null)con.disconnect();}}
   protected void onPostExecute(String result){try{org.json.JSONObject response=new org.json.JSONObject(result);if(!response.optBoolean("ok")){Toast.makeText(MainActivity.this,response.optString("error","Order failed"),Toast.LENGTH_LONG).show();return;}String id=response.getString("order_number");cart.clear();showTracking(id);Toast.makeText(MainActivity.this,"Order placed successfully!",Toast.LENGTH_LONG).show();}catch(Exception e){Toast.makeText(MainActivity.this,"Could not confirm order. Please try again.",Toast.LENGTH_LONG).show();}}
  }.execute();
 }
 private void showTracking(String orderId){
  screen="tracking";shell();heading("Live order tracking","Order ID: "+orderId);
  TextView status=text("Connecting to order status…",16,ink,true);status.setGravity(Gravity.CENTER);padding(status,15,25,15,25);status.setBackground(shape(white,16));body.addView(status,margin(12));
  TextView steps=text("● Order Placed     ○ Preparing     ○ Ready     ○ Completed",12,muted,true);padding(steps,14,15,14,15);steps.setBackground(shape(white,14));body.addView(steps,margin(10));
  TextView refresh=text("Updating automatically every 5 seconds",10,muted,false);body.addView(refresh);
  TextView help=text("Need help? Call 014011579",12,red,true);padding(help,0,18,0,0);body.addView(help);
  android.os.Handler handler=new android.os.Handler();final Runnable[] poll=new Runnable[1];
  poll[0]=new Runnable(){public void run(){new android.os.AsyncTask<Void,Void,String>(){protected String doInBackground(Void... v){try{java.net.HttpURLConnection con=(java.net.HttpURLConnection)new java.net.URL("https://food-court-city-center.onrender.com/api/orders/track/"+orderId).openConnection();con.setConnectTimeout(10000);con.setReadTimeout(10000);java.io.InputStream in=con.getInputStream();java.io.ByteArrayOutputStream out=new java.io.ByteArrayOutputStream();byte[] b=new byte[1024];int n;while((n=in.read(b))>0)out.write(b,0,n);in.close();con.disconnect();return new String(out.toByteArray(),"UTF-8");}catch(Exception e){return null;}}protected void onPostExecute(String result){if(result==null){status.setText("Unable to refresh. Checking again…");}else try{String s=new org.json.JSONObject(result).getString("status");status.setText("Current status: "+s);String[] names={"New","Preparing","Ready","Completed"};StringBuilder line=new StringBuilder();int current=Arrays.asList(names).indexOf(s);for(int i=0;i<names.length;i++)line.append(i<=current?"● ":"○ ").append(names[i]).append(i==3?"":"     ");steps.setText(line.toString());if(s.equals("Cancelled")){status.setText("Order Cancelled");steps.setText("Please contact Food Court City Centre: 014011579");} }catch(Exception e){status.setText("Order status unavailable.");}}}.execute();handler.postDelayed(this,5000);}};
  poll[0].run();
 }

 @Override public void onBackPressed(){if(screen.equals("items"))showCategories();else if(!screen.equals("home"))showHome();else super.onBackPressed();}
}