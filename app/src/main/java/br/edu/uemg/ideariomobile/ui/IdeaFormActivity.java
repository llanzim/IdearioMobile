package br.edu.uemg.ideariomobile.ui;

import android.Manifest;
import android.annotation.SuppressLint;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.Bitmap;
import android.location.Location;
import android.location.LocationListener;
import android.location.LocationManager;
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
import br.edu.uemg.ideariomobile.utils.GeocodingHelper;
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
    private static final String STATE_HAS_LOCATION = "state_has_location";
    private static final String STATE_LATITUDE = "state_latitude";
    private static final String STATE_LONGITUDE = "state_longitude";
    private static final String STATE_LOCATION_NAME = "state_location_name";
    private static final String STATE_PENDING_PHOTO_PATH = "state_pending_photo_path";
    private static final String STATE_PENDING_VIDEO_PATH = "state_pending_video_path";
    private static final String STATE_PENDING_CAMERA_ACTION = "state_pending_camera_action";

    private static final int ACTION_NONE = 0;
    private static final int ACTION_PHOTO = 1;
    private static final int ACTION_VIDEO = 2;
    private static final long GPS_TIMEOUT_MS = 6000L;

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

    private MaterialButton btnCaptureLocation;
    private LinearLayout containerLocationPreview;
    private TextView txtFormLocationInfo;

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

    private Double currentLatitude = null;
    private Double currentLongitude = null;
    private String currentLocationName = null;

    private boolean savedSuccessfully = false;

    private String pendingPhotoPath = null;
    private String pendingVideoPath = null;
    private int pendingCameraAction = ACTION_NONE;

    private final AudioHelper audioHelper = new AudioHelper();
    private final Handler mainHandler = new Handler(Looper.getMainLooper());
    private long recordingStartMs = 0L;

    private LocationManager locationManager;
    private boolean requestingLocation = false;

    private final Runnable timerRunnable = new Runnable() {
        @Override
        public void run() {
            if (audioHelper.isRecording()) {
                long elapsed = SystemClock.elapsedRealtime() - recordingStartMs;
                txtRecordingTimer.setText("🔴 Gravando… " + AudioHelper.formatDuration(elapsed));
                mainHandler.postDelayed(this, 500);
            }
        }
    };

    private final LocationListener locationListener = new LocationListener() {
        @Override
        public void onLocationChanged(@NonNull Location location) {
            stopLocationUpdates();
            onLocationAcquired(location);
        }

        @Override
        public void onProviderDisabled(@NonNull String provider) { }

        @Override
        public void onProviderEnabled(@NonNull String provider) { }
    };

    private final Runnable gpsTimeoutRunnable = () -> {
        if (!requestingLocation) {
            return;
        }
        stopLocationUpdates();
        Location fallback = getBestLastKnownLocation();
        if (fallback != null) {
            onLocationAcquired(fallback);
        } else {
            Toast.makeText(
                    this,
                    "Não foi possível obter sinal de GPS agora. Tente próximo a uma janela ou ao ar livre.",
                    Toast.LENGTH_LONG
            ).show();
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

    private final ActivityResultLauncher<String[]> locationPermissionLauncher =
            registerForActivityResult(new ActivityResultContracts.RequestMultiplePermissions(), result -> {
                Boolean fine = result.get(Manifest.permission.ACCESS_FINE_LOCATION);
                Boolean coarse = result.get(Manifest.permission.ACCESS_COARSE_LOCATION);
                if (Boolean.TRUE.equals(fine) || Boolean.TRUE.equals(coarse)) {
                    startLocationCapture();
                } else {
                    Toast.makeText(
                            this,
                            "Permissão de localização negada. Você ainda pode preencher e salvar sua ideia sem GPS.",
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
        locationManager = (LocationManager) getSystemService(LOCATION_SERVICE);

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

        btnCaptureLocation = findViewById(R.id.btnCaptureLocation);
        containerLocationPreview = findViewById(R.id.containerLocationPreview);
        txtFormLocationInfo = findViewById(R.id.txtFormLocationInfo);

        MaterialButton btnTakePhoto = findViewById(R.id.btnTakePhoto);
        MaterialButton btnPickPhoto = findViewById(R.id.btnPickPhoto);
        MaterialButton btnRemovePhoto = findViewById(R.id.btnRemovePhoto);
        MaterialButton btnRecordVideo = findViewById(R.id.btnRecordVideo);
        MaterialButton btnPickVideo = findViewById(R.id.btnPickVideo);
        MaterialButton btnRemoveVideo = findViewById(R.id.btnRemoveVideo);
        MaterialButton btnRemoveAudio = findViewById(R.id.btnRemoveAudio);
        MaterialButton btnRemoveSketch = findViewById(R.id.btnRemoveSketch);
        MaterialButton btnRemoveLocation = findViewById(R.id.btnRemoveLocation);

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
            if (savedInstanceState.getBoolean(STATE_HAS_LOCATION, false)) {
                currentLatitude = savedInstanceState.getDouble(STATE_LATITUDE);
                currentLongitude = savedInstanceState.getDouble(STATE_LONGITUDE);
                currentLocationName = savedInstanceState.getString(STATE_LOCATION_NAME);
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

        btnCaptureLocation.setOnClickListener(v -> onCaptureLocationClicked());
        btnRemoveLocation.setOnClickListener(v -> {
            stopLocationUpdates();
            currentLatitude = null;
            currentLongitude = null;
            currentLocationName = null;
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
        boolean hasLoc = currentLatitude != null && currentLongitude != null;
        outState.putBoolean(STATE_HAS_LOCATION, hasLoc);
        if (hasLoc) {
            outState.putDouble(STATE_LATITUDE, currentLatitude);
            outState.putDouble(STATE_LONGITUDE, currentLongitude);
            outState.putString(STATE_LOCATION_NAME, currentLocationName);
        }
        outState.putString(STATE_PENDING_PHOTO_PATH, pendingPhotoPath);
        outState.putString(STATE_PENDING_VIDEO_PATH, pendingVideoPath);
        outState.putInt(STATE_PENDING_CAMERA_ACTION, pendingCameraAction);
    }

    @Override
    protected void onPause() {
        super.onPause();
        // RNF04 / CT-E7.06: libera o GPS sempre que a tela perde foco
        stopLocationUpdates();
    }

    @Override
    protected void onStop() {
        super.onStop();
        mainHandler.removeCallbacks(timerRunnable);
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
        mainHandler.removeCallbacks(timerRunnable);
        stopLocationUpdates();
        audioHelper.releaseAll();

        if (isFinishing() && !savedSuccessfully) {
            for (String path : sessionAudioPaths) {
                MediaFileHelper.deleteFileSafely(path);
            }
            for (String path : sessionSketchPaths) {
                MediaFileHelper.deleteFileSafely(path);
            }
        }
    }

    private boolean hasLocationPermission() {
        return ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION)
                == PackageManager.PERMISSION_GRANTED
                || ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_COARSE_LOCATION)
                == PackageManager.PERMISSION_GRANTED;
    }

    private void onCaptureLocationClicked() {
        if (hasLocationPermission()) {
            startLocationCapture();
        } else {
            locationPermissionLauncher.launch(new String[]{
                    Manifest.permission.ACCESS_FINE_LOCATION,
                    Manifest.permission.ACCESS_COARSE_LOCATION
            });
        }
    }

    @SuppressLint("MissingPermission")
    private void startLocationCapture() {
        if (locationManager == null || !hasLocationPermission()) {
            Toast.makeText(this, "Serviço de localização indisponível.", Toast.LENGTH_SHORT).show();
            return;
        }

        boolean gpsEnabled = false;
        boolean netEnabled = false;
        try {
            gpsEnabled = locationManager.isProviderEnabled(LocationManager.GPS_PROVIDER);
            netEnabled = locationManager.isProviderEnabled(LocationManager.NETWORK_PROVIDER);
        } catch (RuntimeException ignored) {
        }

        if (!gpsEnabled && !netEnabled) {
            Location cached = getBestLastKnownLocation();
            if (cached != null) {
                onLocationAcquired(cached);
                return;
            }
            Toast.makeText(this, "Ative a Localização (GPS) nas configurações do celular.", Toast.LENGTH_LONG).show();
            return;
        }

        stopLocationUpdates();
        requestingLocation = true;
        btnCaptureLocation.setEnabled(false);
        btnCaptureLocation.setText("📍 Buscando sinal de GPS…");

        try {
            if (gpsEnabled) {
                locationManager.requestLocationUpdates(
                        LocationManager.GPS_PROVIDER, 1000L, 0f, locationListener, Looper.getMainLooper()
                );
            }
            if (netEnabled) {
                locationManager.requestLocationUpdates(
                        LocationManager.NETWORK_PROVIDER, 1000L, 0f, locationListener, Looper.getMainLooper()
                );
            }
            mainHandler.postDelayed(gpsTimeoutRunnable, GPS_TIMEOUT_MS);
        } catch (RuntimeException e) {
            stopLocationUpdates();
            Toast.makeText(this, "Erro ao acessar o GPS do aparelho.", Toast.LENGTH_SHORT).show();
        }
    }

    private void stopLocationUpdates() {
        mainHandler.removeCallbacks(gpsTimeoutRunnable);
        if (locationManager != null && requestingLocation) {
            try {
                locationManager.removeUpdates(locationListener);
            } catch (RuntimeException ignored) {
            }
        }
        requestingLocation = false;
        if (btnCaptureLocation != null) {
            btnCaptureLocation.setEnabled(true);
            btnCaptureLocation.setText(currentLatitude != null
                    ? "📍 Atualizar localização (GPS)"
                    : "📍 Capturar localização (GPS)");
        }
    }

    @SuppressLint("MissingPermission")
    private Location getBestLastKnownLocation() {
        if (locationManager == null || !hasLocationPermission()) {
            return null;
        }
        String[] providers = {
                LocationManager.GPS_PROVIDER,
                LocationManager.NETWORK_PROVIDER,
                LocationManager.PASSIVE_PROVIDER
        };
        Location best = null;
        for (String provider : providers) {
            try {
                Location loc = locationManager.getLastKnownLocation(provider);
                if (loc != null && (best == null || loc.getTime() > best.getTime())) {
                    best = loc;
                }
            } catch (RuntimeException ignored) {
            }
        }
        return best;
    }

    private void onLocationAcquired(@NonNull Location location) {
        currentLatitude = location.getLatitude();
        currentLongitude = location.getLongitude();
        String coordsText = GeocodingHelper.formatCoordinates(currentLatitude, currentLongitude);
        currentLocationName = coordsText;
        updateMediaPreviews();
        txtFormLocationInfo.setText("📍 Buscando endereço…\n" + coordsText);

        GeocodingHelper.resolveLocationName(currentLatitude, currentLongitude, (locationName, resolvedOnline) -> {
            if (isFinishing() || isDestroyed()) {
                return;
            }
            // Só atualiza se o usuário não removeu a localização enquanto buscava
            if (currentLatitude != null && currentLongitude != null) {
                currentLocationName = locationName;
                updateMediaPreviews();
                if (resolvedOnline) {
                    Toast.makeText(this, "Localização capturada: " + locationName, Toast.LENGTH_SHORT).show();
                } else {
                    Toast.makeText(this, "Sem internet: coordenadas salvas em modo offline.", Toast.LENGTH_LONG).show();
                }
            }
        });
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
            mainHandler.post(timerRunnable);
        } else {
            Toast.makeText(this, "Não foi possível iniciar a gravação de voz.", Toast.LENGTH_SHORT).show();
        }
    }

    private void stopAudioRecording() {
        mainHandler.removeCallbacks(timerRunnable);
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

        if (currentLatitude != null && currentLongitude != null) {
            String coords = GeocodingHelper.formatCoordinates(currentLatitude, currentLongitude);
            String label = (currentLocationName != null && !currentLocationName.trim().isEmpty())
                    ? currentLocationName
                    : coords;
            if (label.equals(coords)) {
                txtFormLocationInfo.setText("📍 " + coords);
            } else {
                txtFormLocationInfo.setText("📍 " + label + "\n" + coords);
            }
            containerLocationPreview.setVisibility(View.VISIBLE);
            if (!requestingLocation) {
                btnCaptureLocation.setText("📍 Atualizar localização (GPS)");
            }
        } else {
            containerLocationPreview.setVisibility(View.GONE);
            if (!requestingLocation) {
                btnCaptureLocation.setText("📍 Capturar localização (GPS)");
            }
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
        currentLatitude = idea.getLatitude();
        currentLongitude = idea.getLongitude();
        currentLocationName = idea.getLocationName();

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
        stopLocationUpdates();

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
        target.setLatitude(currentLatitude);
        target.setLongitude(currentLongitude);
        target.setLocationName(currentLocationName);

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