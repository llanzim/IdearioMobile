package br.edu.uemg.ideariomobile.ui;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.Bitmap;
import android.net.Uri;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import android.provider.MediaStore;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.android.material.button.MaterialButton;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

import br.edu.uemg.ideariomobile.R;
import br.edu.uemg.ideariomobile.dao.CategoryDao;
import br.edu.uemg.ideariomobile.dao.IdeaDao;
import br.edu.uemg.ideariomobile.model.CategoryModel;
import br.edu.uemg.ideariomobile.model.IdeaModel;
import br.edu.uemg.ideariomobile.model.IdeaStatus;
import br.edu.uemg.ideariomobile.model.OperationResult;
import br.edu.uemg.ideariomobile.model.Priority;
import br.edu.uemg.ideariomobile.service.IdeaFilterService;
import br.edu.uemg.ideariomobile.utils.AudioHelper;
import br.edu.uemg.ideariomobile.utils.MediaFileHelper;
import br.edu.uemg.ideariomobile.utils.ThemeHelper;

public class IdeaFormActivity extends AppCompatActivity {

    public static final String EXTRA_IDEA_ID = "extra_idea_id";
    public static final String EXTRA_INSTANT_MODE = "extra_instant_mode";

    private static final String STATE_PHOTO_PATH = "state_photo_path";
    private static final String STATE_VIDEO_PATH = "state_video_path";
    private static final String STATE_AUDIO_PATH = "state_audio_path";
    private static final String STATE_INITIAL_AUDIO_PATH = "state_initial_audio_path";
    private static final String STATE_SESSION_AUDIO_PATHS = "state_session_audio_paths";
    private static final String STATE_SKETCH_PATH = "state_sketch_path";
    private static final String STATE_INITIAL_SKETCH_PATH = "state_initial_sketch_path";
    private static final String STATE_SESSION_SKETCH_PATHS = "state_session_sketch_paths";
    private static final String STATE_PENDING_PHOTO_PATH = "state_pending_photo_path";
    private static final String STATE_PENDING_VIDEO_PATH = "state_pending_video_path";
    private static final String STATE_PENDING_CAMERA_ACTION = "state_pending_camera_action";

    private static final int ACTION_NONE = 0;
    private static final int ACTION_PHOTO = 1;
    private static final int ACTION_VIDEO = 2;

    private EditText edtTitle;
    private EditText edtDescription;
    private Spinner spnCategory;
    private Spinner spnPriority;
    private Spinner spnStatus;
    private MaterialButton btnSaveIdea;

    private LinearLayout containerPhotoPreview;
    private ImageView imgFormPhotoPreview;
    private LinearLayout containerVideoPreview;
    private ImageView imgFormVideoThumb;
    private TextView txtFormVideoInfo;

    private MaterialButton btnRecordAudio;
    private TextView txtRecordingTimer;
    private LinearLayout containerAudioPreview;
    private MaterialButton btnPlayAudioForm;
    private TextView txtFormAudioInfo;

    private MaterialButton btnOpenSketch;
    private LinearLayout containerSketchPreview;
    private ImageView imgFormSketchPreview;

    private IdeaDao ideaDao;
    private CategoryDao categoryDao;
    private List<CategoryModel> categories = new ArrayList<>();
    private IdeaModel editingIdea = null;

    private String currentPhotoPath = null;
    private String currentVideoPath = null;
    private String currentAudioPath = null;
    private String initialAudioPath = null;
    private ArrayList<String> sessionAudioPaths = new ArrayList<>();

    private String currentSketchPath = null;
    private String initialSketchPath = null;
    private ArrayList<String> sessionSketchPaths = new ArrayList<>();

    private boolean savedSuccessfully = false;

    private String pendingPhotoPath = null;
    private String pendingVideoPath = null;
    private int pendingCameraAction = ACTION_NONE;

    private final AudioHelper audioHelper = new AudioHelper();
    private final Handler timerHandler = new Handler(Looper.getMainLooper());
    private long recordingStartMs = 0L;

    private final Runnable timerRunnable = new Runnable() {
        @Override
        public void run() {
            if (audioHelper.isRecording()) {
                long elapsed = SystemClock.elapsedRealtime() - recordingStartMs;
                txtRecordingTimer.setText("🔴 Gravando… " + AudioHelper.formatDuration(elapsed));
                timerHandler.postDelayed(this, 500);
            }
        }
    };

