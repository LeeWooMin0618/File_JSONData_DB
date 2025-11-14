package com.example.week_4_3_filedb;

import android.graphics.Color;
import android.os.Bundle;
import android.util.Log;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.databinding.DataBindingUtil;

import com.example.week_4_3_filedb.databinding.ActivityJsonFileBinding;

import org.json.JSONException;
import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.FileReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.Buffer;
import java.util.Calendar;
import java.util.Iterator;
import java.util.TimeZone;

public class JsonFIleActivity extends AppCompatActivity {
    // 레이아웃 정보 관리 객체 변수 선언
    private ActivityJsonFileBinding binding;
    // JSON 데이터
    private JSONObject jsonObject;
    private JSONObject jsonObjectFromFile;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        //setContentView(R.layout.activity_json_file);
        binding = DataBindingUtil.setContentView(this, R.layout.activity_json_file);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        try {
            initJsonData();
        } catch (JSONException | IOException e) {
            throw new RuntimeException(e);
        }

        // button event 처리
        binding.btnApplySettings.setOnClickListener(v -> {
            try {
                if (jsonObjectFromFile.has("fontSize")) {
                    binding.textView.setTextSize(Float.parseFloat(jsonObjectFromFile.getString("fontSize")));
                } else {
                    Log.i("MyCheck", "fontSize가 없음");
                }
                if (jsonObjectFromFile.has("fontColor")) {
                    Log.i("MyCheck", "FontColor는 " + jsonObjectFromFile.getString("fontColor"));
                    binding.textView.setTextColor(Color.parseColor(jsonObjectFromFile.getString("fontColor")));

                } else {
                    Log.i("MyCheck", "fontColor가 없음");
                }
            } catch(Exception e) {
                Log.e("MyCheck", e.getMessage());
            }
        });
    }

    private void initJsonData() throws JSONException, IOException {
        jsonObject = new JSONObject();
        jsonObject.put("fontSize", "25.0");
        jsonObject.put("fontColor", "#FF0000");

        // JSON 데이터를 Log로 확인하며 파일로 저장
        Iterator<String> keyList = jsonObject.keys();
        String filename = "app.settings";
        FileOutputStream fileOutputStream;
        String fileContent;

        fileOutputStream = openFileOutput(filename, MODE_PRIVATE);

        while (keyList.hasNext()) {
            String key = (String) keyList.next();
            Log.i("MyCheck", key + ":" + jsonObject.get(key));
            fileContent = key + ":" + jsonObject.get(key) + "\n";
            fileOutputStream.write(fileContent.getBytes());
        }
        fileOutputStream.close();

        // 파일에서 핻단위로 문자열 읽어서 Json 데이터로
        jsonObjectFromFile = new JSONObject();

        FileInputStream fileInputStream = null;
        InputStreamReader inputStreamReader = null;
        BufferedReader bufferedReader = null;

        try {
            fileInputStream = openFileInput(filename);
            // 바이트 스트림(FileInputStream)을 문자 스트림(InputStreamReader)으로 변환합니다.
            inputStreamReader = new InputStreamReader(fileInputStream, "UTF-8");
            // 문자 스트림을 버퍼를 사용하여 효율적으로 읽기 위해 BufferedReader로 감쌉니다.
            bufferedReader = new BufferedReader(inputStreamReader);

            String line;
            while ((line = bufferedReader.readLine()) != null) {
                String[] keyValue = line.split(":", 2); // ":"을 기준으로 최대 2개로만 분리
                if (keyValue.length == 2) {
                    jsonObjectFromFile.put(keyValue[0], keyValue[1]);
                    Log.i("MyCheck", "파일에서 읽는 중 -> " + keyValue[0] + ":" + keyValue[1]);
                }
            }
        } finally {
            // 리소스 누수를 막기 위해 모든 스트림을 닫아줍니다. (가장 중요)
            try {
                if (bufferedReader != null) bufferedReader.close();
                if (inputStreamReader != null) inputStreamReader.close();
                if (fileInputStream != null) fileInputStream.close();
            } catch (IOException e) {
                Log.e("MyCheck", "스트림 닫기 오류", e);
            }
        }
    } // initJsonData

}