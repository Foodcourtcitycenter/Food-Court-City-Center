const express=require("express");
const sqlite3=require("sqlite3").verbose();
const path=require("path");
const crypto=require("crypto");
require("dotenv").config();
const app=express(),PORT=process.env.PORT||3000,ADMIN_KEY=process.env.ADMIN_KEY;
const db=new sqlite3.Database(process.env.DB_PATH||path.join(__dirname,"orders.sqlite"));
app.use(express.json({limit:"100kb"}));
// Serve an explicit, uncached robots policy so Googlebot is not affected by stale rules.
app.get("/robots.txt",(_q,s)=>{
 s.set("Cache-Control","no-store, no-cache, must-revalidate, proxy-revalidate");
 s.set("Pragma","no-cache");
 s.set("Expires","0");
 s.type("text/plain").send("User-agent: Googlebot\nAllow: /\n\nUser-agent: *\nAllow: /\n\nSitemap: https://food-court-city-center.onrender.com/sitemap.xml\n");
});
app.use(express.static(__dirname));
db.serialize(()=>db.run(`CREATE TABLE IF NOT EXISTS orders(id INTEGER PRIMARY KEY AUTOINCREMENT,order_number TEXT UNIQUE NOT NULL,customer_name TEXT NOT NULL,phone TEXT NOT NULL,order_type TEXT NOT NULL,address TEXT NOT NULL,notes TEXT,items_json TEXT NOT NULL,total INTEGER NOT NULL,status TEXT NOT NULL DEFAULT 'New',created_at TEXT NOT NULL DEFAULT CURRENT_TIMESTAMP)`));
app.get("/api/health",(_q,s)=>s.json({ok:true}));
app.post("/api/orders",(q,s)=>{
 const b=q.body||{};if(["customer_name","phone","order_type","address"].some(k=>typeof b[k]!=="string"||!b[k].trim()))return s.status(400).json({error:"Name, phone, order type and address are required."});
 if(!Array.isArray(b.items)||!b.items.length)return s.status(400).json({error:"Cart is empty."});
 let total=0;const items=[];
 for(const i of b.items){const price=Number(i.price),quantity=Number(i.quantity);if(!i.name||!Number.isSafeInteger(price)||price<0||!Number.isSafeInteger(quantity)||quantity<1||quantity>50)return s.status(400).json({error:"Invalid item or quantity."});total+=price*quantity;items.push({name:String(i.name).slice(0,120),price,quantity});}
 if(!Number.isSafeInteger(total)||total>10000000)return s.status(400).json({error:"Invalid total."});
 const order="FCC-"+crypto.randomBytes(12).toString("hex").toUpperCase();
 db.run("INSERT INTO orders(order_number,customer_name,phone,order_type,address,notes,items_json,total) VALUES(?,?,?,?,?,?,?,?)",[order,b.customer_name.trim().slice(0,120),b.phone.trim().slice(0,40),b.order_type==="Pickup"?"Pickup":"Delivery",b.address.trim().slice(0,500),String(b.notes||"").slice(0,1000),JSON.stringify(items),total],function(err){if(err)return s.status(500).json({error:"Could not save order."});s.status(201).json({ok:true,order_number:order,total});});
});
function adminOnly(q,s,n){if(!ADMIN_KEY)return s.status(503).json({error:"Configure ADMIN_KEY in .env first."});const a=Buffer.from(q.get("x-admin-key")||""),b=Buffer.from(ADMIN_KEY);if(a.length!==b.length||!crypto.timingSafeEqual(a,b))return s.status(401).json({error:"Unauthorized."});n();}
app.get("/api/orders/track/:orderNumber",(q,s)=>{const order=String(q.params.orderNumber||"").toUpperCase();if(!/^FCC-[A-F0-9]{8,24}$/.test(order))return s.status(400).json({error:"Invalid order ID."});s.set("Cache-Control","no-store");db.get("SELECT order_number,status,created_at FROM orders WHERE order_number=?",[order],(e,r)=>e?s.status(500).json({error:"Database error"}):!r?s.status(404).json({error:"Order not found. Please check your order ID."}):s.json(r));});
app.get("/api/admin/orders",adminOnly,(_q,s)=>db.all("SELECT * FROM orders ORDER BY id DESC",[],(e,rows)=>e?s.status(500).json({error:"Database error"}):s.json(rows.map(r=>({...r,items:JSON.parse(r.items_json)})))));
app.patch("/api/admin/orders/:id/status",adminOnly,(q,s)=>{const allowed=["New","Preparing","Ready","Completed","Cancelled"];if(!allowed.includes(q.body.status))return s.status(400).json({error:"Invalid status"});db.run("UPDATE orders SET status=? WHERE id=?",[q.body.status,q.params.id],function(e){if(e)return s.status(500).json({error:"Database error"});if(!this.changes)return s.status(404).json({error:"Order not found"});s.json({ok:true});});});
app.listen(PORT,()=>console.log("Food Court City Centre server on port "+PORT));