    private final ActivityResultLauncher<String> cameraPermissionLauncher =
            registerForActivityResult(new ActivityResultContracts.RequestPermission(), granted -> {
                if (granted) {
                    if (pendingCameraAction == ACTION_PHOTO) {
                        launchPhotoCamera();
                    } else if (pendingCameraAction == ACTION_VIDEO) {
                        launchVideoCamera();
                    }
                } else {
                    Toast.makeText(
                            this,
                            "Permissão de câmera negada. Você ainda pode preencher e salvar sua ideia normalmente.",
                            Toast.LENGTH_LONG
                    ).show();
                }
                pendingCameraAction = ACTION_NONE;
            });

    private final ActivityResultLauncher<String> audioPermissionLauncher =
            registerForActivityResult(new ActivityResultContracts.RequestPermission(), granted -> {
                if (granted) {
                    startAudioRecording();
                } else {
                    Toast.makeText(
                            this,
                            "Permissão de microfone negada. Você ainda pode preencher e salvar sua ideia normalmente.",
                            Toast.LENGTH_LONG
                    ).show();
                }
            });

    private final ActivityResultLauncher<Intent> takePhotoLauncher =
            registerForActivityResult(new ActivityResultContracts.StartActivityForResult(), result -> {
                if (result.getResultCode() == RESULT_OK && MediaFileHelper.isValidFile(pendingPhotoPath)) {
                    currentPhotoPath = pendingPhotoPath;
                    updateMediaPreviews();
                    Toast.makeText(this, "Foto anexada!", Toast.LENGTH_SHORT).show();
                } else {
                    MediaFileHelper.deleteIfEmpty(pendingPhotoPath);
                }
                pendingPhotoPath = null;
            });

    private final ActivityResultLauncher<Intent> recordVideoLauncher =
            registerForActivityResult(new ActivityResultContracts.StartActivityForResult(), result -> {
                if (result.getResultCode() == RESULT_OK && MediaFileHelper.isValidFile(pendingVideoPath)) {
                    currentVideoPath = pendingVideoPath;
                    updateMediaPreviews();
                    Toast.makeText(this, "Vídeo anexado!", Toast.LENGTH_SHORT).show();
                } else {
                    MediaFileHelper.deleteIfEmpty(pendingVideoPath);
                }
                pendingVideoPath = null;
            });

    private final ActivityResultLauncher<Intent> pickPhotoLauncher =
            registerForActivityResult(new ActivityResultContracts.StartActivityForResult(), result -> {
                if (result.getResultCode() == RESULT_OK && result.getData() != null) {
                    String path = result.getData().getStringExtra(MediaGalleryActivity.EXTRA_SELECTED_MEDIA_PATH);
                    if (MediaFileHelper.isValidFile(path)) {
                        currentPhotoPath = path;
                        updateMediaPreviews();
                    }
                }
            });

    private final ActivityResultLauncher<Intent> pickVideoLauncher =
            registerForActivityResult(new ActivityResultContracts.StartActivityForResult(), result -> {
                if (result.getResultCode() == RESULT_OK && result.getData() != null) {
                    String path = result.getData().getStringExtra(MediaGalleryActivity.EXTRA_SELECTED_MEDIA_PATH);
                    if (MediaFileHelper.isValidFile(path)) {
                        currentVideoPath = path;
                        updateMediaPreviews();
                    }
                }
            });

