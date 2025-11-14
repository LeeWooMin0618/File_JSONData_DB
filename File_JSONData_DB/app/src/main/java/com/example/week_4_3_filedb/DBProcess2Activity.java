package com.example.week_4_3_filedb;

import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import android.os.Bundle;
import android.util.Log;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.databinding.DataBindingUtil;

import com.example.week_4_3_filedb.databinding.ActivityDbprocess2Binding;

public class DBProcess2Activity extends AppCompatActivity {

    private ActivityDbprocess2Binding binding;
    private SQLiteDatabase sqlDB;
    private MyDBHelper myDBHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        //setContentView(R.layout.activity_dbprocess2);
        binding = DataBindingUtil.setContentView(this, R.layout.activity_dbprocess2);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        // actionBar title 설정
        setSupportActionBar(binding.materialToolbar2);
        getSupportActionBar().setDisplayShowTitleEnabled(true);
        getSupportActionBar().setTitle("그룹 관리 DB 예제");

        // DB 사용
        myDBHelper = new MyDBHelper(this);

        binding.btnInit.setOnClickListener(v -> {
            sqlDB = myDBHelper.getWritableDatabase();
            myDBHelper.onUpgrade(sqlDB, 1, 2);
            sqlDB.close();
            Toast.makeText(getApplicationContext(), "테이블을 초기화합니다.", Toast.LENGTH_SHORT).show();
        });

        binding.btnInsert.setOnClickListener(v -> {
            sqlDB = myDBHelper.getWritableDatabase();

            Log.i("MyCheck", "insert 전...");
            String gName = binding.edtName.getText().toString();
            String gNumber = binding.edtNumber.getText().toString();

            // 1. gName 값에 작은따옴표를 추가합니다.
            // 2. 값을 삽입할 컬럼(gName, gNumber)을 명시적으로 지정합니다.
            String sql = "INSERT INTO groupTBL (gName, gNumber) VALUES('" + gName + "', " + gNumber + ")";
            Log.i("MyCheck", "실행될 SQL: " + sql); // 로그로 실제 쿼리 확인

            sqlDB.execSQL(sql);

            Log.i("MyCheck", "insert 후...");
            sqlDB.close();
            Toast.makeText(this, "입력됨", Toast.LENGTH_SHORT).show();

            binding.btnSelect.callOnClick();
        });

        binding.btnSelect.setOnClickListener(v -> {
            sqlDB = myDBHelper.getReadableDatabase();
            Cursor cursor;
            cursor = sqlDB.rawQuery("SELECT * FROM groupTBL", null);

            String strNames = "그룹이름" + "\r\n" + "------------" + "\r\n";
            String strNumbers = "인원" + "\r\n" + "-------" + "\r\n";
            while( cursor.moveToNext() ) {
                strNames += cursor.getString(1) + "\r\n";
                strNumbers += cursor.getString(2) + "\r\n";
            } // end of while
            binding.edtNameResult.setText(strNames);
            binding.edtNumberResult.setText(strNumbers);

            cursor.close();
            sqlDB.close();

        });
    }

    // inner class
    public static class MyDBHelper extends SQLiteOpenHelper {
        public MyDBHelper(Context context) {
            super(context, "GroupDB", null, 2);
            Log.i("MyCheck", "데이터베이스 헬퍼 생성(DB 버전: 2)");
            Log.i("MyCheck", "데이터베이스 생성");
        }

        @Override
        public void onCreate(SQLiteDatabase db) {
            db.execSQL("CREATE TABLE groupTBL(gid integer primary key autoincrement, gName CHAR(20), gNumber INTEGER)");
            Log.i("MyCheck", "테이블 생성");
        }

        @Override
        public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
            db.execSQL("DROP TABLE IF EXISTS groupTBL");
            onCreate(db);
        }
    }
}