package com.example.week_4_3_filedb;

import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.util.Log;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.databinding.DataBindingUtil;

import com.example.week_4_3_filedb.databinding.ActivityFileProcessBinding;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.Calendar;
import java.util.TimeZone;

public class FileProcessActivity extends AppCompatActivity {

    private ActivityFileProcessBinding binding;
    private String filename;
    private Boolean isDirty = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        //setContentView(R.layout.activity_file_process);
        binding = DataBindingUtil.setContentView(this, R.layout.activity_file_process);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        // ActionBar 설정
        setSupportActionBar(binding.materialToolbar);
        getSupportActionBar().setDisplayShowTitleEnabled(true);
        getSupportActionBar().setTitle("간단한 일기장");
        // 시작할 때 저장(수정) 버튼 비활성화
        binding.button.setEnabled(false);

        // datePicker 초기화 - AVD의 TimeZone을 설정하지 않은 경우 대비 Asia/Seoul로 설정
        TimeZone timeZone = TimeZone.getTimeZone("Asia/Seoul");
        Calendar calendar = Calendar.getInstance(timeZone); // 설정된 TimeZone의 날짜 가져오기
        int year = calendar.get(Calendar.YEAR);
        int month = calendar.get(Calendar.MONTH);
        int day = calendar.get(Calendar.DAY_OF_MONTH);
        // Calendar 날짜 확인
        Log.d("MyCheck", "From Calendar: " + year + "년 " + (month + 1) + "월 " + day);  // 현재 월
        // DatePicker의 날짜 설정 - UI를 즉시 갱신한다.
        binding.datePicker.updateDate(year, month , day);
        Log.d("MyCheck", "From DatePicker: " + binding.datePicker.getYear() + "년 " +
                                                       binding.datePicker.getMonth() + 1 + "월 " +
                                                       binding.datePicker.getDayOfMonth());
        // Dialog 타입의 DatePicker를 사용할 때는 datePicker.getDatePicker().updateDate() 사용...

        // 현재 날짜를 이용해서 파일 찾아 Open
        filename = String.valueOf(year) + "_" + String.valueOf(month + 1) + "_" + String.valueOf(day) + ".txt";
        String fileContent = readFile(filename);
        binding.editTextText.setText(fileContent);
        Log.i("MyCheck", "기본 동작 확인, 파일 이름은 " + filename + "입니다.");
        Log.i("MyCheck", "파일 내용은 " + binding.editTextText.getText().toString());

        // 여기까지가 기본 동작

        // "새로 저장하기" 버튼 이벤트
        binding.button.setOnClickListener(v -> {
            saveContentToFile();
        });

        // datePicker의 날짜가 변경됨을 처리하는 이벤트 핸들러
        binding.datePicker.setOnDateChangedListener((view, yearOfDatePicker, monthOfYear, dayOfMonth) -> {
            // datePicker의 날짜가 변경되면..
            Log.i("MyCheck", "날짜가 변경되어 파일 이름이 바뀝니다.");
            Log.i("MyCheck", "현재 파일 이름은 " + filename);
            Log.i("MyCheck", "변경된 파일 이름은 " + String.valueOf(yearOfDatePicker) + "_" + String.valueOf(monthOfYear + 1) + "_" + String.valueOf(dayOfMonth) + ".txt");

            // 현재 작업 중인 내용 저장
            saveContentToFile();
            // 변경된 날짜로 파일이 존재하는지 확인하고 있으면 read and open, 없으면 새로 만들기
            filename = String.valueOf(yearOfDatePicker) + "_" + String.valueOf(monthOfYear + 1) + "_" + String.valueOf(dayOfMonth) + ".txt"; // 파일 이름 변경
            String existFileContent = readFile(filename);
            binding.editTextText.setText(existFileContent);
        });

        // editText의 내용이 변경됨을 처리하는 이벤트 핸들러
        binding.editTextText.addTextChangedListener(new TextWatcher() {

            @Override
            public void afterTextChanged(Editable s) {
                isDirty = true;  // 변경되었음을 설정
                binding.button.setEnabled(true);
                Log.i("MyCheck", "afterTextChanged는 변경 후에 호출된다.");
            }

            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
                Log.i("MyCheck", "beforeTextChanged는 변경 전에 호출된다.");
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                Log.i("MyCheck", "onTextChanged는 변경 중에 호출된다.");
            }
        });

    } // end of onCreate

    private void saveContentToFile() {
        if(isDirty == false)  return;
        // isDirty == true 즉, 변경되었을 때만 저장
        FileOutputStream fileOutputStream = null;
        String outputFileContent = binding.editTextText.getText().toString();
        try {
            fileOutputStream = openFileOutput(filename, MODE_PRIVATE);
            fileOutputStream.write(outputFileContent.getBytes());
            fileOutputStream.close();
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
        binding.button.setText("수정");
        binding.button.setEnabled(false);
        // 저장이 완료되면 isDirty를 false로 설정
        isDirty = false;
    }

    public String readFile(String filename) {
        String fileContent = "";
        FileInputStream inputFileStream = null;
        ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream();
        Log.i("MyCheck", filename + " : 파일 읽기 확인");
        try {
            inputFileStream = openFileInput(filename);
            byte[] buffer = new byte[1024];
            int bytesRead;
            while ((bytesRead = inputFileStream.read(buffer)) != -1) {
                byteArrayOutputStream.write(buffer, 0, bytesRead);
            }
            fileContent = byteArrayOutputStream.toString(StandardCharsets.UTF_8);
        } catch (IOException e) {  // 모르면 Exception
            Toast.makeText(this, "파일이 없습니다.", Toast.LENGTH_SHORT).show();
            binding.button.setText("새로 저장하기");
            binding.button.setEnabled(true);
        } finally {
            try {
                if(inputFileStream != null) {
                    inputFileStream.close();
                }
                byteArrayOutputStream.close();
            } catch(IOException e) {
                Log.e("MyCheck", "파일 스트림을 닫는 중 오류 발생");
            }
        }
        Log.i("MyCheck", "파일에서 읽은 내용은: " + fileContent);
        return fileContent;
    }

}