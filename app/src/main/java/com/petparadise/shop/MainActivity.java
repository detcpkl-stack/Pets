package com.petparadise.shop;

import android.app.*;
import android.os.Bundle;
import android.content.*;
import android.graphics.Color;
import android.net.Uri;
import android.view.*;
import android.widget.*;
import java.util.*;

public class MainActivity extends Activity {
    private final ArrayList<Product> products = new ArrayList<>();
    private final LinkedHashMap<Product,Integer> cart = new LinkedHashMap<>();
    private LinearLayout root, catalog;
    private final int green = Color.rgb(35,119,79), cream = Color.rgb(248,247,239);

    static class Product {
        String name, category, emoji, description;
        int price;
        Product(String n,String c,String e,int p,String d){name=n;category=c;emoji=e;price=p;description=d;}
    }

    @Override public void onCreate(Bundle b) {
        super.onCreate(b);
        seedProducts();
        showHome();
    }

    private void seedProducts(){
        products.add(new Product("Premium Dog Food","Dogs","🐶",899,"Nutritious food for adult dogs"));
        products.add(new Product("Cat Kibble","Cats","🐱",599,"Balanced daily nutrition for cats"));
        products.add(new Product("Chew Toy","Dogs","🦴",249,"Durable toy for playful pets"));
        products.add(new Product("Cat Scratcher","Cats","🐈",799,"Keeps cats active and entertained"));
        products.add(new Product("Pet Shampoo","Grooming","🧴",349,"Gentle coat cleaning shampoo"));
        products.add(new Product("Bird Seed Mix","Birds","🦜",199,"Daily seed mix for pet birds"));
        products.add(new Product("Comfort Pet Collar","Accessories","🐾",299,"Adjustable comfortable collar"));
        products.add(new Product("Pet Treats","Treats","🍪",159,"Reward treats for good behavior"));
    }

