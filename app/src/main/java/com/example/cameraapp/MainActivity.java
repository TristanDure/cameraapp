package com.example.cameraapp; // !!! 改成你的包名 !!!

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.core.content.FileProvider;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.net.Uri;
import android.os.Bundle;
import android.os.Environment;
import android.provider.MediaStore;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.Toast;

import java.io.File;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class MainActivity extends AppCompatActivity {

    private static final int PERMISSION_CODE = 100;
    private static final int CAMERA_REQUEST_CODE = 101;

    private ImageView ivPhoto;
    private Button btnTakePhoto;
    private String currentPhotoPath; // 保存当前图片的绝对路径

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        ivPhoto = findViewById(R.id.iv_photo);
        btnTakePhoto = findViewById(R.id.btn_take_photo);

        btnTakePhoto.setOnClickListener(v -> checkPermissionAndCamera());
    }

    // 1. 检查权限
    private void checkPermissionAndCamera() {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA) != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this, new String[]{Manifest.permission.CAMERA}, PERMISSION_CODE);
        } else {
            openCamera();
        }
    }

    // 2. 权限回调处理
    @Override
    public void onRequestPermissionsResult(int requestCode, String[] permissions, int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == PERMISSION_CODE) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                openCamera();
            } else {
                Toast.makeText(this, "需要相机权限才能拍照", Toast.LENGTH_SHORT).show();
            }
        }
    }

    // 3. 打开相机核心逻辑
    private void openCamera() {
        Intent takePictureIntent = new Intent(MediaStore.ACTION_IMAGE_CAPTURE);

        // 确保有相机应用处理这个 Intent
        if (takePictureIntent.resolveActivity(getPackageManager()) != null) {
            File photoFile = null;
            try {
                photoFile = createImageFile(); // 创建一个空文件用于保存图片
            } catch (IOException ex) {
                Toast.makeText(this, "创建文件失败", Toast.LENGTH_SHORT).show();
            }

            // 如果文件创建成功，就启动相机
            if (photoFile != null) {
                // 获取安全的 URI
                Uri photoURI = FileProvider.getUriForFile(this,
                        getApplicationContext().getPackageName() + ".fileprovider",
                        photoFile);

                // 告诉相机把照片存到这个 URI 指向的地方
                takePictureIntent.putExtra(MediaStore.EXTRA_OUTPUT, photoURI);
                startActivityForResult(takePictureIntent, CAMERA_REQUEST_CODE);
            }
        } else {
            Toast.makeText(this, "没找到相机应用", Toast.LENGTH_SHORT).show();
        }
    }

    // 4. 创建保存图片的文件
    private File createImageFile() throws IOException {
        // 使用时间戳作为文件名，防止重复
        String timeStamp = new SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault()).format(new Date());
        String imageFileName = "JPEG_" + timeStamp + "_";

        // 获取应用私有存储目录下的 Pictures 文件夹
        File storageDir = getExternalFilesDir(Environment.DIRECTORY_PICTURES);
        File image = File.createTempFile(
                imageFileName,  /* 前缀 */
                ".jpg",         /* 后缀 */
                storageDir      /* 目录 */
        );

        // 保存路径供后续显示使用
        currentPhotoPath = image.getAbsolutePath();
        return image;
    }

    // 5. 拍照完成后的回调
    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == CAMERA_REQUEST_CODE && resultCode == RESULT_OK) {
            // 将保存的图片显示出来
            displayPhoto();
            Toast.makeText(this, "照片已保存: " + currentPhotoPath, Toast.LENGTH_LONG).show();
        }
    }

    // 6. 显示图片
    private void displayPhoto() {
        // 简单地通过路径加载图片
        // 在实际生产中，为了防止OOM(内存溢出)，通常需要对图片进行压缩处理，或者使用 Glide/Picasso 库
        Bitmap bitmap = BitmapFactory.decodeFile(currentPhotoPath);
        ivPhoto.setImageBitmap(bitmap);

        // 稍微旋转一下图片？有时候三星/小米手机拍出来的可能是横着的
        // 这里暂时不做复杂的 Exif 旋转处理，先保证显示出来
    }
}
