package br.edu.uemg.ideariomobile.ui;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.Bitmap;
import android.net.Uri;
import android.os.Bundle;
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
import br.edu.uemg.ideariomobile.utils.MediaFileHelper;
import br.edu.uemg.ideariomobile.utils.ThemeHelper;

public class IdeaFormActivity extends AppCompatActivity {

    public static final String EXTRA_IDEA_ID = "extra_idea_id";
    public static final String EXTRA_INSTANT_MODE = "extra_instant_mode";

    private static final String STATE_PHOTO_PATH = "state_photo_path";
    private static final String STATE_VIDEO_PATH = "state_video_path";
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

    private IdeaDao ideaDao;
    private CategoryDao categoryDao;
    private List<CategoryModel> categories = new ArrayList<>();
    private IdeaModel editingIdea = null;

    private String currentPhotoPath = null;
    private String currentVideoPath = null;
    private String pendingPhotoPath = null;
    private String pendingVideoPath = null;
    private int pendingCameraAction = ACTION_NONE;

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

        MaterialButton btnTakePhoto = findViewById(R.id.btnTakePhoto);
        MaterialButton btnPickPhoto = findViewById(R.id.btnPickPhoto);
        MaterialButton btnRemovePhoto = findViewById(R.id.btnRemovePhoto);
        MaterialButton btnRecordVideo = findViewById(R.id.btnRecordVideo);
        MaterialButton btnPickVideo = findViewById(R.id.btnPickVideo);
        MaterialButton btnRemoveVideo = findViewById(R.id.btnRemoveVideo);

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

        // Restaura foto/vídeo selecionados caso o usuário tenha girado a tela
        if (savedInstanceState != null) {
            currentPhotoPath = savedInstanceState.getString(STATE_PHOTO_PATH);
            currentVideoPath = savedInstanceState.getString(STATE_VIDEO_PATH);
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
    }

    @Override
    protected void onSaveInstanceState(@NonNull Bundle outState) {
        super.onSaveInstanceState(outState);
        outState.putString(STATE_PHOTO_PATH, currentPhotoPath);
        outState.putString(STATE_VIDEO_PATH, currentVideoPath);
        outState.putString(STATE_PENDING_PHOTO_PATH, pendingPhotoPath);
        outState.putString(STATE_PENDING_VIDEO_PATH, pendingVideoPath);
        outState.putInt(STATE_PENDING_CAMERA_ACTION, pendingCameraAction);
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

    private void saveIdea() {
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

        if (editingIdea != null) {
            OperationResult<Boolean> res = ideaDao.update(target);
            if (res.isSuccess()) {
                Toast.makeText(this, R.string.msg_updated_ok, Toast.LENGTH_SHORT).show();
                finish();
            } else {
                btnSaveIdea.setEnabled(true);
                Toast.makeText(this, res.getUserMessage(), Toast.LENGTH_LONG).show();
            }
        } else {
            OperationResult<Long> res = ideaDao.insert(target);
            if (res.isSuccess()) {
                Toast.makeText(this, R.string.msg_saved_ok, Toast.LENGTH_SHORT).show();
                finish();
            } else {
                btnSaveIdea.setEnabled(true);
                Toast.makeText(this, res.getUserMessage(), Toast.LENGTH_LONG).show();
            }
        }
    }
}