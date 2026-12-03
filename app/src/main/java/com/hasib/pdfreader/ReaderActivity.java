package com.hasib.pdfreader;

import android.graphics.Bitmap;
import android.graphics.Color;
import android.graphics.pdf.PdfRenderer;
import android.net.Uri;
import android.os.Bundle;
import android.os.ParcelFileDescriptor;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import java.io.IOException;

/**
 * Reader screen: renders ONE page at a time with Android's built-in
 * PdfRenderer, so even a 500MB RAM phone runs it smoothly.
 * No internet, no extra library.
 */
public class ReaderActivity extends AppCompatActivity {

    private ParcelFileDescriptor descriptor;
    private PdfRenderer renderer;
    private PdfRenderer.Page currentPage;
    private Bitmap currentBitmap;

    private ImageView pageImage;
    private TextView pageInfo;
    private int pageIndex = 0;
    private float zoom = 1f; // 1 = fit width, tap Zoom to enlarge

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_reader);

        pageImage = findViewById(R.id.page_image);
        pageInfo = findViewById(R.id.page_info);
        Button prev = findViewById(R.id.btn_prev);
        Button next = findViewById(R.id.btn_next);
        Button zoomBtn = findViewById(R.id.btn_zoom);

        Uri uri = getIntent().getData();
        if (uri == null) {
            finish();
            return;
        }

        try {
            descriptor = getContentResolver().openFileDescriptor(uri, "r");
            renderer = new PdfRenderer(descriptor);
        } catch (IOException | SecurityException e) {
            Toast.makeText(this, "PDF khola jay ni: " + e.getMessage(),
                    Toast.LENGTH_LONG).show();
            finish();
            return;
        }

        prev.setOnClickListener(v -> {
            if (pageIndex > 0) {
                pageIndex--;
                showPage();
            }
        });
        next.setOnClickListener(v -> {
            if (renderer != null && pageIndex < renderer.getPageCount() - 1) {
                pageIndex++;
                showPage();
            }
        });
        zoomBtn.setOnClickListener(v -> {
            zoom = (zoom >= 2f) ? 1f : zoom + 0.5f;
            showPage();
        });

        pageImage.post(this::showPage);
    }

    private void showPage() {
        if (renderer == null) return;
        if (currentPage != null) {
            currentPage.close();
            currentPage = null;
        }
        if (currentBitmap != null) {
            pageImage.setImageBitmap(null);
            currentBitmap.recycle();
            currentBitmap = null;
        }

        currentPage = renderer.openPage(pageIndex);

        int viewWidth = pageImage.getWidth();
        if (viewWidth <= 0) viewWidth = getResources().getDisplayMetrics().widthPixels;
        int targetWidth = (int) (viewWidth * zoom);
        // Cap the bitmap size so low-RAM phones never run out of memory
        targetWidth = Math.min(targetWidth, 1600);
        int targetHeight = (int) ((float) targetWidth
                * currentPage.getHeight() / currentPage.getWidth());

        currentBitmap = Bitmap.createBitmap(
                targetWidth, targetHeight, Bitmap.Config.ARGB_8888);
        currentBitmap.eraseColor(Color.WHITE);
        currentPage.render(currentBitmap, null, null,
                PdfRenderer.Page.RENDER_MODE_FOR_DISPLAY);
        pageImage.setImageBitmap(currentBitmap);

        pageInfo.setText("Page " + (pageIndex + 1) + " / " + renderer.getPageCount());
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (currentPage != null) currentPage.close();
        if (currentBitmap != null) currentBitmap.recycle();
        try {
            if (renderer != null) renderer.close();
            if (descriptor != null) descriptor.close();
        } catch (IOException ignored) { }
    }
}
