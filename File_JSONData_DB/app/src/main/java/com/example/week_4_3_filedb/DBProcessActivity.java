package com.example.week_4_3_filedb;

import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import android.os.Bundle;
import android.util.Log;

import androidx.activity.EdgeToEdge;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.databinding.DataBindingUtil;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.example.week_4_3_filedb.databinding.ActivityDbprocessBinding;

import java.util.ArrayList;

public class DBProcessActivity extends AppCompatActivity {

    private ActivityDbprocessBinding binding;
    private static SQLiteHelper sqLiteHelper;


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        //setContentView(R.layout.activity_dbprocess);
        binding = DataBindingUtil.setContentView(this, R.layout.activity_dbprocess);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        binding.btnCreateDB.setOnClickListener(v -> {
            sqLiteHelper = new SQLiteHelper(this);  // SQLiteHelper 객체 생성
        });

        binding.btnInsertData.setOnClickListener(v -> {
            sqLiteHelper.insertMember();
        });

        binding.btnGetData.setOnClickListener(v -> {

            // RecyclerView에 사용자 정의 어댑터 연결
            MyRecyclerViewAdapter adapter = new MyRecyclerViewAdapter(); // 어댑터 객체 생성
            // adapter에 데이터 연결
            //   --- 데이터베이스에서 데이터 조회해서 ArrayList에 할당
            ArrayList<String> result = sqLiteHelper.getMembers();
            //   --- 조회된 ArrayList를 Log로 확인하면서, Adapter에 데이터 설정
            for (String str : result) {
                Log.i("MyCheck", str);
                adapter.setItemList(str);
            }
            binding.recyclerView.setAdapter(adapter);                    // RecyclerView에 어댑터 연결 설정
            binding.recyclerView.setLayoutManager(new LinearLayoutManager(this));
        });

        binding.btnBackToHome.setOnClickListener(v -> {
            finish();
        });


    }

    public class SQLiteHelper extends SQLiteOpenHelper {

        private static final String DATABASE_NAME = "myDB";
        private static final int DATABASE_VERSION = 1;

        public SQLiteHelper(Context context) {
            super(context, DATABASE_NAME, null, DATABASE_VERSION);
            // context: DB를 이용하는 Activity
            // Database Name
            // factory: CursorFactory로 기본값은 null로 SQLiteCursor 사용, 레코드 위치를 의미한다.
            // Database version
        }

        @Override
        public void onCreate(SQLiteDatabase db) {  // getReadableDatabase() 또는 writeableDatabase()를 처음 호출할 때, 해당 데이터베이스가 없으면 onCreate 호출...
            db.execSQL("DROP TABLE IF EXISTS Members");
            db.execSQL("CREATE TABLE Members(mid integer primary key autoincrement, mName text, mEmail text)");
        }

        @Override
        public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
            Log.i("MyCheck", "onUpgrade 호출됨");
            Log.i("MyCheck", "oldVersion: " + oldVersion);
            Log.i("MyCheck", "newVersion: " + newVersion);
        }

        public void insertMember() {
            SQLiteDatabase db = sqLiteHelper.getWritableDatabase();
            db.execSQL("INSERT INTO Members (mName, mEmail) VALUES( '김', 'kim@gmail.com')");
            db.execSQL("INSERT INTO Members (mName, mEmail) VALUES( '이', 'lee@gmail.com')");
            db.execSQL("INSERT INTO Members (mName, mEmail) VALUES( '박', 'park@gmail.com')");
            db.close();
        }

        public ArrayList<String> getMembers() {
            //SQLiteDatabase db = this.getReadableDatabase();
            SQLiteDatabase db = sqLiteHelper.getReadableDatabase();
            Cursor cursor = db.rawQuery("SELECT * FROM Members", null);
            ArrayList<String> queryResult = new ArrayList<>();
            while (cursor.moveToNext()) {
                queryResult.add(cursor.getString(0) + " : " +
                        cursor.getString(1) + ":" +
                        cursor.getString(2));
            }
            cursor.close();
            db.close();
            return queryResult;
        }
    }
}