package br.edu.uemg.ideariomobile.ui;

import android.content.Intent;
import android.content.res.ColorStateList;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Matrix;
import android.media.ExifInterface;
import android.os.Bundle;
import android.view.View;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.MediaController;
import android.widget.TextView;
import android.widget.Toast;
import android.widget.VideoView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.card.MaterialCardView;

import java.io.File;
import java.io.IOException;

import br.edu.uemg.ideariomobile.R;
import br.edu.uemg.ideariomobile.dao.IdeaDao;
import br.edu.uemg.ideariomobile.model.IdeaModel;
import br.edu.uemg.ideariomobile.model.OperationResult;
import br.edu.uemg.ideariomobile.utils.BadgeStyleHelper;
import br.edu.uemg.ideariomobile.utils.DateFormatHelper;
import br.edu.uemg.ideariomobile.utils.ThemeHelper;

public class IdeaDetailActivity extends AppCompatActivity {

    public static final String EXTRA_IDEA_ID = "extra_idea_id";

    private IdeaDao ideaDao;
    private long ideaId = -1L;
    private IdeaModel currentIdea;

    private TextView txtTitle;
    private TextView txtCategory;
    private TextView txtPriority;
    private TextView txtStatus;
    private TextView txtDescription;
    private TextView txtDate;
    private TextView txtCompletedNotice;
    private MaterialButton btnEdit;
    private MaterialButton btnArchive;

    // Seção de Foto
    private MaterialCardView cardDetailPhoto;
    private ImageView imgDetailPhoto;
    private TextView txtPhotoMissing;

