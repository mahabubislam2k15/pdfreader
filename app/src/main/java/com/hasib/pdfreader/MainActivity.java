package com.hasib.pdfreader;

import android.Manifest;
import android.content.ContentUris;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.database.Cursor;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Environment;
import android.provider.MediaStore;
import android.provider.Settings;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.Button;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

import java.util.ArrayList;
import java.util.List;

/**
 * Home screen: lists every PDF stored on the phone.
 * Tap a file to read it. Everything is offline - no internet is used.
 */
public class MainActivity extends AppCompatActivity {

    private static final int REQ_PERMISSION = 100;
    private static final int REQ_OPEN_FILE = 101;

    private ListView listView;
    private TextView emptyText;
    private Button permissionButton;
    private final List<PdfItem> items = new ArrayList<>();
    private PdfAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        listView = findViewById(R.id.pdf_list);
        emptyText = findViewById(R.id.empty_text);
        permissionButton = findViewById(R.id.permission_button);
        Button openButton = findViewById(R.id.open_button);

        adapter = new PdfAdapter();
        listView.setAdapter(adapter);
        listView.setOnItemClickListener((parent, view, position, id) ->
                openReader(items.get(position).uri));

        permissionButton.setOnClickListener(v -> requestAccess());
        openButton.setOnClickListener(v -> {
            Intent intent = new Intent(Intent.ACTION_OPEN_DOCUMENT);
            intent.addCategory(Intent.CATEGORY_OPENABLE);
            intent.setType("application/pdf");
            intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION
                    | Intent.FLAG_GRANT_PERSISTABLE_URI_PERMISSION);
            startActivityForResult(intent, REQ_OPEN_FILE);
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (hasAccess()) {
            permissionButton.setVisibility(View.GONE);
            loadPdfs();
        } else {
            permissionButton.setVisibility(View.VISIBLE);
            emptyText.setText("PDF list dekhate storage permission lagbe.");
            emptyText.setVisibility(View.VISIBLE);
        }
    }

    private boolean hasAccess() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            return Environment.isExternalStorageManager()
                    || ContextCompat.checkSelfPermission(this,
                            Manifest.permission.READ_EXTERNAL_STORAGE)
                            == PackageManager.PERMISSION_GRANTED;
        }
        return ContextCompat.checkSelfPermission(this,
                Manifest.permission.READ_EXTERNAL_STORAGE)
                == PackageManager.PERMISSION_GRANTED;
    }

    private void requestAccess() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            try {
                Intent intent = new Intent(
                        Settings.ACTION_MANAGE_APP_ALL_FILES_ACCESS_PERMISSION);
                intent.setData(Uri.parse("package:" + getPackageName()));
                startActivity(intent);
                return;
            } catch (Exception ignored) {
                // fall through to the normal permission request
            }
        }
        ActivityCompat.requestPermissions(this,
                new String[]{Manifest.permission.READ_EXTERNAL_STORAGE},
                REQ_PERMISSION);
    }

    @Override
    public void onRequestPermissionsResult(int requestCode,
            @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == REQ_PERMISSION) {
            if (grantResults.length > 0
                    && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                loadPdfs();
            } else {
                Toast.makeText(this, "Permission chara PDF list asbe na",
                        Toast.LENGTH_SHORT).show();
            }
        }
    }

    /** Finds all PDF files on the phone through MediaStore. */
    private void loadPdfs() {
        items.clear();
        Uri collection = MediaStore.Files.getContentUri("external");
        String[] projection = {
                MediaStore.Files.FileColumns._ID,
                MediaStore.Files.FileColumns.DISPLAY_NAME,
                MediaStore.Files.FileColumns.SIZE
        };
        String selection = MediaStore.Files.FileColumns.MIME_TYPE + " = ?";
        String[] args = {"application/pdf"};
        String order = MediaStore.Files.FileColumns.DISPLAY_NAME + " ASC";

        try (Cursor cursor = getContentResolver().query(
                collection, projection, selection, args, order)) {
            if (cursor != null) {
                int idCol = cursor.getColumnIndexOrThrow(
                        MediaStore.Files.FileColumns._ID);
                int nameCol = cursor.getColumnIndexOrThrow(
                        MediaStore.Files.FileColumns.DISPLAY_NAME);
                int sizeCol = cursor.getColumnIndexOrThrow(
                        MediaStore.Files.FileColumns.SIZE);
                while (cursor.moveToNext()) {
                    long id = cursor.getLong(idCol);
                    String name = cursor.getString(nameCol);
                    long size = cursor.isNull(sizeCol) ? 0 : cursor.getLong(sizeCol);
                    Uri uri = ContentUris.withAppendedId(collection, id);
                    items.add(new PdfItem(name, size, uri));
                }
            }
        } catch (Exception e) {
            Toast.makeText(this, "PDF list load hoy ni: " + e.getMessage(),
                    Toast.LENGTH_LONG).show();
        }

        adapter.notifyDataSetChanged();
        emptyText.setText("Phone-e kono PDF pawa jay ni.");
        emptyText.setVisibility(items.isEmpty() ? View.VISIBLE : View.GONE);
    }

    private void openReader(Uri uri) {
        Intent intent = new Intent(this, ReaderActivity.class);
        intent.setData(uri);
        intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
        startActivity(intent);
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == REQ_OPEN_FILE && resultCode == RESULT_OK
                && data != null && data.getData() != null) {
            Uri uri = data.getData();
            try {
                getContentResolver().takePersistableUriPermission(uri,
                        Intent.FLAG_GRANT_READ_URI_PERMISSION);
            } catch (Exception ignored) { }
            openReader(uri);
        }
    }

    private class PdfAdapter extends BaseAdapter {
        @Override public int getCount() { return items.size(); }
        @Override public Object getItem(int position) { return items.get(position); }
        @Override public long getItemId(int position) { return position; }

        @Override
        public View getView(int position, View convertView, ViewGroup parent) {
            if (convertView == null) {
                convertView = LayoutInflater.from(MainActivity.this)
                        .inflate(R.layout.item_pdf, parent, false);
            }
            PdfItem item = items.get(position);
            TextView name = convertView.findViewById(R.id.item_name);
            TextView size = convertView.findViewById(R.id.item_size);
            name.setText(item.name);
            size.setText(item.sizeText());
            return convertView;
        }
    }
}