    private final ActivityResultLauncher<Intent> sketchLauncher =
            registerForActivityResult(new ActivityResultContracts.StartActivityForResult(), result -> {
                if (result.getResultCode() == RESULT_OK && result.getData() != null) {
                    String path = result.getData().getStringExtra(SketchActivity.EXTRA_SKETCH_PATH);
                    if (MediaFileHelper.isValidFile(path)) {
                        sessionSketchPaths.add(path);
                        currentSketchPath = path;
                        updateMediaPreviews();
                        Toast.makeText(this, "Rascunho anexado!", Toast.LENGTH_SHORT).show();
                    }
                }
            });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        ThemeHelper.applySavedTheme(this);
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_idea_form);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.formRoot), (v, insets) -> {
            Insets bars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(bars.left, bars.top, bars.right, bars.bottom);
            return insets;
        });

        ideaDao = new IdeaDao(this);
        categoryDao = new CategoryDao(this);

        TextView txtHeader = findViewById(R.id.txtFormHeader);
        TextView txtInstantBanner = findViewById(R.id.txtInstantBanner);
        MaterialButton btnCancel = findViewById(R.id.btnCancelForm);
        edtTitle = findViewById(R.id.edtTitle);
        edtDescription = findViewById(R.id.edtDescription);
        spnCategory = findViewById(R.id.spnCategory);
        spnPriority = findViewById(R.id.spnPriority);
        spnStatus = findViewById(R.id.spnStatus);
        btnSaveIdea = findViewById(R.id.btnSaveIdea);

        containerPhotoPreview = findViewById(R.id.containerPhotoPreview);
        imgFormPhotoPreview = findViewById(R.id.imgFormPhotoPreview);
        containerVideoPreview = findViewById(R.id.containerVideoPreview);
        imgFormVideoThumb = findViewById(R.id.imgFormVideoThumb);
        txtFormVideoInfo = findViewById(R.id.txtFormVideoInfo);

        btnRecordAudio = findViewById(R.id.btnRecordAudio);
        txtRecordingTimer = findViewById(R.id.txtRecordingTimer);
        containerAudioPreview = findViewById(R.id.containerAudioPreview);
        btnPlayAudioForm = findViewById(R.id.btnPlayAudioForm);
        txtFormAudioInfo = findViewById(R.id.txtFormAudioInfo);

        btnOpenSketch = findViewById(R.id.btnOpenSketch);
        containerSketchPreview = findViewById(R.id.containerSketchPreview);
        imgFormSketchPreview = findViewById(R.id.imgFormSketchPreview);

        MaterialButton btnTakePhoto = findViewById(R.id.btnTakePhoto);
        MaterialButton btnPickPhoto = findViewById(R.id.btnPickPhoto);
        MaterialButton btnRemovePhoto = findViewById(R.id.btnRemovePhoto);
        MaterialButton btnRecordVideo = findViewById(R.id.btnRecordVideo);
        MaterialButton btnPickVideo = findViewById(R.id.btnPickVideo);
        MaterialButton btnRemoveVideo = findViewById(R.id.btnRemoveVideo);
        MaterialButton btnRemoveAudio = findViewById(R.id.btnRemoveAudio);
        MaterialButton btnRemoveSketch = findViewById(R.id.btnRemoveSketch);

        setupSpinners();

        long ideaId = getIntent().getLongExtra(EXTRA_IDEA_ID, -1L);
        boolean instantMode = getIntent().getBooleanExtra(EXTRA_INSTANT_MODE, false);

        if (ideaId > 0) {
            editingIdea = ideaDao.findById(ideaId);
            if (editingIdea == null) {
                Toast.makeText(this, R.string.msg_not_found, Toast.LENGTH_SHORT).show();
                finish();
                return;
            }
            if (!editingIdea.isEditable()) {
                Toast.makeText(this, R.string.msg_completed_locked, Toast.LENGTH_LONG).show();
                finish();
                return;
            }
            txtHeader.setText(R.string.title_edit_idea);
            btnSaveIdea.setText(R.string.btn_update);
            if (savedInstanceState == null) {
                populateForm(editingIdea);
            }
        } else if (instantMode) {
            txtHeader.setText(R.string.title_instant_idea);
            txtInstantBanner.setVisibility(View.VISIBLE);
            if (savedInstanceState == null) {
                edtTitle.requestFocus();
            }
        }

        // Restaura anexos caso o usuário tenha girado a tela
        if (savedInstanceState != null) {
            currentPhotoPath = savedInstanceState.getString(STATE_PHOTO_PATH);
            currentVideoPath = savedInstanceState.getString(STATE_VIDEO_PATH);
            currentAudioPath = savedInstanceState.getString(STATE_AUDIO_PATH);
            initialAudioPath = savedInstanceState.getString(STATE_INITIAL_AUDIO_PATH);
            ArrayList<String> restoredAudios = savedInstanceState.getStringArrayList(STATE_SESSION_AUDIO_PATHS);
            if (restoredAudios != null) {
                sessionAudioPaths = restoredAudios;
            }
            currentSketchPath = savedInstanceState.getString(STATE_SKETCH_PATH);
            initialSketchPath = savedInstanceState.getString(STATE_INITIAL_SKETCH_PATH);
            ArrayList<String> restoredSketches = savedInstanceState.getStringArrayList(STATE_SESSION_SKETCH_PATHS);
            if (restoredSketches != null) {
                sessionSketchPaths = restoredSketches;
            }
            pendingPhotoPath = savedInstanceState.getString(STATE_PENDING_PHOTO_PATH);
            pendingVideoPath = savedInstanceState.getString(STATE_PENDING_VIDEO_PATH);
            pendingCameraAction = savedInstanceState.getInt(STATE_PENDING_CAMERA_ACTION, ACTION_NONE);
        }

        updateMediaPreviews();

        btnCancel.setOnClickListener(v -> finish());
        btnSaveIdea.setOnClickListener(v -> saveIdea());

        btnTakePhoto.setOnClickListener(v -> requestCameraAndRun(ACTION_PHOTO));
        btnRecordVideo.setOnClickListener(v -> requestCameraAndRun(ACTION_VIDEO));

        btnPickPhoto.setOnClickListener(v -> {
            Intent intent = new Intent(this, MediaGalleryActivity.class);
            intent.putExtra(MediaGalleryActivity.EXTRA_MEDIA_TYPE, MediaFileHelper.TYPE_PHOTO);
            pickPhotoLauncher.launch(intent);
        });

        btnPickVideo.setOnClickListener(v -> {
            Intent intent = new Intent(this, MediaGalleryActivity.class);
            intent.putExtra(MediaGalleryActivity.EXTRA_MEDIA_TYPE, MediaFileHelper.TYPE_VIDEO);
            pickVideoLauncher.launch(intent);
        });

        btnRemovePhoto.setOnClickListener(v -> {
            currentPhotoPath = null;
            updateMediaPreviews();
        });

        btnRemoveVideo.setOnClickListener(v -> {
            currentVideoPath = null;
            updateMediaPreviews();
        });

        btnRecordAudio.setOnClickListener(v -> onRecordAudioClicked());
        btnPlayAudioForm.setOnClickListener(v -> toggleFormAudioPlayback());
        btnRemoveAudio.setOnClickListener(v -> {
            audioHelper.stopPlayback();
            btnPlayAudioForm.setText("▶ Ouvir");
            currentAudioPath = null;
            updateMediaPreviews();
        });

        btnOpenSketch.setOnClickListener(v -> {
            Intent intent = new Intent(this, SketchActivity.class);
            if (MediaFileHelper.isValidFile(currentSketchPath)) {
                intent.putExtra(SketchActivity.EXTRA_CURRENT_SKETCH, currentSketchPath);
            }
            sketchLauncher.launch(intent);
        });

        btnRemoveSketch.setOnClickListener(v -> {
            currentSketchPath = null;
            updateMediaPreviews();
        });
    }

    @Override
    protected void onSaveInstanceState(@NonNull Bundle outState) {
        super.onSaveInstanceState(outState);
        outState.putString(STATE_PHOTO_PATH, currentPhotoPath);
        outState.putString(STATE_VIDEO_PATH, currentVideoPath);
        outState.putString(STATE_AUDIO_PATH, currentAudioPath);
        outState.putString(STATE_INITIAL_AUDIO_PATH, initialAudioPath);
        outState.putStringArrayList(STATE_SESSION_AUDIO_PATHS, sessionAudioPaths);
        outState.putString(STATE_SKETCH_PATH, currentSketchPath);
        outState.putString(STATE_INITIAL_SKETCH_PATH, initialSketchPath);
        outState.putStringArrayList(STATE_SESSION_SKETCH_PATHS, sessionSketchPaths);
        outState.putString(STATE_PENDING_PHOTO_PATH, pendingPhotoPath);
        outState.putString(STATE_PENDING_VIDEO_PATH, pendingVideoPath);
        outState.putInt(STATE_PENDING_CAMERA_ACTION, pendingCameraAction);
    }

    @Override
    protected void onStop() {
        super.onStop();
        timerHandler.removeCallbacks(timerRunnable);
        if (audioHelper.isRecording()) {
            audioHelper.cancelRecording();
            resetRecordingUi();
        }
        audioHelper.stopPlayback();
        btnPlayAudioForm.setText("▶ Ouvir");
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        timerHandler.removeCallbacks(timerRunnable);
        audioHelper.releaseAll();

        // Se o usuário fechou o formulário sem salvar (não por rotação), limpa áudios e rascunhos órfãos
        if (isFinishing() && !savedSuccessfully) {
            for (String path : sessionAudioPaths) {
                MediaFileHelper.deleteFileSafely(path);
            }
            for (String path : sessionSketchPaths) {
                MediaFileHelper.deleteFileSafely(path);
            }
        }
    }

    private void onRecordAudioClicked() {
        if (audioHelper.isRecording()) {
            stopAudioRecording();
            return;
        }
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.RECORD_AUDIO)
                == PackageManager.PERMISSION_GRANTED) {
            startAudioRecording();
        } else {
            audioPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO);
        }
    }

    private void startAudioRecording() {
        btnPlayAudioForm.setText("▶ Ouvir");
        if (audioHelper.startRecording(this)) {
            recordingStartMs = SystemClock.elapsedRealtime();
            btnRecordAudio.setText("⏹ Parar gravação");
            txtRecordingTimer.setText("🔴 Gravando… 00:00");
            txtRecordingTimer.setVisibility(View.VISIBLE);
            timerHandler.post(timerRunnable);
        } else {
            Toast.makeText(this, "Não foi possível iniciar a gravação de voz.", Toast.LENGTH_SHORT).show();
        }
    }

    private void stopAudioRecording() {
        timerHandler.removeCallbacks(timerRunnable);
        String savedPath = audioHelper.stopRecording();
        resetRecordingUi();
        if (savedPath != null) {
            sessionAudioPaths.add(savedPath);
            currentAudioPath = savedPath;
            updateMediaPreviews();
            Toast.makeText(this, "Nota de voz gravada!", Toast.LENGTH_SHORT).show();
        } else {
            Toast.makeText(this, "Gravação muito curta ou cancelada.", Toast.LENGTH_SHORT).show();
        }
    }

    private void resetRecordingUi() {
        btnRecordAudio.setText("🎙️ Gravar nota de voz");
        txtRecordingTimer.setVisibility(View.GONE);
    }

    private void toggleFormAudioPlayback() {
        if (!MediaFileHelper.isValidFile(currentAudioPath)) {
            Toast.makeText(this, "Arquivo de áudio não encontrado.", Toast.LENGTH_SHORT).show();
            return;
        }
        if (audioHelper.isRecording()) {
            stopAudioRecording();
        }
        audioHelper.togglePlayback(currentAudioPath, new AudioHelper.PlaybackListener() {
            @Override
            public void onStarted() {
                btnPlayAudioForm.setText("⏸ Pausar");
            }

            @Override
            public void onPaused() {
                btnPlayAudioForm.setText("▶ Ouvir");
            }

            @Override
            public void onCompleted() {
                btnPlayAudioForm.setText("▶ Ouvir");
            }

            @Override
            public void onError(String message) {
                btnPlayAudioForm.setText("▶ Ouvir");
                Toast.makeText(IdeaFormActivity.this, message, Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void requestCameraAndRun(int action) {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA)
                == PackageManager.PERMISSION_GRANTED) {
            if (action == ACTION_PHOTO) {
                launchPhotoCamera();
            } else if (action == ACTION_VIDEO) {
                launchVideoCamera();
            }
        } else {
            pendingCameraAction = action;
            cameraPermissionLauncher.launch(Manifest.permission.CAMERA);
        }
    }

    private void launchPhotoCamera() {
        Intent intent = new Intent(MediaStore.ACTION_IMAGE_CAPTURE);
        if (intent.resolveActivity(getPackageManager()) == null) {
            Toast.makeText(this, "Nenhum aplicativo de câmera disponível.", Toast.LENGTH_SHORT).show();
            return;
        }
        try {
            File photoFile = MediaFileHelper.createPhotoFile(this);
            pendingPhotoPath = photoFile.getAbsolutePath();
            Uri photoUri = MediaFileHelper.getUriForFile(this, photoFile);
            intent.putExtra(MediaStore.EXTRA_OUTPUT, photoUri);
            intent.addFlags(Intent.FLAG_GRANT_WRITE_URI_PERMISSION | Intent.FLAG_GRANT_READ_URI_PERMISSION);
            takePhotoLauncher.launch(intent);
        } catch (IOException | SecurityException e) {
            Toast.makeText(this, "Erro ao preparar arquivo de foto.", Toast.LENGTH_SHORT).show();
        }
    }

    private void launchVideoCamera() {
        Intent intent = new Intent(MediaStore.ACTION_VIDEO_CAPTURE);
        if (intent.resolveActivity(getPackageManager()) == null) {
            Toast.makeText(this, "Nenhum aplicativo de câmera disponível.", Toast.LENGTH_SHORT).show();
            return;
        }
        try {
            File videoFile = MediaFileHelper.createVideoFile(this);
            pendingVideoPath = videoFile.getAbsolutePath();
            Uri videoUri = MediaFileHelper.getUriForFile(this, videoFile);
            intent.putExtra(MediaStore.EXTRA_OUTPUT, videoUri);
            intent.putExtra(MediaStore.EXTRA_DURATION_LIMIT, 30);
            intent.addFlags(Intent.FLAG_GRANT_WRITE_URI_PERMISSION | Intent.FLAG_GRANT_READ_URI_PERMISSION);
            recordVideoLauncher.launch(intent);
        } catch (IOException | SecurityException e) {
            Toast.makeText(this, "Erro ao preparar arquivo de vídeo.", Toast.LENGTH_SHORT).show();
        }
    }

    private void updateMediaPreviews() {
        if (MediaFileHelper.isValidFile(currentPhotoPath)) {
            Bitmap bitmap = MediaFileHelper.decodeSampledBitmap(currentPhotoPath, 900, 900);
            if (bitmap != null) {
                imgFormPhotoPreview.setImageBitmap(bitmap);
                containerPhotoPreview.setVisibility(View.VISIBLE);
            } else {
                imgFormPhotoPreview.setImageDrawable(null);
                containerPhotoPreview.setVisibility(View.GONE);
            }
        } else {
            imgFormPhotoPreview.setImageDrawable(null);
            containerPhotoPreview.setVisibility(View.GONE);
        }

        if (MediaFileHelper.isValidFile(currentVideoPath)) {
            File videoFile = new File(currentVideoPath);
            Bitmap thumb = MediaFileHelper.decodeVideoThumbnail(currentVideoPath, 200);
            imgFormVideoThumb.setImageBitmap(thumb);
            txtFormVideoInfo.setText(videoFile.getName() + "\n"
                    + MediaFileHelper.formatFileSize(videoFile.length()));
            containerVideoPreview.setVisibility(View.VISIBLE);
        } else {
            imgFormVideoThumb.setImageDrawable(null);
            containerVideoPreview.setVisibility(View.GONE);
        }

        if (MediaFileHelper.isValidFile(currentAudioPath)) {
            File audioFile = new File(currentAudioPath);
            long durationMs = AudioHelper.getAudioDurationMillis(currentAudioPath);
            txtFormAudioInfo.setText("Nota de voz (" + AudioHelper.formatDuration(durationMs) + ")\n"
                    + MediaFileHelper.formatFileSize(audioFile.length()));
            containerAudioPreview.setVisibility(View.VISIBLE);
        } else {
            containerAudioPreview.setVisibility(View.GONE);
        }

        if (MediaFileHelper.isValidFile(currentSketchPath)) {
            Bitmap sketchBmp = MediaFileHelper.decodeSampledBitmap(currentSketchPath, 900, 900);
            if (sketchBmp != null) {
                imgFormSketchPreview.setImageBitmap(sketchBmp);
                containerSketchPreview.setVisibility(View.VISIBLE);
                btnOpenSketch.setText("🎨 Editar rascunho");
            } else {
                imgFormSketchPreview.setImageDrawable(null);
                containerSketchPreview.setVisibility(View.GONE);
                btnOpenSketch.setText("🎨 Desenhar rascunho");
            }
        } else {
            imgFormSketchPreview.setImageDrawable(null);
            containerSketchPreview.setVisibility(View.GONE);
            btnOpenSketch.setText("🎨 Desenhar rascunho");
        }
    }

    private void setupSpinners() {
        categories = categoryDao.findAll();
        ArrayAdapter<CategoryModel> catAdapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_spinner_item,
                categories
        );
        catAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spnCategory.setAdapter(catAdapter);

        ArrayAdapter<String> prioAdapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_spinner_item,
                Priority.getAllDisplayLabels()
        );
        prioAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spnPriority.setAdapter(prioAdapter);

        ArrayAdapter<String> statusAdapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_spinner_item,
                IdeaStatus.getAllDisplayLabels()
        );
        statusAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spnStatus.setAdapter(statusAdapter);
    }

    private void populateForm(IdeaModel idea) {
        edtTitle.setText(idea.getTitle());
        edtDescription.setText(idea.getDescription());
        currentPhotoPath = idea.getPhotoPath();
        currentVideoPath = idea.getVideoPath();
        currentAudioPath = idea.getAudioPath();
        initialAudioPath = idea.getAudioPath();
        currentSketchPath = idea.getSketchPath();
        initialSketchPath = idea.getSketchPath();

        for (int i = 0; i < categories.size(); i++) {
            if (categories.get(i).getId() == idea.getCategoryId()) {
                spnCategory.setSelection(i);
                break;
            }
        }

        String[] prioValues = Priority.getAllValues();
        for (int i = 0; i < prioValues.length; i++) {
            if (prioValues[i].equals(idea.getPriority())) {
                spnPriority.setSelection(i);
                break;
            }
        }

        String[] statusValues = IdeaStatus.getAllValues();
        for (int i = 0; i < statusValues.length; i++) {
            if (statusValues[i].equals(idea.getStatus())) {
                spnStatus.setSelection(i);
                break;
            }
        }
    }

    private void cleanupUnusedSessionMedia() {
        for (String path : sessionAudioPaths) {
            if (path != null && !path.equals(currentAudioPath)) {
                MediaFileHelper.deleteFileSafely(path);
            }
        }
        if (initialAudioPath != null && !initialAudioPath.equals(currentAudioPath)) {
            MediaFileHelper.deleteFileSafely(initialAudioPath);
        }
        for (String path : sessionSketchPaths) {
            if (path != null && !path.equals(currentSketchPath)) {
                MediaFileHelper.deleteFileSafely(path);
            }
        }
        if (initialSketchPath != null && !initialSketchPath.equals(currentSketchPath)) {
            MediaFileHelper.deleteFileSafely(initialSketchPath);
        }
    }

    private void saveIdea() {
        if (audioHelper.isRecording()) {
            stopAudioRecording();
        }
        audioHelper.stopPlayback();

        String title = edtTitle.getText().toString().trim();
        String description = edtDescription.getText().toString().trim();

        Long categoryId = null;
        if (!categories.isEmpty() && spnCategory.getSelectedItemPosition() >= 0) {
            categoryId = categories.get(spnCategory.getSelectedItemPosition()).getId();
        }

        String error = IdeaFilterService.validateInput(title, description, categoryId);
        if (error != null) {
            if (title.isEmpty() || title.length() > IdeaFilterService.MAX_TITLE_LENGTH) {
                edtTitle.setError(error);
                edtTitle.requestFocus();
            } else if (description.isEmpty()) {
                edtDescription.setError(error);
                edtDescription.requestFocus();
            } else {
                Toast.makeText(this, error, Toast.LENGTH_SHORT).show();
            }
            return;
        }

        btnSaveIdea.setEnabled(false);

        IdeaModel target = editingIdea != null ? editingIdea : new IdeaModel();
        target.setTitle(title);
        target.setDescription(description);
        target.setCategoryId(categoryId);
        target.setPriority(Priority.getAllValues()[spnPriority.getSelectedItemPosition()]);
        target.setStatus(IdeaStatus.getAllValues()[spnStatus.getSelectedItemPosition()]);
        target.setPhotoPath(currentPhotoPath);
        target.setVideoPath(currentVideoPath);
        target.setAudioPath(currentAudioPath);
        target.setSketchPath(currentSketchPath);

        if (editingIdea != null) {
            OperationResult<Boolean> res = ideaDao.update(target);
            if (res.isSuccess()) {
                savedSuccessfully = true;
                cleanupUnusedSessionMedia();
                Toast.makeText(this, R.string.msg_updated_ok, Toast.LENGTH_SHORT).show();
                finish();
            } else {
                btnSaveIdea.setEnabled(true);
                Toast.makeText(this, res.getUserMessage(), Toast.LENGTH_LONG).show();
            }
        } else {
            OperationResult<Long> res = ideaDao.insert(target);
            if (res.isSuccess()) {
                savedSuccessfully = true;
                cleanupUnusedSessionMedia();
                Toast.makeText(this, R.string.msg_saved_ok, Toast.LENGTH_SHORT).show();
                finish();
            } else {
                btnSaveIdea.setEnabled(true);
                Toast.makeText(this, res.getUserMessage(), Toast.LENGTH_LONG).show();
            }
        }
    }
}