    // Seção de Vídeo
    private MaterialCardView cardDetailVideo;
    private FrameLayout containerDetailVideo;
    private VideoView videoDetailPlayer;
    private MaterialButton btnToggleVideo;
    private TextView txtVideoMissing;
    private boolean videoPrepared = false;
    private String activeVideoPath = null;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        ThemeHelper.applySavedTheme(this);
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_idea_detail);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.detailRoot), (v, insets) -> {
            Insets bars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(bars.left, bars.top, bars.right, bars.bottom);
            return insets;
        });

        ideaDao = new IdeaDao(this);
        ideaId = getIntent().getLongExtra(EXTRA_IDEA_ID, -1L);
        if (ideaId <= 0) {
            Toast.makeText(this, R.string.msg_not_found, Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        txtTitle = findViewById(R.id.txtDetailTitle);
        txtCategory = findViewById(R.id.txtDetailCategory);
        txtPriority = findViewById(R.id.txtDetailPriority);
        txtStatus = findViewById(R.id.txtDetailStatus);
        txtDescription = findViewById(R.id.txtDetailDescription);
        txtDate = findViewById(R.id.txtDetailDate);
        txtCompletedNotice = findViewById(R.id.txtCompletedNotice);
        btnEdit = findViewById(R.id.btnEditDetail);
        btnArchive = findViewById(R.id.btnArchiveDetail);

        cardDetailPhoto = findViewById(R.id.cardDetailPhoto);
        imgDetailPhoto = findViewById(R.id.imgDetailPhoto);
        txtPhotoMissing = findViewById(R.id.txtPhotoMissing);

        cardDetailVideo = findViewById(R.id.cardDetailVideo);
        containerDetailVideo = findViewById(R.id.containerDetailVideo);
        videoDetailPlayer = findViewById(R.id.videoDetailPlayer);
        btnToggleVideo = findViewById(R.id.btnToggleVideo);
        txtVideoMissing = findViewById(R.id.txtVideoMissing);

        MediaController controller = new MediaController(this);
        controller.setAnchorView(videoDetailPlayer);
        videoDetailPlayer.setMediaController(controller);

        videoDetailPlayer.setOnPreparedListener(mp -> {
            videoPrepared = true;
            // Exibe o primeiro quadro como prévia antes de reproduzir
            videoDetailPlayer.seekTo(1);
        });

        videoDetailPlayer.setOnCompletionListener(mp ->
                btnToggleVideo.setText("▶ Reproduzir vídeo")
        );

        videoDetailPlayer.setOnErrorListener((mp, what, extra) -> {
            videoPrepared = false;
            showVideoMissing("Não foi possível reproduzir este vídeo.");
            return true;
        });

        MaterialButton btnBack = findViewById(R.id.btnBackDetail);
        MaterialButton btnDelete = findViewById(R.id.btnDeleteDetail);

        btnBack.setOnClickListener(v -> finish());
        btnEdit.setOnClickListener(v -> openEdit());
        btnArchive.setOnClickListener(v -> confirmArchive());
        btnDelete.setOnClickListener(v -> confirmDelete());
        btnToggleVideo.setOnClickListener(v -> toggleVideoPlayback());
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadIdea();
    }

    @Override
    protected void onPause() {
        super.onPause();
        if (videoDetailPlayer != null && videoDetailPlayer.isPlaying()) {
            videoDetailPlayer.pause();
            btnToggleVideo.setText("▶ Reproduzir vídeo");
        }
    }

    @Override
    protected void onStop() {
        super.onStop();
        if (videoDetailPlayer != null) {
            videoDetailPlayer.stopPlayback();
            videoPrepared = false;
        }
    }

    private void loadIdea() {
        currentIdea = ideaDao.findById(ideaId);
        if (currentIdea == null) {
            Toast.makeText(this, R.string.msg_not_found, Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        txtTitle.setText(currentIdea.getTitle());
        txtDescription.setText(currentIdea.getDescription());
        txtDate.setText(getString(R.string.label_created_at) + ": "
                + DateFormatHelper.formatForDisplay(currentIdea.getCreatedAt()));

        BadgeStyleHelper.applyCategory(this, txtCategory, currentIdea.getCategoryName());
        BadgeStyleHelper.applyPriority(this, txtPriority, currentIdea.getPriority());
        BadgeStyleHelper.applyStatus(this, txtStatus, currentIdea.getStatus());

        if (currentIdea.isEditable()) {
            btnEdit.setVisibility(View.VISIBLE);
            txtCompletedNotice.setVisibility(View.GONE);
        } else {
            btnEdit.setVisibility(View.GONE);
            txtCompletedNotice.setVisibility(View.VISIBLE);
            ViewCompat.setBackgroundTintList(
                    txtCompletedNotice,
                    ColorStateList.valueOf(ContextCompat.getColor(this, R.color.badge_green_bg))
            );
        }

        btnArchive.setVisibility(currentIdea.isArchived() ? View.GONE : View.VISIBLE);

        bindPhotoSection();
        bindVideoSection();
    }

    private void bindPhotoSection() {
        if (!currentIdea.hasPhoto()) {
            cardDetailPhoto.setVisibility(View.GONE);
            imgDetailPhoto.setImageDrawable(null);
            return;
        }

        cardDetailPhoto.setVisibility(View.VISIBLE);
        File photoFile = new File(currentIdea.getPhotoPath());
        if (!photoFile.exists() || photoFile.length() == 0) {
            showPhotoMissing("⚠️ O arquivo desta foto não foi encontrado no aparelho.");
            return;
        }

        Bitmap bitmap = decodePhotoWithOrientation(photoFile.getAbsolutePath(), 1080, 1080);
        if (bitmap == null) {
            showPhotoMissing("⚠️ Não foi possível carregar a imagem desta foto.");
            return;
        }

        imgDetailPhoto.setImageBitmap(bitmap);
        imgDetailPhoto.setVisibility(View.VISIBLE);
        txtPhotoMissing.setVisibility(View.GONE);
    }

    private void showPhotoMissing(String message) {
        imgDetailPhoto.setVisibility(View.GONE);
        imgDetailPhoto.setImageDrawable(null);
        txtPhotoMissing.setText(message);
        txtPhotoMissing.setVisibility(View.VISIBLE);
        ViewCompat.setBackgroundTintList(
                txtPhotoMissing,
                ColorStateList.valueOf(ContextCompat.getColor(this, R.color.badge_amber_bg))
        );
    }

    private void bindVideoSection() {
        videoDetailPlayer.stopPlayback();
        videoPrepared = false;
        activeVideoPath = null;
        btnToggleVideo.setText("▶ Reproduzir vídeo");

        if (!currentIdea.hasVideo()) {
            cardDetailVideo.setVisibility(View.GONE);
            return;
        }

        cardDetailVideo.setVisibility(View.VISIBLE);
        File videoFile = new File(currentIdea.getVideoPath());
        if (!videoFile.exists() || videoFile.length() == 0) {
            showVideoMissing("⚠️ O arquivo deste vídeo não foi encontrado no aparelho.");
            return;
        }

        activeVideoPath = videoFile.getAbsolutePath();
        containerDetailVideo.setVisibility(View.VISIBLE);
        btnToggleVideo.setVisibility(View.VISIBLE);
        txtVideoMissing.setVisibility(View.GONE);
        videoDetailPlayer.setVideoPath(activeVideoPath);
    }

    private void showVideoMissing(String message) {
        containerDetailVideo.setVisibility(View.GONE);
        btnToggleVideo.setVisibility(View.GONE);
        txtVideoMissing.setText(message);
        txtVideoMissing.setVisibility(View.VISIBLE);
        ViewCompat.setBackgroundTintList(
                txtVideoMissing,
                ColorStateList.valueOf(ContextCompat.getColor(this, R.color.badge_amber_bg))
        );
    }

    private void toggleVideoPlayback() {
        if (activeVideoPath == null) {
            return;
        }
        if (videoDetailPlayer.isPlaying()) {
            videoDetailPlayer.pause();
            btnToggleVideo.setText("▶ Reproduzir vídeo");
        } else {
            if (!videoPrepared) {
                videoDetailPlayer.setVideoPath(activeVideoPath);
            }
            videoDetailPlayer.start();
            btnToggleVideo.setText("⏸ Pausar vídeo");
        }
    }

    private Bitmap decodePhotoWithOrientation(String path, int reqWidth, int reqHeight) {
        try {
            BitmapFactory.Options options = new BitmapFactory.Options();
            options.inJustDecodeBounds = true;
            BitmapFactory.decodeFile(path, options);
            if (options.outWidth <= 0 || options.outHeight <= 0) {
                return null;
            }

            int inSampleSize = 1;
            while ((options.outHeight / inSampleSize) > reqHeight
                    || (options.outWidth / inSampleSize) > reqWidth) {
                inSampleSize *= 2;
            }

            options.inJustDecodeBounds = false;
            options.inSampleSize = inSampleSize;
            Bitmap bitmap = BitmapFactory.decodeFile(path, options);
            if (bitmap == null) {
                return null;
            }

            ExifInterface exif = new ExifInterface(path);
            int orientation = exif.getAttributeInt(
                    ExifInterface.TAG_ORIENTATION,
                    ExifInterface.ORIENTATION_NORMAL
            );
            int degrees = 0;
            if (orientation == ExifInterface.ORIENTATION_ROTATE_90) {
                degrees = 90;
            } else if (orientation == ExifInterface.ORIENTATION_ROTATE_180) {
                degrees = 180;
            } else if (orientation == ExifInterface.ORIENTATION_ROTATE_270) {
                degrees = 270;
            }

            if (degrees != 0) {
                Matrix matrix = new Matrix();
                matrix.postRotate(degrees);
                Bitmap rotated = Bitmap.createBitmap(
                        bitmap, 0, 0, bitmap.getWidth(), bitmap.getHeight(), matrix, true
                );
                if (rotated != bitmap) {
                    bitmap.recycle();
                }
                return rotated;
            }
            return bitmap;
        } catch (IOException | OutOfMemoryError e) {
            return null;
        }
    }

    private void openEdit() {
        if (currentIdea == null || !currentIdea.isEditable()) {
            Toast.makeText(this, R.string.msg_completed_locked, Toast.LENGTH_SHORT).show();
            return;
        }
        Intent intent = new Intent(this, IdeaFormActivity.class);
        intent.putExtra(IdeaFormActivity.EXTRA_IDEA_ID, currentIdea.getId());
        startActivity(intent);
    }

    private void confirmArchive() {
        if (currentIdea == null) {
            return;
        }
        new AlertDialog.Builder(this)
                .setTitle(R.string.dialog_archive_title)
                .setMessage(R.string.dialog_archive_msg)
                .setNegativeButton(R.string.btn_cancel, null)
                .setPositiveButton(R.string.action_confirm, (dialog, which) -> {
                    OperationResult<Boolean> res = ideaDao.archive(currentIdea.getId());
                    if (res.isSuccess()) {
                        Toast.makeText(this, R.string.msg_archived_ok, Toast.LENGTH_SHORT).show();
                        loadIdea();
                    } else {
                        Toast.makeText(this, res.getUserMessage(), Toast.LENGTH_LONG).show();
                    }
                })
                .show();
    }

    private void confirmDelete() {
        if (currentIdea == null) {
            return;
        }
        new AlertDialog.Builder(this)
                .setTitle(R.string.dialog_delete_title)
                .setMessage(R.string.dialog_delete_msg)
                .setNegativeButton(R.string.btn_cancel, null)
                .setPositiveButton(R.string.action_confirm, (dialog, which) -> {
                    OperationResult<Boolean> res = ideaDao.delete(currentIdea.getId());
                    if (res.isSuccess()) {
                        Toast.makeText(this, R.string.msg_deleted_ok, Toast.LENGTH_SHORT).show();
                        finish();
                    } else {
                        Toast.makeText(this, res.getUserMessage(), Toast.LENGTH_LONG).show();
                    }
                })
                .show();
    }
}