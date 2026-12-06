package br.edu.uemg.ideariomobile.ui;

import android.content.Intent;
import android.os.Bundle;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.android.material.button.MaterialButton;

import org.osmdroid.api.IMapController;
import org.osmdroid.config.Configuration;
import org.osmdroid.tileprovider.tilesource.TileSourceFactory;
import org.osmdroid.util.GeoPoint;
import org.osmdroid.views.MapView;
import org.osmdroid.views.overlay.Marker;

import java.util.List;

import br.edu.uemg.ideariomobile.R;
import br.edu.uemg.ideariomobile.dao.IdeaDao;
import br.edu.uemg.ideariomobile.model.IdeaModel;
import br.edu.uemg.ideariomobile.utils.ThemeHelper;

public class IdeaMapActivity extends AppCompatActivity {

    public static final String EXTRA_FOCUS_IDEA_ID = "extra_focus_idea_id";

    // Coordenada padrão: Passos - MG (UEMG) caso ainda não existam ideias com GPS
    private static final double DEFAULT_LAT = -20.7189;
    private static final double DEFAULT_LNG = -46.6099;

    private MapView mapView;
    private TextView txtMapSummary;
    private IdeaDao ideaDao;
    private long focusIdeaId = -1L;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        ThemeHelper.applySavedTheme(this);
        super.onCreate(savedInstanceState);

        // Obrigatório no osmdroid antes de inflar o MapView
        Configuration.getInstance().setUserAgentValue(getPackageName());

        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_idea_map);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.mapRoot), (v, insets) -> {
            Insets bars = insets.getInsets(WindowInsetsCompat.Type.systemBars() | WindowInsetsCompat.Type.displayCutout());
            v.setPadding(bars.left, bars.top, bars.right, bars.bottom);
            return insets;
        });

        ideaDao = new IdeaDao(this);
        focusIdeaId = getIntent().getLongExtra(EXTRA_FOCUS_IDEA_ID, -1L);

        MaterialButton btnBack = findViewById(R.id.btnBackMap);
        txtMapSummary = findViewById(R.id.txtMapSummary);
        mapView = findViewById(R.id.mapViewIdeas);

        mapView.setTileSource(TileSourceFactory.MAPNIK);
        mapView.setMultiTouchControls(true);

        btnBack.setOnClickListener(v -> finish());
    }

    @Override
    protected void onResume() {
        super.onResume();
        mapView.onResume();
        loadMarkers();
    }

    @Override
    protected void onPause() {
        super.onPause();
        mapView.onPause();
    }

    private void loadMarkers() {
        mapView.getOverlays().clear();
        List<IdeaModel> geolocatedIdeas = ideaDao.findWithLocation();

        IMapController controller = mapView.getController();

        if (geolocatedIdeas.isEmpty()) {
            txtMapSummary.setText("Nenhuma ideia com GPS ainda. Cadastre ou edite uma ideia e capture a localização!");
            controller.setZoom(13.0);
            controller.setCenter(new GeoPoint(DEFAULT_LAT, DEFAULT_LNG));
            mapView.invalidate();
            return;
        }

        txtMapSummary.setText("📍 " + geolocatedIdeas.size()
                + " ideia(s) no mapa — toque em um marcador para abrir os detalhes");

        GeoPoint targetCenter = null;
        double targetZoom = 14.0;

        for (IdeaModel idea : geolocatedIdeas) {
            GeoPoint point = new GeoPoint(idea.getLatitude(), idea.getLongitude());

            Marker marker = new Marker(mapView);
            marker.setPosition(point);
            marker.setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_BOTTOM);
            marker.setTitle(idea.getTitle());
            if (idea.getLocationName() != null && !idea.getLocationName().trim().isEmpty()) {
                marker.setSnippet(idea.getLocationName());
            }

            final long targetIdeaId = idea.getId();
            marker.setOnMarkerClickListener((m, mv) -> {
                Intent intent = new Intent(IdeaMapActivity.this, IdeaDetailActivity.class);
                intent.putExtra(IdeaDetailActivity.EXTRA_IDEA_ID, targetIdeaId);
                startActivity(intent);
                return true;
            });

            mapView.getOverlays().add(marker);

            if (focusIdeaId > 0 && idea.getId() == focusIdeaId) {
                targetCenter = point;
                targetZoom = 16.5;
            } else if (targetCenter == null) {
                targetCenter = point;
            }
        }

        if (targetCenter != null) {
            controller.setZoom(targetZoom);
            controller.setCenter(targetCenter);
        }
        mapView.invalidate();
    }
}