package com.petparadise.shop;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Intent;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.Gravity;
import android.view.View;
import android.widget.*;
import java.util.*;
import org.json.JSONArray;
import org.json.JSONObject;

/** Pet Paradise storefront. All screens are built in Java; no XML layout dependency. */
public class MainActivity extends Activity {
    private final ArrayList<Product> products = new ArrayList<>();
    private final LinkedHashMap<Product,Integer> cart = new LinkedHashMap<>();
    private LinearLayout page, content, productList, categoryStrip;
    private String activeCategory = "All", searchText = "", sortMode = "Featured";
    private final int green = Color.rgb(28, 105, 69);
    private final int deepGreen = Color.rgb(18, 75, 49);
    private final int cream = Color.rgb(248, 249, 245);
    private final int ink = Color.rgb(35, 43, 38);
    private final int muted = Color.rgb(108, 119, 111);

    static class Product {
        final String name, category, emoji, description, brand;
        final int price, oldPrice, ratingTenths;
        Product(String n, String c, String e, int p, int old, int rating, String b, String d) {
            name=n; category=c; emoji=e; price=p; oldPrice=old; ratingTenths=rating; brand=b; description=d;
        }
    }

    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        getWindow().setStatusBarColor(deepGreen);
        getWindow().setNavigationBarColor(Color.WHITE);
        getWindow().getDecorView().setSystemUiVisibility(View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR);
        seedProducts(); showHome();
    }

    private void seedProducts() {
        products.add(new Product("Premium Dog Food", "Dogs", "🐶", 899, 1099, 48, "PawNutri", "Complete balanced nutrition for adult dogs."));
        products.add(new Product("Cat Kibble", "Cats", "🐱", 599, 749, 47, "MeowMeal", "Daily nutrition with a delicious crunchy texture."));
        products.add(new Product("Interactive Chew Toy", "Dogs", "🦴", 249, 349, 46, "PlayPaws", "Durable play toy for active and happy pets."));
        products.add(new Product("Cat Scratcher Lounge", "Cats", "🐈", 799, 999, 49, "KittyComfort", "Keeps cats engaged and supports healthy claws."));
        products.add(new Product("Gentle Pet Shampoo", "Grooming", "🧴", 349, 429, 45, "FurFresh", "Gentle coat cleansing for regular grooming."));
        products.add(new Product("Bird Seed Mix", "Birds", "🦜", 199, 249, 46, "FeatherBite", "A daily seed blend for companion birds."));
        products.add(new Product("Comfort Pet Collar", "Accessories", "🐾", 299, 399, 44, "PawStyle", "Adjustable collar with a comfortable fit."));
        products.add(new Product("Training Treats", "Treats", "🍪", 159, 199, 48, "GoodPet", "Tasty rewards for positive training."));
        products.add(new Product("Aquarium Fish Food", "Fish", "🐠", 229, 299, 45, "AquaLife", "Daily flakes for tropical aquarium fish."));
        products.add(new Product("Hamster Starter Kit", "Small Pets", "🐹", 1199, 1499, 47, "TinyHome", "A cozy starter setup for small companions."));
        products.add(new Product("Spacious Bird Cage", "Birds", "🦜", 1499, 1799, 46, "FeatherHome", "Easy-clean cage with room to perch."));
        products.add(new Product("Grooming Brush", "Grooming", "🪮", 399, 499, 48, "FurFresh", "Soft grooming bristles for a healthy-looking coat."));
        products.add(new Product("Reflective Dog Leash", "Accessories", "🐕", 449, 599, 45, "PawStyle", "Reflective leash for everyday walks."));
        products.add(new Product("Cozy Pet Bed", "Dogs", "🛏️", 1299, 1599, 49, "DreamPaws", "Soft supportive bed for restful naps."));
        products.add(new Product("Cat Wand Toy", "Cats", "🪶", 179, 249, 46, "PlayPaws", "Interactive wand toy for playful bonding."));
        products.add(new Product("Rabbit Hay Bundle", "Small Pets", "🐰", 299, 379, 47, "TinyHome", "Fresh-style hay bundle for small herbivores."));
    }

    private GradientDrawable shape(int color, int radius, int strokeColor, int strokeWidth) {
        GradientDrawable d = new GradientDrawable(); d.setColor(color); d.setCornerRadius(radius);
        if (strokeWidth > 0) d.setStroke(strokeWidth, strokeColor); return d;
    }
    private TextView label(String value, float size, int color, boolean bold) {
        TextView t = new TextView(this); t.setText(value); t.setTextSize(size); t.setTextColor(color);
        t.setTypeface(bold ? Typeface.DEFAULT : Typeface.create("sans-serif", Typeface.NORMAL), bold ? Typeface.BOLD : Typeface.NORMAL);
        return t;
    }
    private Button actionButton(String value, int bg, int fg) {
        Button b = new Button(this); b.setText(value); b.setAllCaps(false); b.setTextColor(fg); b.setTextSize(13);
        b.setBackgroundTintList(ColorStateList.valueOf(bg)); return b;
    }
    private LinearLayout vertical() { LinearLayout l=new LinearLayout(this); l.setOrientation(LinearLayout.VERTICAL); return l; }
    private LinearLayout horizontal() { LinearLayout l=new LinearLayout(this); l.setOrientation(LinearLayout.HORIZONTAL); l.setGravity(Gravity.CENTER_VERTICAL); return l; }
    private void pad(View v,int l,int t,int r,int b) { v.setPadding(l,t,r,b); }

    private void frame(String title) {
        page=vertical(); page.setBackgroundColor(cream);
        LinearLayout top=horizontal(); top.setBackgroundColor(deepGreen); pad(top,16,12,16,12);
        LinearLayout brand=vertical();
        TextView brandName=label("🐾 PET PARADISE",19,Color.WHITE,true);
        TextView tagline=label("Everything your pet loves",11,Color.rgb(220,239,225),false);
        brand.addView(brandName); brand.addView(tagline);
        top.addView(brand,new LinearLayout.LayoutParams(0,-2,1));
        TextView cartIcon=label("🛒  "+cartCount(),17,Color.WHITE,true); cartIcon.setGravity(Gravity.CENTER);
        cartIcon.setOnClickListener(v->showCart()); top.addView(cartIcon);
        page.addView(top);
        ScrollView sc=new ScrollView(this); sc.setFillViewport(false); content=vertical(); sc.addView(content);
        page.addView(sc,new LinearLayout.LayoutParams(-1,0,1));
        LinearLayout nav=horizontal(); nav.setBackgroundColor(Color.WHITE); nav.setElevation(8); pad(nav,5,4,5,4);
        String[] names={"⌂  Home","▦  Shop","🛒  Cart","♙  Profile"};
        View.OnClickListener[] listeners={v->showHome(),v->{activeCategory="All";showHome();},v->showCart(),v->showProfile()};
        for(int i=0;i<names.length;i++){ final int ix=i; TextView item=label(names[i],12,i==0?green:muted,true); item.setGravity(Gravity.CENTER); pad(item,2,12,2,12); item.setOnClickListener(listeners[ix]); nav.addView(item,new LinearLayout.LayoutParams(0,-2,1)); }
        page.addView(nav); setContentView(page);
    }

    private int cartCount(){int n=0;for(int q:cart.values())n+=q;return n;}
    private void showHome() {
        frame("Home");
        LinearLayout hero=vertical(); hero.setBackground(shape(Color.rgb(225,239,224),22,Color.rgb(225,239,224),1)); pad(hero,18,18,18,18);
        TextView kicker=label("PET CARE, MADE EASY",11,green,true); hero.addView(kicker);
        TextView title=label("A happier life\nfor your best friend.",25,deepGreen,true); title.setLineSpacing(0,1.05f); pad(title,0,8,0,6); hero.addView(title);
        hero.addView(label("Food, toys & essentials delivered with love.",13,ink,false));
        TextView heroEmoji=label("🐶     🐱     🐾",25,green,true); pad(heroEmoji,0,12,0,0); hero.addView(heroEmoji);
        LinearLayout.LayoutParams hp=new LinearLayout.LayoutParams(-1,-2); hp.setMargins(14,14,14,10); content.addView(hero,hp);

        EditText search=new EditText(this); search.setSingleLine(true); search.setTextSize(14); search.setHint("Search products, category or brand...");
        search.setCompoundDrawablesWithIntrinsicBounds(android.R.drawable.ic_menu_search,0,0,0); search.setBackground(shape(Color.WHITE,16,Color.rgb(224,230,224),1)); pad(search,12,4,12,4);
        LinearLayout.LayoutParams sp=new LinearLayout.LayoutParams(-1,-2); sp.setMargins(14,6,14,8); content.addView(search,sp);

        LinearLayout heading=horizontal(); pad(heading,16,12,16,4);
        heading.addView(label("Shop by category",17,ink,true),new LinearLayout.LayoutParams(0,-2,1));
        heading.addView(label("Swipe →",11,muted,false)); content.addView(heading);
        HorizontalScrollView hsv=new HorizontalScrollView(this); hsv.setHorizontalScrollBarEnabled(false);
        categoryStrip=horizontal(); pad(categoryStrip,10,4,10,8); hsv.addView(categoryStrip); content.addView(hsv);
        String[] cats={"All","Dogs","Cats","Birds","Fish","Small Pets","Grooming","Accessories","Treats"};
        for(String cat:cats){ TextView chip=label(cat,12,cat.equals(activeCategory)?Color.WHITE:green,true); chip.setGravity(Gravity.CENTER); pad(chip,16,10,16,10);
            chip.setBackground(shape(cat.equals(activeCategory)?green:Color.WHITE,30,cat.equals(activeCategory)?green:Color.rgb(220,228,220),1));
            LinearLayout.LayoutParams cp=new LinearLayout.LayoutParams(-2,-2); cp.setMargins(4,2,4,2); categoryStrip.addView(chip,cp);
            chip.setOnClickListener(v->{activeCategory=cat; refreshChips(); renderProducts();});
        }

        LinearLayout toolbar=horizontal(); pad(toolbar,16,12,16,4);
        toolbar.addView(label("Popular products",18,ink,true),new LinearLayout.LayoutParams(0,-2,1));
        Spinner sort=new Spinner(this); String[] sorts={"Featured","Price: Low to High","Price: High to Low","Top Rated"};
        ArrayAdapter<String> adapter=new ArrayAdapter<>(this,android.R.layout.simple_spinner_dropdown_item,sorts); sort.setAdapter(adapter);
        sort.setSelection(Arrays.asList(sorts).indexOf(sortMode)); toolbar.addView(sort,new LinearLayout.LayoutParams(-2,-2)); content.addView(toolbar);
        sort.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener(){public void onNothingSelected(AdapterView<?> p){} public void onItemSelected(AdapterView<?> p,View v,int pos,long id){sortMode=sorts[pos];renderProducts();}});

        TextView count=label("",12,muted,false); count.setTag("resultCount"); pad(count,16,2,16,4); content.addView(count);
        productList=vertical(); content.addView(productList);
        search.addTextChangedListener(new TextWatcher(){public void beforeTextChanged(CharSequence s,int st,int c,int a){} public void onTextChanged(CharSequence s,int st,int before,int c){searchText=s.toString().trim().toLowerCase(Locale.ROOT);renderProducts();} public void afterTextChanged(Editable e){}});
        renderProducts();
    }
    private void refreshChips(){ if(categoryStrip==null)return; for(int i=0;i<categoryStrip.getChildCount();i++){View v=categoryStrip.getChildAt(i);if(v instanceof TextView){TextView t=(TextView)v;boolean on=t.getText().toString().equals(activeCategory);t.setTextColor(on?Color.WHITE:green);t.setBackground(shape(on?green:Color.WHITE,30,on?green:Color.rgb(220,228,220),1));}} }

    private void renderProducts(){
        if(productList==null)return; productList.removeAllViews(); ArrayList<Product> matches=new ArrayList<>();
        for(Product p:products){
            boolean categoryOk=activeCategory.equals("All")||p.category.equalsIgnoreCase(activeCategory);
            String hay=(p.name+" "+p.category+" "+p.brand+" "+p.description).toLowerCase(Locale.ROOT);
            boolean queryOk=searchText.isEmpty()||hay.contains(searchText);
            if(categoryOk&&queryOk)matches.add(p);
        }
        if("Price: Low to High".equals(sortMode))Collections.sort(matches,(a,b)->Integer.compare(a.price,b.price));
        else if("Price: High to Low".equals(sortMode))Collections.sort(matches,(a,b)->Integer.compare(b.price,a.price));
        else if("Top Rated".equals(sortMode))Collections.sort(matches,(a,b)->Integer.compare(b.ratingTenths,a.ratingTenths));
        for(int i=0;i<content.getChildCount();i++){View v=content.getChildAt(i);if(v instanceof TextView&&"resultCount".equals(v.getTag()))((TextView)v).setText(matches.size()+" items found");}
        if(matches.isEmpty()){TextView empty=label("No products match your search.\nTry another keyword or choose ‘All’ categories.",14,muted,false);pad(empty,20,24,20,24);productList.addView(empty);return;}
        for(Product p:matches) productList.addView(productCard(p));
    }
    private View productCard(Product p){
        LinearLayout card=vertical(); card.setBackground(shape(Color.WHITE,18,Color.rgb(232,236,231),1)); pad(card,14,12,14,12);
        LinearLayout.LayoutParams params=new LinearLayout.LayoutParams(-1,-2);params.setMargins(12,5,12,7);card.setLayoutParams(params);
        LinearLayout row=horizontal();
        TextView picture=label(p.emoji,36,ink,true);picture.setGravity(Gravity.CENTER);picture.setBackground(shape(Color.rgb(245,247,241),14,Color.rgb(245,247,241),1));
        row.addView(picture,new LinearLayout.LayoutParams(76,76));
        LinearLayout details=vertical();pad(details,12,0,0,0);
        details.addView(label(p.brand.toUpperCase(Locale.ROOT),10,green,true));
        TextView name=label(p.name,16,ink,true);pad(name,0,3,0,3);details.addView(name);
        details.addView(label("★ "+(p.ratingTenths/10.0)+"  •  "+p.category,11,muted,false));
        details.addView(label(p.description,12,muted,false));
        row.addView(details,new LinearLayout.LayoutParams(0,-2,1));card.addView(row);
        LinearLayout bottom=horizontal();pad(bottom,0,10,0,0);
        LinearLayout prices=vertical();prices.addView(label("₹"+p.price,19,deepGreen,true));
        if(p.oldPrice>p.price)prices.addView(label("₹"+p.oldPrice+"  •  "+(100-(p.price*100/p.oldPrice))+"% OFF",11,muted,false));
        bottom.addView(prices,new LinearLayout.LayoutParams(0,-2,1));
        Button add=actionButton("＋  Add to Cart",green,Color.WHITE); add.setOnClickListener(v->{cart.put(p,cart.getOrDefault(p,0)+1);Toast.makeText(this,p.name+" added to cart",Toast.LENGTH_SHORT).show();showHomeKeepFilters();});
        bottom.addView(add);card.addView(bottom);return card;
    }
    private void showHomeKeepFilters(){String cat=activeCategory,q=searchText,s=sortMode;showHome();activeCategory=cat;searchText=q;sortMode=s;refreshChips();renderProducts();}

    private int total(){int sum=0;for(Map.Entry<Product,Integer> e:cart.entrySet())sum+=e.getKey().price*e.getValue();return sum;}
    private void showCart(){frame("Your cart");
        TextView head=label("Shopping bag ("+cartCount()+")",19,ink,true);pad(head,16,16,16,8);content.addView(head);
        if(cart.isEmpty()){TextView empty=label("Your cart is waiting for some pet love 🐾\nBrowse products and add your favorites.",15,muted,false);pad(empty,20,24,20,24);content.addView(empty);Button shop=actionButton("Continue Shopping",green,Color.WHITE);shop.setOnClickListener(v->showHome());content.addView(shop);return;}
        for(Map.Entry<Product,Integer> e:new ArrayList<>(cart.entrySet())){Product p=e.getKey();int qty=e.getValue();LinearLayout card=horizontal();card.setBackground(shape(Color.WHITE,16,Color.rgb(232,236,231),1));pad(card,12,12,12,12);LinearLayout.LayoutParams cp=new LinearLayout.LayoutParams(-1,-2);cp.setMargins(12,5,12,5);content.addView(card,cp);
            card.addView(label(p.emoji,30,ink,true));LinearLayout info=vertical();pad(info,10,0,0,0);info.addView(label(p.name,14,ink,true));info.addView(label("₹"+p.price+" × "+qty+" = ₹"+(p.price*qty),12,green,true));card.addView(info,new LinearLayout.LayoutParams(0,-2,1));
            Button minus=actionButton("−",Color.rgb(236,242,235),green),plus=actionButton("+",Color.rgb(236,242,235),green);card.addView(minus);card.addView(plus);
            minus.setOnClickListener(v->{int n=cart.getOrDefault(p,0)-1;if(n<=0)cart.remove(p);else cart.put(p,n);showCart();});plus.setOnClickListener(v->{cart.put(p,cart.getOrDefault(p,0)+1);showCart();});
        }
        LinearLayout summary=vertical();summary.setBackground(shape(Color.WHITE,18,Color.rgb(224,230,224),1));pad(summary,16,16,16,16);LinearLayout.LayoutParams sm=new LinearLayout.LayoutParams(-1,-2);sm.setMargins(12,12,12,16);content.addView(summary,sm);
        summary.addView(label("Order summary",17,ink,true));summary.addView(label("Delivery  •  Free",13,muted,false));TextView totalText=label("Total: ₹"+total(),22,deepGreen,true);pad(totalText,0,10,0,10);summary.addView(totalText);
        Button checkout=actionButton("Proceed to Checkout",green,Color.WHITE);summary.addView(checkout);checkout.setOnClickListener(v->checkout());
    }
    private void checkout(){if(cart.isEmpty())return;
        EditText name=new EditText(this);name.setHint("Full name");EditText phone=new EditText(this);phone.setHint("Phone number");phone.setInputType(3);EditText address=new EditText(this);address.setHint("Full delivery address");
        RadioGroup methods=new RadioGroup(this);RadioButton cod=new RadioButton(this);cod.setText("Cash on Delivery");cod.setChecked(true);RadioButton upi=new RadioButton(this);upi.setText("UPI payment");methods.addView(cod);methods.addView(upi);
        LinearLayout form=vertical();form.addView(name);form.addView(phone);form.addView(address);form.addView(label("Payment method",14,green,true));form.addView(methods);
        new AlertDialog.Builder(this).setTitle("Checkout • ₹"+total()).setView(form).setNegativeButton("Cancel",null).setPositiveButton("Place Order",(dialog,which)->{
            String nm=name.getText().toString().trim(),ph=phone.getText().toString().trim(),ad=address.getText().toString().trim();
            if(nm.isEmpty()||ph.length()<10||ad.isEmpty()){Toast.makeText(this,"Enter name, valid phone number and address.",Toast.LENGTH_LONG).show();return;}
            String order="Order #"+(System.currentTimeMillis()%100000)+" | ₹"+total()+" | "+(cod.isChecked()?"Cash on Delivery":"UPI")+" | "+nm+" | "+ph+" | "+ad;
            getSharedPreferences("orders",MODE_PRIVATE).edit().putString("last",order).apply();
            if(upi.isChecked()){Uri uri=Uri.parse("upi://pay").buildUpon().appendQueryParameter("pa","merchant@upi").appendQueryParameter("pn","Pet Paradise").appendQueryParameter("am",String.valueOf(total())).appendQueryParameter("cu","INR").appendQueryParameter("tn","Pet Paradise order").build();try{startActivity(new Intent(Intent.ACTION_VIEW,uri));}catch(Exception ex){Toast.makeText(this,"No UPI app found; order saved.",Toast.LENGTH_LONG).show();}}
            // Save profile details and append the order to persistent local order history.
            android.content.SharedPreferences profile=getSharedPreferences("profile",MODE_PRIVATE);
            profile.edit().putString("name",nm).putString("phone",ph).putString("address",ad).apply();
            android.content.SharedPreferences orderPrefs=getSharedPreferences("orders",MODE_PRIVATE);
            JSONArray history;
            try { history=new JSONArray(orderPrefs.getString("history","[]")); } catch(Exception ex) { history=new JSONArray(); }
            JSONObject item=new JSONObject();
            try { item.put("id", "PP-"+(System.currentTimeMillis()%1000000)); item.put("date",new java.text.SimpleDateFormat("dd MMM yyyy, hh:mm a",Locale.getDefault()).format(new Date())); item.put("amount",total()); item.put("payment",cod.isChecked()?"Cash on Delivery":"UPI"); item.put("customer",nm); item.put("phone",ph); item.put("address",ad); item.put("status","Order Placed"); item.put("items",cartCount()); } catch(Exception ignored) {}
            history.put(item); orderPrefs.edit().putString("history",history.toString()).putString("last",order).apply();
            cart.clear();showOrderHistory();
        }).show();
    }
    private String passwordHash(String value){
        try{java.security.MessageDigest md=java.security.MessageDigest.getInstance("SHA-256");byte[] bytes=md.digest(value.getBytes(java.nio.charset.StandardCharsets.UTF_8));StringBuilder out=new StringBuilder();for(byte b:bytes)out.append(String.format(Locale.ROOT,"%02x",b));return out.toString();}
        catch(Exception ex){return "";}
    }

    private android.content.SharedPreferences profilePrefs(){return getSharedPreferences("profile",MODE_PRIVATE);}

    private void showProfile(){
        frame("My Profile");
        android.content.SharedPreferences prefs=profilePrefs();
        String name=prefs.getString("name","");
        String email=prefs.getString("email","");
        boolean logged=prefs.getBoolean("logged_in",false);
        LinearLayout card=vertical();card.setBackground(shape(Color.WHITE,20,Color.rgb(226,232,226),1));pad(card,18,18,18,18);
        TextView avatar=label("🐾",40,green,true);avatar.setGravity(Gravity.CENTER);card.addView(avatar);
        TextView title=label(logged?(name.isEmpty()?"Welcome back!":name):"Welcome to Pet Paradise",20,deepGreen,true);title.setGravity(Gravity.CENTER);pad(title,0,8,0,4);card.addView(title);
        TextView sub=label(logged?(email.isEmpty()?"Your account":"Signed in • "+email):"Sign in to manage your profile and orders.",13,muted,false);sub.setGravity(Gravity.CENTER);pad(sub,0,0,0,14);card.addView(sub);
        LinearLayout.LayoutParams cp=new LinearLayout.LayoutParams(-1,-2);cp.setMargins(14,16,14,12);content.addView(card,cp);
        if(!logged){Button login=actionButton("Login",green,Color.WHITE);content.addView(login);login.setOnClickListener(v->showLogin());Button register=actionButton("Create Account",Color.rgb(232,241,232),green);content.addView(register);register.setOnClickListener(v->showRegister());}
        else {Button edit=actionButton("Edit My Profile",green,Color.WHITE);content.addView(edit);edit.setOnClickListener(v->editProfile());Button logout=actionButton("Logout",Color.rgb(238,241,237),ink);content.addView(logout);logout.setOnClickListener(v->{prefs.edit().putBoolean("logged_in",false).apply();showProfile();Toast.makeText(this,"You have logged out",Toast.LENGTH_SHORT).show();});}
        Button orders=actionButton("📦  Order History",Color.rgb(232,241,232),green);LinearLayout.LayoutParams op=new LinearLayout.LayoutParams(-1,-2);op.setMargins(14,14,14,8);content.addView(orders,op);orders.setOnClickListener(v->showOrderHistory());
    }

    private void showLogin(){
        LinearLayout form=vertical();pad(form,18,6,18,4);
        EditText email=new EditText(this);email.setHint("Email address");email.setInputType(33);
        EditText password=new EditText(this);password.setHint("Password");password.setInputType(129);
        form.addView(email);form.addView(password);
        new AlertDialog.Builder(this).setTitle("Login to Pet Paradise").setView(form).setNegativeButton("Cancel",null).setPositiveButton("Login",(d,w)->{
            String em=email.getText().toString().trim();String pw=password.getText().toString();
            String saved=profilePrefs().getString("password_hash","");String savedEmail=profilePrefs().getString("email","");
            if(em.isEmpty()||pw.length()<4){Toast.makeText(this,"Enter a valid email and password (4+ characters).",Toast.LENGTH_LONG).show();return;}
            if(!savedEmail.equalsIgnoreCase(em)||!saved.equals(passwordHash(pw))){Toast.makeText(this,"Account not found or password incorrect. Please register first.",Toast.LENGTH_LONG).show();return;}
            profilePrefs().edit().putBoolean("logged_in",true).apply();showProfile();Toast.makeText(this,"Login successful",Toast.LENGTH_SHORT).show();
        }).show();
    }

    private void showRegister(){
        LinearLayout form=vertical();pad(form,18,6,18,4);
        EditText name=new EditText(this);name.setHint("Full name");
        EditText email=new EditText(this);email.setHint("Email address");email.setInputType(33);
        EditText phone=new EditText(this);phone.setHint("Phone number");phone.setInputType(3);
        EditText password=new EditText(this);password.setHint("Create password (4+ characters)");password.setInputType(129);
        form.addView(name);form.addView(email);form.addView(phone);form.addView(password);
        new AlertDialog.Builder(this).setTitle("Create your account").setView(form).setNegativeButton("Cancel",null).setPositiveButton("Register",(d,w)->{
            String nm=name.getText().toString().trim(),em=email.getText().toString().trim(),ph=phone.getText().toString().trim(),pw=password.getText().toString();
            if(nm.isEmpty()||!em.contains("@")||ph.length()<10||pw.length()<4){Toast.makeText(this,"Please enter valid details. Password must be 4+ characters.",Toast.LENGTH_LONG).show();return;}
            profilePrefs().edit().putString("name",nm).putString("email",em).putString("phone",ph).putString("password_hash",passwordHash(pw)).putBoolean("logged_in",true).apply();showProfile();Toast.makeText(this,"Account created successfully",Toast.LENGTH_SHORT).show();
        }).show();
    }

    private void editProfile(){
        LinearLayout form=vertical();pad(form,18,6,18,4);android.content.SharedPreferences p=profilePrefs();
        EditText name=new EditText(this);name.setHint("Full name");name.setText(p.getString("name",""));
        EditText email=new EditText(this);email.setHint("Email");email.setText(p.getString("email",""));email.setInputType(33);
        EditText phone=new EditText(this);phone.setHint("Phone number");phone.setText(p.getString("phone",""));phone.setInputType(3);
        EditText address=new EditText(this);address.setHint("Delivery address");address.setText(p.getString("address",""));
        form.addView(name);form.addView(email);form.addView(phone);form.addView(address);
        new AlertDialog.Builder(this).setTitle("Edit My Profile").setView(form).setNegativeButton("Cancel",null).setPositiveButton("Save",(d,w)->{p.edit().putString("name",name.getText().toString().trim()).putString("email",email.getText().toString().trim()).putString("phone",phone.getText().toString().trim()).putString("address",address.getText().toString().trim()).apply();showProfile();Toast.makeText(this,"Profile saved",Toast.LENGTH_SHORT).show();}).show();
    }

    private void showOrderHistory(){
        frame("Order History");
        JSONArray history;
        try{history=new JSONArray(getSharedPreferences("orders",MODE_PRIVATE).getString("history","[]"));}catch(Exception ex){history=new JSONArray();}
        if(history.length()==0){TextView empty=label("📦  No orders yet.
Your pet's next favorite is waiting!",15,muted,false);pad(empty,18,24,18,24);content.addView(empty);Button shop=actionButton("Start Shopping",green,Color.WHITE);shop.setOnClickListener(v->showHome());content.addView(shop);return;}
        for(int i=history.length()-1;i>=0;i--){JSONObject order=history.optJSONObject(i);if(order==null)continue;
            LinearLayout card=vertical();card.setBackground(shape(Color.WHITE,18,Color.rgb(225,231,225),1));pad(card,16,14,16,14);
            card.addView(label("📦  Order "+order.optString("id",""),16,deepGreen,true));
            card.addView(label(order.optString("date","Date unavailable"),12,muted,false));
            TextView amount=label("₹"+order.optInt("amount",0)+"   •   "+order.optString("payment",""),17,green,true);pad(amount,0,8,0,4);card.addView(amount);
            card.addView(label("Items: "+order.optInt("items",0)+"   |   Status: "+order.optString("status","Order Placed"),13,ink,false));
            card.addView(label("Deliver to: "+order.optString("customer","")+" • "+order.optString("phone",""),12,muted,false));
            card.addView(label(order.optString("address",""),12,muted,false));
            LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(-1,-2);lp.setMargins(12,8,12,8);content.addView(card,lp);
        }
        Button profile=actionButton("Back to My Profile",Color.rgb(232,241,232),green);profile.setOnClickListener(v->showProfile());content.addView(profile);
    }
}