    private TextView text(String s,int size,int color){
        TextView t=new TextView(this); t.setText(s); t.setTextSize(size); t.setTextColor(color); t.setPadding(12,8,12,8); return t;
    }
    private Button button(String s){ Button b=new Button(this); b.setText(s); b.setAllCaps(false); return b; }
    private void setup(String title){
        root=new LinearLayout(this); root.setOrientation(LinearLayout.VERTICAL); root.setBackgroundColor(cream);
        TextView bar=text("🐾  PET PARADISE                         🛒",20,Color.WHITE); bar.setBackgroundColor(green);
        bar.setOnClickListener(v->showCart()); root.addView(bar);
        TextView heading=text(title,24,green); heading.setPadding(16,16,16,8); root.addView(heading);
        ScrollView scroll=new ScrollView(this); catalog=new LinearLayout(this); catalog.setOrientation(LinearLayout.VERTICAL);
        scroll.addView(catalog); root.addView(scroll,new LinearLayout.LayoutParams(-1,0,1));
        LinearLayout nav=new LinearLayout(this); nav.setBackgroundColor(Color.WHITE);
        Button home=button("Home"), cartBtn=button("Cart"), orders=button("Orders");
        home.setOnClickListener(v->showHome()); cartBtn.setOnClickListener(v->showCart()); orders.setOnClickListener(v->showOrders());
        nav.addView(home,new LinearLayout.LayoutParams(0,-2,1));nav.addView(cartBtn,new LinearLayout.LayoutParams(0,-2,1));nav.addView(orders,new LinearLayout.LayoutParams(0,-2,1));
        root.addView(nav); setContentView(root);
    }
    private void showHome(){
        setup("Welcome to Pet Paradise!");
        TextView banner=text("Everything your furry friend loves.\nFood • Toys • Care • Accessories",18,Color.DKGRAY);
        banner.setBackgroundColor(Color.rgb(225,239,222)); catalog.addView(banner);
        EditText search=new EditText(this);search.setSingleLine();search.setHint("Search pet products");catalog.addView(search);
        Button searchBtn=button("Search");catalog.addView(searchBtn);
        searchBtn.setOnClickListener(v->{String q=search.getText().toString().toLowerCase(); renderProducts(q);});
        TextView cats=text("Shop by category: Dogs  Cats  Birds  Grooming",15,green);catalog.addView(cats);
        renderProducts("");
    }
    private void renderProducts(String query){
        // Rebuild only product cards; preserve search/header by removing cards after fixed controls.
        int start=Math.min(4,catalog.getChildCount()); while(catalog.getChildCount()>start)catalog.removeViewAt(start);
        for(Product p:products){if(!p.name.toLowerCase().contains(query)&&!p.category.toLowerCase().contains(query))continue;
            LinearLayout card=new LinearLayout(this);card.setOrientation(LinearLayout.VERTICAL);card.setPadding(12,8,12,8);card.setBackgroundColor(Color.WHITE);
            TextView info=text(p.emoji+"  "+p.name+"\n"+p.description+"\n₹"+p.price,18,Color.DKGRAY);card.addView(info);
            Button add=button("Add to Cart");add.setBackgroundTintList(android.content.res.ColorStateList.valueOf(green));add.setTextColor(Color.WHITE);
            add.setOnClickListener(v->{cart.put(p,cart.getOrDefault(p,0)+1);Toast.makeText(this,p.name+" added to cart",Toast.LENGTH_SHORT).show();});
            card.addView(add);catalog.addView(card);
        }
    }
    private int total(){int sum=0;for(Map.Entry<Product,Integer> e:cart.entrySet())sum+=e.getKey().price*e.getValue();return sum;}
    private void showCart(){
        setup("Your Shopping Cart");
        if(cart.isEmpty()){catalog.addView(text("Your cart is empty. Explore our pet products!",18,Color.DKGRAY));catalog.addView(button("Continue Shopping"));return;}
        for(Map.Entry<Product,Integer> e:cart.entrySet()){
            Product p=e.getKey(); LinearLayout row=new LinearLayout(this);
            row.addView(text(p.emoji+" "+p.name+"  ₹"+p.price+" × "+e.getValue(),17,Color.DKGRAY),new LinearLayout.LayoutParams(0,-2,1));
            Button minus=button("−"),plus=button("+"),remove=button("Remove");
            minus.setOnClickListener(v->{int n=cart.getOrDefault(p,0)-1;if(n<=0)cart.remove(p);else cart.put(p,n);showCart();});
            plus.setOnClickListener(v->{cart.put(p,cart.getOrDefault(p,0)+1);showCart();});
            remove.setOnClickListener(v->{cart.remove(p);showCart();});
            row.addView(minus);row.addView(plus);row.addView(remove);catalog.addView(row);
        }
        catalog.addView(text("Total: ₹"+total(),22,green));
        Button checkout=button("Proceed to Checkout");catalog.addView(checkout);checkout.setOnClickListener(v->checkout());
    }
    private void checkout(){
        if(cart.isEmpty())return;
        EditText name=new EditText(this);name.setHint("Full name");
        EditText phone=new EditText(this);phone.setHint("Phone number");phone.setInputType(3);
        EditText address=new EditText(this);address.setHint("Delivery address");
        RadioGroup methods=new RadioGroup(this);RadioButton cod=new RadioButton(this);cod.setText("Cash on Delivery");cod.setChecked(true);
        RadioButton upi=new RadioButton(this);upi.setText("UPI (open UPI app)");methods.addView(cod);methods.addView(upi);
        LinearLayout form=new LinearLayout(this);form.setOrientation(1);form.addView(name);form.addView(phone);form.addView(address);form.addView(text("Payment method",16,green));form.addView(methods);
        new AlertDialog.Builder(this).setTitle("Checkout • ₹"+total()).setView(form)
          .setNegativeButton("Cancel",null).setPositiveButton("Place Order",(d,w)->{
            if(name.getText().toString().trim().isEmpty()||phone.getText().toString().trim().isEmpty()||address.getText().toString().trim().isEmpty()){
                Toast.makeText(this,"Please fill name, phone and address.",Toast.LENGTH_LONG).show();return;
            }
            String order="Order #"+(System.currentTimeMillis()%100000)+" | ₹"+total()+" | "+(cod.isChecked()?"COD":"UPI")+" | "+name.getText()+" | "+address.getText();
            getSharedPreferences("orders",MODE_PRIVATE).edit().putString("last",order).apply();
            if(upi.isChecked()){
                // Placeholder merchant address: configure your verified UPI ID before production.
                Uri uri=Uri.parse("upi://pay").buildUpon().appendQueryParameter("pa","merchant@upi")
                    .appendQueryParameter("pn","Pet Paradise").appendQueryParameter("am",String.valueOf(total()))
                    .appendQueryParameter("cu","INR").appendQueryParameter("tn","Pet Paradise order").build();
                try{startActivity(new Intent(Intent.ACTION_VIEW,uri));}catch(Exception ex){Toast.makeText(this,"No UPI app found. Order saved as pending payment.",Toast.LENGTH_LONG).show();}
            }
            cart.clear();showOrders();
        }).show();
    }
    private void showOrders(){
        setup("My Orders");
        String order=getSharedPreferences("orders",MODE_PRIVATE).getString("last",null);
        catalog.addView(text(order==null?"No orders yet.":order+"\nStatus: Placed (demo local order)",17,Color.DKGRAY));
        catalog.addView(text("Orders are stored on this device in this starter build.",14,Color.GRAY));
    }
}
