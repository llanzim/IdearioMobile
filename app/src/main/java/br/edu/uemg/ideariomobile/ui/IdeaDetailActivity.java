package br.edu.uemg.ideariomobile.ui;

import android.Manifest;
import android.app.DatePickerDialog;
import android.app.TimePickerDialog;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.content.res.ColorStateList;
import android.graphics.Bitmap;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.View;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.MediaController;
import android.widget.SeekBar;
import android.widget.TextView;
import android.widget.Toast;
import android.widget.VideoView;

import androidx.activity.EdgeToEdge;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.card.MaterialCardView;

import java.io.File;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Locale;

import br.edu.uemg.ideariomobile.R;
import br.edu.uemg.ideariomobile.dao.IdeaDao;
import br.edu.uemg.ideariomobile.model.IdeaModel;
import br.edu.uemg.ideariomobile.model.OperationResult;
import br.edu.uemg.ideariomobile.utils.AudioHelper;
import br.edu.uemg.ideariomobile.utils.BadgeStyleHelper;
import br.edu.uemg.ideariomobile.utils.DateFormatHelper;
import br.edu.uemg.ideariomobile.utils.GeocodingHelper;
import br.edu.uemg.ideariomobile.utils.MediaFileHelper;
import br.edu.uemg.ideariomobile.utils.NotificationHelper;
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

    // Foto
    private MaterialCardView cardDetailPhoto;
    private ImageView imgDetailPhoto;
    private TextView txtPhotoMissing;

    // Vídeo
    private MaterialCardView cardDetailVideo;
    private FrameLayout containerDetailVideo;
    private VideoView videoDetailPlayer;
    private MaterialButton btnToggleVideo;
    private TextView txtVideoMissing;
    private boolean videoPrepared = false;
    private String activeVideoPath = null;

    // Nota de Voz
    private MaterialCardView cardDetailAudio;
    private LinearLayout containerDetailAudio;
    private SeekBar seekDetailAudio;
    private MaterialButton btnToggleAudio;
    private TextView txtAudioTime;
    private TextView txtAudioMissing;
    private String activeAudioPath = null;
    private long activeAudioDurationMs = 0L;

    // Rascunho Livre
    private MaterialCardView cardDetailSketch;
    private MaterialCardView cardDetailSketchSurface;
    private ImageView imgDetailSketch;
    private TextView txtSketchMissing;

    // Localização (GPS)
    private MaterialCardView cardDetailLocation;
    private TextView txtDetailLocationName;
    private TextView txtDetailLocationCoords;

    private final AudioHelper audioHelper = new AudioHelper();
    private final Handler audioProgressHandler = new Handler(Looper.getMainLooper());
    private final Runnable audioProgressRunnable = new Runnable() {
        @Override
        public void run() {
            if (audioHelper.isPlaying()) {
                int pos = audioHelper.getCurrentPosition();
                int dur = audioHelper.getDuration();
                if (dur > 0) {
                    seekDetailAudio.setMax(dur);
                    seekDetailAudio.setProgress(pos);
                    txtAudioTime.setText(AudioHelper.formatDuration(pos) + " / " + AudioHelper.formatDuration(dur));
                }
                audioProgressHandler.postDelayed(this, 250);
            }
        }
    };

    private final ActivityResultLauncher<String> notificationPermissionLauncher =
            registerForActivityResult(new ActivityResultContracts.RequestPermission(), granted -> {
                if (granted) {
                    openDateTimePickerForReminder();
                } else {
                    Toast.makeText(
                            this,
                            "Permissão de notificações negada. Ative nas configurações para receber lembretes.",
                            Toast.LENGTH_LONG
                    ).show();
                }
            });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        ThemeHelper.applySavedTheme(this);
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_idea_detail);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.detailRoot), (v, insets) -> {
            Insets bars = insets.getInsets(WindowInsetsCompat.Type.systemBars() | WindowInsetsCompat.Type.displayCutout());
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

        cardDetailAudio = findViewById(R.id.cardDetailAudio);
        containerDetailAudio = findViewById(R.id.containerDetailAudio);
        seekDetailAudio = findViewById(R.id.seekDetailAudio);
        btnToggleAudio = findViewById(R.id.btnToggleAudio);
        txtAudioTime = findViewById(R.id.txtAudioTime);
        txtAudioMissing = findViewById(R.id.txtAudioMissing);

        cardDetailSketch = findViewById(R.id.cardDetailSketch);
        cardDetailSketchSurface = findViewById(R.id.cardDetailSketchSurface);
        imgDetailSketch = findViewById(R.id.imgDetailSketch);
        txtSketchMissing = findViewById(R.id.txtSketchMissing);

        cardDetailLocation = findViewById(R.id.cardDetailLocation);
        txtDetailLocationName = findViewById(R.id.txtDetailLocationName);
        txtDetailLocationCoords = findViewById(R.id.txtDetailLocationCoords);

        MaterialButton btnViewOnMap = findViewById(R.id.btnViewOnMap);
        MaterialButton btnRemind = findViewById(R.id.btnRemindDetail);
        MaterialButton btnBack = findViewById(R.id.btnBackDetail);
        MaterialButton btnDelete = findViewById(R.id.btnDeleteDetail);

        MediaController controller = new MediaController(this);
        controller.setAnchorView(videoDetailPlayer);
        videoDetailPlayer.setMediaController(controller);

        videoDetailPlayer.setOnPreparedListener(mp -> {
            videoPrepared = true;
            videoDetailPlayer.seekTo(1);
        });

        videoDetailPlayer.setOnCompletionListener(mp ->
                btnToggleVideo.setText("▶ Reproduzir vídeo")
        );

        videoDetailPlayer.setOnErrorListener((mp, what, extra) -> {
            videoPrepared = false;
            showVideoMissing("⚠️ Não foi possível reproduzir este vídeo.");
            return true;
        });

        seekDetailAudio.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                if (fromUser && activeAudioPath != null) {
                    audioHelper.seekTo(progress);
                    int dur = audioHelper.getDuration();
                    long total = dur > 0 ? dur : activeAudioDurationMs;
                    txtAudioTime.setText(AudioHelper.formatDuration(progress) + " / " + AudioHelper.formatDuration(total));
                }
            }

            @Override
            public void onStartTrackingTouch(SeekBar seekBar) { }

            @Override
            public void onStopTrackingTouch(SeekBar seekBar) { }
        });

        btnBack.setOnClickListener(v -> finish());
        btnEdit.setOnClickListener(v -> openEdit());
        btnArchive.setOnClickListener(v -> confirmArchive());
        btnDelete.setOnClickListener(v -> confirmDelete());
        btnToggleVideo.setOnClickListener(v -> toggleVideoPlayback());
        btnToggleAudio.setOnClickListener(v -> toggleAudioPlayback());
        btnViewOnMap.setOnClickListener(v -> openOnMap());
        btnRemind.setOnClickListener(v -> onRemindClicked());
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
        if (audioHelper.isPlaying()) {
            audioHelper.pausePlayback();
            audioProgressHandler.removeCallbacks(audioProgressRunnable);
            btnToggleAudio.setText("▶ Ouvir");
        }
    }

    @Override
    protected void onStop() {
        super.onStop();
        if (videoDetailPlayer != null) {
            videoDetailPlayer.stopPlayback();
            videoPrepared = false;
        }
        audioProgressHandler.removeCallbacks(audioProgressRunnable);
        audioHelper.stopPlayback();
        btnToggleAudio.setText("▶ Ouvir");
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        audioProgressHandler.removeCallbacks(audioProgressRunnable);
        audioHelper.releaseAll();
    }

    private void onRemindClicked() {
        if (currentIdea == null) {
            return;
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS)
                    != PackageManager.PERMISSION_GRANTED) {
                notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS);
                return;
            }
        }
        openDateTimePickerForReminder();
    }

    private void openDateTimePickerForReminder() {
        if (currentIdea == null) {
            return;
        }
        Calendar now = Calendar.getInstance();
        DatePickerDialog dateDialog = new DatePickerDialog(
                this,
                (view, year, month, dayOfMonth) -> {
                    Calendar suggested = Calendar.getInstance();
                    suggested.add(Calendar.MINUTE, 1);

                    TimePickerDialog timeDialog = new TimePickerDialog(
                            this,
                            (timeView, hourOfDay, minute) -> {
                                Calendar target = Calendar.getInstance();
                                target.set(year, month, dayOfMonth, hourOfDay, minute, 0);
                                target.set(Calendar.MILLISECOND, 0);

                                if (target.getTimeInMillis() <= System.currentTimeMillis()) {
                                    Toast.makeText(
                                            this,
                                            "Escolha uma data e hora no futuro.",
                                            Toast.LENGTH_LONG
                                    ).show();
                                    return;
                                }

                                boolean scheduled = NotificationHelper.scheduleReminder(
                                        this, currentIdea, target.getTimeInMillis()
                                );
                                if (scheduled) {
                                    String formatted = new SimpleDateFormat(
                                            "dd/MM/yyyy 'às' HH:mm",
                                            new Locale("pt", "BR")
                                    ).format(target.getTime());
                                    Toast.makeText(
                                            this,
                                            "🔔 Lembrete agendado para " + formatted + "!",
                                            Toast.LENGTH_LONG
                                    ).show();
                                } else {
                                    Toast.makeText(
                                            this,
                                            "Não foi possível agendar o lembrete.",
                                            Toast.LENGTH_SHORT
                                    ).show();
                                }
                            },
                            suggested.get(Calendar.HOUR_OF_DAY),
                            suggested.get(Calendar.MINUTE),
                            true
                    );
                    timeDialog.show();
                },
                now.get(Calendar.YEAR),
                now.get(Calendar.MONTH),
                now.get(Calendar.DAY_OF_MONTH)
        );
        dateDialog.getDatePicker().setMinDate(System.currentTimeMillis() - 1000L);
        dateDialog.show();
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
        bindAudioSection();
        bindSketchSection();
        bindLocationSection();
    }

    private void bindPhotoSection() {
        if (!currentIdea.hasPhoto()) {
            cardDetailPhoto.setVisibility(View.GONE);
            imgDetailPhoto.setImageDrawable(null);
            return;
        }

        cardDetailPhoto.setVisibility(View.VISIBLE);
        if (!MediaFileHelper.isValidFile(currentIdea.getPhotoPath())) {
            showPhotoMissing("⚠️ O arquivo desta foto não foi encontrado no aparelho.");
            return;
        }

        Bitmap bitmap = MediaFileHelper.decodeSampledBitmap(currentIdea.getPhotoPath(), 1080, 1080);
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
        if (audioHelper.isPlaying()) {
            audioHelper.pausePlayback();
            audioProgressHandler.removeCallbacks(audioProgressRunnable);
            btnToggleAudio.setText("▶ Ouvir");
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

    private void bindAudioSection() {
        audioProgressHandler.removeCallbacks(audioProgressRunnable);
        audioHelper.stopPlayback();
        activeAudioPath = null;
        activeAudioDurationMs = 0L;
        btnToggleAudio.setText("▶ Ouvir");
        seekDetailAudio.setProgress(0);

        if (!currentIdea.hasAudio()) {
            cardDetailAudio.setVisibility(View.GONE);
            return;
        }

        cardDetailAudio.setVisibility(View.VISIBLE);
        if (!MediaFileHelper.isValidFile(currentIdea.getAudioPath())) {
            showAudioMissing("⚠️ O arquivo desta nota de voz não foi encontrado no aparelho.");
            return;
        }

        activeAudioPath = currentIdea.getAudioPath();
        activeAudioDurationMs = AudioHelper.getAudioDurationMillis(activeAudioPath);
        seekDetailAudio.setMax((int) Math.max(1000L, activeAudioDurationMs));
        seekDetailAudio.setProgress(0);
        txtAudioTime.setText("00:00 / " + AudioHelper.formatDuration(activeAudioDurationMs));

        containerDetailAudio.setVisibility(View.VISIBLE);
        txtAudioMissing.setVisibility(View.GONE);
    }

    private void showAudioMissing(String message) {
        containerDetailAudio.setVisibility(View.GONE);
        txtAudioMissing.setText(message);
        txtAudioMissing.setVisibility(View.VISIBLE);
        ViewCompat.setBackgroundTintList(
                txtAudioMissing,
                ColorStateList.valueOf(ContextCompat.getColor(this, R.color.badge_amber_bg))
        );
    }

    private void toggleAudioPlayback() {
        if (activeAudioPath == null) {
            return;
        }
        if (videoDetailPlayer != null && videoDetailPlayer.isPlaying()) {
            videoDetailPlayer.pause();
            btnToggleVideo.setText("▶ Reproduzir vídeo");
        }
        audioHelper.togglePlayback(activeAudioPath, new AudioHelper.PlaybackListener() {
            @Override
            public void onStarted() {
                btnToggleAudio.setText("⏸ Pausar");
                audioProgressHandler.post(audioProgressRunnable);
            }

            @Override
            public void onPaused() {
                btnToggleAudio.setText("▶ Ouvir");
                audioProgressHandler.removeCallbacks(audioProgressRunnable);
            }

            @Override
            public void onCompleted() {
                btnToggleAudio.setText("▶ Ouvir");
                audioProgressHandler.removeCallbacks(audioProgressRunnable);
                seekDetailAudio.setProgress(0);
                txtAudioTime.setText("00:00 / " + AudioHelper.formatDuration(activeAudioDurationMs));
            }

            @Override
            public void onError(String message) {
                btnToggleAudio.setText("▶ Ouvir");
                audioProgressHandler.removeCallbacks(audioProgressRunnable);
                showAudioMissing("⚠️ " + message);
            }
        });
    }

    private void bindSketchSection() {
        if (!currentIdea.hasSketch()) {
            cardDetailSketch.setVisibility(View.GONE);
            imgDetailSketch.setImageDrawable(null);
            return;
        }

        cardDetailSketch.setVisibility(View.VISIBLE);
        if (!MediaFileHelper.isValidFile(currentIdea.getSketchPath())) {
            showSketchMissing("⚠️ O arquivo deste rascunho não foi encontrado no aparelho.");
            return;
        }

        Bitmap bitmap = MediaFileHelper.decodeSampledBitmap(currentIdea.getSketchPath(), 1080, 1080);
        if (bitmap == null) {
            showSketchMissing("⚠️ Não foi possível carregar a imagem deste rascunho.");
            return;
        }

        imgDetailSketch.setImageBitmap(bitmap);
        cardDetailSketchSurface.setVisibility(View.VISIBLE);
        txtSketchMissing.setVisibility(View.GONE);
    }

    private void showSketchMissing(String message) {
        cardDetailSketchSurface.setVisibility(View.GONE);
        imgDetailSketch.setImageDrawable(null);
        txtSketchMissing.setText(message);
        txtSketchMissing.setVisibility(View.VISIBLE);
        ViewCompat.setBackgroundTintList(
                txtSketchMissing,
                ColorStateList.valueOf(ContextCompat.getColor(this, R.color.badge_amber_bg))
        );
    }

    private void bindLocationSection() {
        if (!currentIdea.hasLocation()) {
            cardDetailLocation.setVisibility(View.GONE);
            return;
        }
        cardDetailLocation.setVisibility(View.VISIBLE);
        final double lat = currentIdea.getLatitude();
        final double lng = currentIdea.getLongitude();
        final long targetId = currentIdea.getId();
        final String coords = GeocodingHelper.formatCoordinates(lat, lng);
        String name = currentIdea.getLocationName();

        if (name != null && !name.trim().isEmpty() && !name.equals(coords)) {
            txtDetailLocationName.setText(name);
            txtDetailLocationCoords.setText(coords);
            txtDetailLocationCoords.setVisibility(View.VISIBLE);
        } else {
            txtDetailLocationName.setText(coords);
            txtDetailLocationCoords.setVisibility(View.GONE);

            // Se foi capturada offline (só coordenadas), resolve e salva o nome automaticamente ao ficar online
            GeocodingHelper.resolveLocationName(lat, lng, (resolvedName, resolvedOnline) -> {
                if (isFinishing() || isDestroyed() || !resolvedOnline) {
                    return;
                }
                ideaDao.updateLocationName(targetId, resolvedName);
                if (currentIdea != null && currentIdea.getId() == targetId) {
                    currentIdea.setLocationName(resolvedName);
                    txtDetailLocationName.setText(resolvedName);
                    txtDetailLocationCoords.setText(coords);
                    txtDetailLocationCoords.setVisibility(View.VISIBLE);
                }
            });
        }
    }

    private void openOnMap() {
        if (currentIdea == null || !currentIdea.hasLocation()) {
            return;
        }
        Intent intent = new Intent(this, IdeaMapActivity.class);
        intent.putExtra(IdeaMapActivity.EXTRA_FOCUS_IDEA_ID, currentIdea.getId());
        startActivity(intent);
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
                    audioHelper.stopPlayback();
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