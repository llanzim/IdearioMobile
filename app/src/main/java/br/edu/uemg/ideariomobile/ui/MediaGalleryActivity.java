package br.edu.uemg.ideariomobile.ui;

import android.content.Context;
import android.content.Intent;
import android.graphics.Bitmap;
import android.net.Uri;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.ImageView;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.PickVisualMediaRequest;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.android.material.button.MaterialButton;

import java.io.File;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import br.edu.uemg.ideariomobile.R;
import br.edu.uemg.ideariomobile.utils.MediaFileHelper;
import br.edu.uemg.ideariomobile.utils.ThemeHelper;

public class MediaGalleryActivity extends AppCompatActivity {

    public static final String EXTRA_MEDIA_TYPE = "extra_media_type";
    public static final String EXTRA_SELECTED_MEDIA_PATH = "extra_selected_media_path";

    private final Map<String, Bitmap> thumbCache = new HashMap<>();
    private final ExecutorService importExecutor = Executors.newSingleThreadExecutor();

    private String mediaType;
    private MaterialButton btnPickDeviceGallery;

    private final ActivityResultLauncher<PickVisualMediaRequest> deviceGalleryLauncher =
            registerForActivityResult(new ActivityResultContracts.PickVisualMedia(), uri -> {
                if (uri != null) {
                    importFromDeviceGallery(uri);
                }
            });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        ThemeHelper.applySavedTheme(this);
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_media_gallery);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.galleryRoot), (v, insets) -> {
            Insets bars = insets.getInsets(WindowInsetsCompat.Type.systemBars() | WindowInsetsCompat.Type.displayCutout());
            v.setPadding(bars.left, bars.top, bars.right, bars.bottom);
            return insets;
        });

        mediaType = getIntent().getStringExtra(EXTRA_MEDIA_TYPE);

        MaterialButton btnBack = findViewById(R.id.btnBackGallery);
        TextView txtHeader = findViewById(R.id.txtGalleryHeader);
        TextView txtEmpty = findViewById(R.id.txtGalleryEmpty);
        ListView listMedia = findViewById(R.id.listGalleryMedia);
        btnPickDeviceGallery = findViewById(R.id.btnPickDeviceGallery);

        if (MediaFileHelper.TYPE_PHOTO.equals(mediaType)) {
            txtHeader.setText("Galeria de Fotos");
            btnPickDeviceGallery.setText("📱 Galeria do aparelho (somente fotos)");
        } else if (MediaFileHelper.TYPE_VIDEO.equals(mediaType)) {
            txtHeader.setText("Galeria de Vídeos");
            btnPickDeviceGallery.setText("📱 Galeria do aparelho (somente vídeos)");
        } else {
            txtHeader.setText("Galeria Interna");
            btnPickDeviceGallery.setText("📱 Galeria do aparelho");
        }

        btnBack.setOnClickListener(v -> finish());
        btnPickDeviceGallery.setOnClickListener(v -> openDeviceGalleryPicker());

        List<File> files = MediaFileHelper.listMediaFiles(this, mediaType);
        if (files.isEmpty()) {
            txtEmpty.setVisibility(View.VISIBLE);
            listMedia.setVisibility(View.GONE);
            return;
        }

        txtEmpty.setVisibility(View.GONE);
        listMedia.setVisibility(View.VISIBLE);

        MediaGalleryAdapter adapter = new MediaGalleryAdapter(this, files);
        listMedia.setAdapter(adapter);

        listMedia.setOnItemClickListener((parent, view, position, id) -> {
            File selected = files.get(position);
            returnSelectedPath(selected.getAbsolutePath());
        });
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        importExecutor.shutdown();
    }

    private void openDeviceGalleryPicker() {
        ActivityResultContracts.PickVisualMedia.VisualMediaType pickerType;
        if (MediaFileHelper.TYPE_VIDEO.equals(mediaType)) {
            pickerType = ActivityResultContracts.PickVisualMedia.VideoOnly.INSTANCE;
        } else if (MediaFileHelper.TYPE_PHOTO.equals(mediaType)) {
            pickerType = ActivityResultContracts.PickVisualMedia.ImageOnly.INSTANCE;
        } else {
            pickerType = ActivityResultContracts.PickVisualMedia.ImageAndVideo.INSTANCE;
        }

        deviceGalleryLauncher.launch(new PickVisualMediaRequest.Builder()
                .setMediaType(pickerType)
                .build());
    }

    private void importFromDeviceGallery(Uri uri) {
        btnPickDeviceGallery.setEnabled(false);
        btnPickDeviceGallery.setText("Importando mídia…");

        String targetType = MediaFileHelper.TYPE_VIDEO.equals(mediaType)
                ? MediaFileHelper.TYPE_VIDEO
                : MediaFileHelper.TYPE_PHOTO;

        importExecutor.execute(() -> {
            File copied = MediaFileHelper.copyUriToMediaFile(getApplicationContext(), uri, targetType);
            runOnUiThread(() -> {
                if (isFinishing() || isDestroyed()) {
                    return;
                }
                if (copied != null) {
                    returnSelectedPath(copied.getAbsolutePath());
                } else {
                    btnPickDeviceGallery.setEnabled(true);
                    btnPickDeviceGallery.setText(MediaFileHelper.TYPE_VIDEO.equals(mediaType)
                            ? "📱 Galeria do aparelho (somente vídeos)"
                            : "📱 Galeria do aparelho (somente fotos)");
                    Toast.makeText(
                            this,
                            "Não foi possível importar a mídia selecionada.",
                            Toast.LENGTH_SHORT
                    ).show();
                }
            });
        });
    }

    private void returnSelectedPath(String path) {
        Intent result = new Intent();
        result.putExtra(EXTRA_SELECTED_MEDIA_PATH, path);
        setResult(RESULT_OK, result);
        finish();
    }

    private class MediaGalleryAdapter extends ArrayAdapter<File> {

        MediaGalleryAdapter(@NonNull Context context, @NonNull List<File> items) {
            super(context, 0, items);
        }

        @NonNull
        @Override
        public View getView(int position, @Nullable View convertView, @NonNull ViewGroup parent) {
            View view = convertView;
            if (view == null) {
                view = LayoutInflater.from(getContext())
                        .inflate(R.layout.item_media_gallery, parent, false);
            }

            File file = getItem(position);
            if (file == null) {
                return view;
            }

            ImageView imgThumb = view.findViewById(R.id.imgGalleryThumb);
            TextView txtVideoBadge = view.findViewById(R.id.txtGalleryVideoBadge);
            TextView txtTitle = view.findViewById(R.id.txtGalleryTitle);
            TextView txtMeta = view.findViewById(R.id.txtGalleryMeta);

            String path = file.getAbsolutePath();
            boolean isVideo = file.getName().endsWith(".mp4");

            txtVideoBadge.setVisibility(isVideo ? View.VISIBLE : View.GONE);
            String label = isVideo ? "🎬 Vídeo" : "📷 Foto";
            txtTitle.setText(label + " • " + MediaFileHelper.formatModifiedDate(file.lastModified()));
            txtMeta.setText(file.getName() + " • " + MediaFileHelper.formatFileSize(file.length()));

            Bitmap thumb = thumbCache.get(path);
            if (thumb == null && !thumbCache.containsKey(path)) {
                thumb = isVideo
                        ? MediaFileHelper.decodeVideoThumbnail(path, 200)
                        : MediaFileHelper.decodeSampledBitmap(path, 200, 200);
                thumbCache.put(path, thumb);
            }

            if (thumb != null) {
                imgThumb.setImageBitmap(thumb);
            } else {
                imgThumb.setImageDrawable(null);
            }

            return view;
        }
    }
}