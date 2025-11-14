package com.example.week_4_3_filedb;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.util.Log;
import android.widget.DatePicker;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.databinding.DataBindingUtil;

import com.example.week_4_3_filedb.databinding.ActivityMainBinding;

import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.util.Calendar;

public class MainActivity extends AppCompatActivity {

    private ActivityMainBinding binding;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        //setContentView(R.layout.activity_main);
        binding = DataBindingUtil.setContentView(this, R.layout.activity_main);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        // ActionBar 설정
        setSupportActionBar(binding.materialToolbar);
        getSupportActionBar().setDisplayShowTitleEnabled(true);
        getSupportActionBar().setTitle("File과 DB 사용하기");

        // 파일 처리 button 이벤트 핸들러 
        binding.btnFileProcess.setOnClickListener(v -> {
            Intent intent = new Intent(this, FileProcessActivity.class);
            startActivity(intent);
        });
        // DB 처리 button 이벤트 핸들러 
        binding.btnDBProcess.setOnClickListener(v -> {
            Intent intent = new Intent(this, DBProcessActivity.class);
            startActivity(intent);
        });
        // JSON 데이터 처리 button 이벤트 핸들러
        binding.btnJsonProcess.setOnClickListener(v -> {
            Intent intent = new Intent(this, JsonFIleActivity.class);
            startActivity(intent);
        });

        // Database - Group 관리 예제
        binding.btnDBProcess2.setOnClickListener(v -> {
            Intent intent = new Intent(this, DBProcess2Activity.class);
            startActivity(intent);
        });

    } // onCreate

}