package com.example.db_goods;

import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.GridLayout;
import android.widget.ListView;
import android.widget.SimpleAdapter;

import androidx.appcompat.app.AppCompatActivity;
import java.util.ArrayList;
import java.util.HashMap;

public class MainActivity extends AppCompatActivity {
    private SQLiteDatabase database;
    ListView listView;
    GridLayout categoryButtons;
    @Override
    protected void onCreate(Bundle savedInstanceState) {

        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        DBHelper helper = new DBHelper(this);
        try {
            database = helper.getWritableDatabase();
        } catch (Exception e) {
            e.printStackTrace();
        }

        Cursor cursor1 = database.rawQuery("SELECT * FROM categories" , null);
        cursor1.moveToFirst();
        categoryButtons = findViewById(R.id.category_buttons);

        while (!cursor1.isAfterLast()) {
            String categoryName = cursor1.getString(1);

            Button category_button = new Button(this);
            category_button.setText(categoryName);
            category_button.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    ArrayList<HashMap<String,String >> goods = new ArrayList<>();
                    HashMap<String,String> good;
                    Cursor cursor3 = database.rawQuery("SELECT name_good, description, price " +
                            "FROM goods JOIN categories " +
                            "ON goods.category_id = categories.id WHERE name_category = ?", new String[]{categoryName});
                    cursor3.moveToFirst();
                    while (!cursor3.isAfterLast()) {
                        good = new HashMap<>();
                        good.put("name_good", cursor3.getString(0));
                        good.put("description", cursor3.getString(1));
                        good.put("price", cursor3.getString(2) + " ₽");
                        goods.add(good);
                        cursor3.moveToNext();
                    }
                    cursor3.close();
                    SimpleAdapter adapter = new SimpleAdapter(
                            MainActivity.this,
                            goods,
                            R.layout.activity_goods,
                            new String[]{"name_good", "description", "price"},
                            new int[]{R.id.goodName, R.id.goodDescription, R.id.goodPrice}
                    );
                    listView = findViewById(R.id.listview_good);
                    listView.setAdapter(adapter);
                }
            });
            categoryButtons.addView(category_button);
            cursor1.moveToNext();
        }
        cursor1.close();
    }
}