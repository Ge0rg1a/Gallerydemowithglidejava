package com.example.gallerydemowithglidejava;

import android.net.Uri;
import android.os.Bundle;
import android.widget.ImageView;

import androidx.appcompat.app.AppCompatActivity;

import com.bumptech.glide.Glide;
import com.bumptech.glide.load.resource.drawable.DrawableTransitionOptions;

public class ImageDetailActivity extends AppCompatActivity {

    private ImageView imageViewDetail;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_image_detail);

        imageViewDetail = findViewById(R.id.imageViewDetail);

        String uriString = getIntent().getStringExtra("image_uri");
        if (uriString != null) {
            Uri imageUri = Uri.parse(uriString);
            loadImage(imageUri);
        }
    }

    private void loadImage(Uri uri) {
        Glide.with(this)
                .load(uri)
                .transition(DrawableTransitionOptions.withCrossFade())
                .error(android.R.drawable.ic_menu_report_image)
                .into(imageViewDetail);
    }
}