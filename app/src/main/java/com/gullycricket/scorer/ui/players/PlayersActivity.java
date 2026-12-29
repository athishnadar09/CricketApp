package com.gullycricket.scorer.ui.players;

import android.app.AlertDialog;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.net.Uri;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.ImageView;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;
import com.gullycricket.scorer.R;
import com.gullycricket.scorer.data.backup.BackupManager;
import com.gullycricket.scorer.data.entity.PlayerEntity;
import com.gullycricket.scorer.data.repo.CricketRepository;
import com.gullycricket.scorer.databinding.ActivityPlayersBinding;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class PlayersActivity extends AppCompatActivity {

    public static final String[] BATTING_STYLES = {
            "Not specified",
            "Right-hand bat",
            "Left-hand bat"
    };

    public static final String[] BOWLING_STYLES = {
            "Not specified",
            "Right-arm fast",
            "Right-arm medium",
            "Right-arm spin",
            "Left-arm fast",
            "Left-arm spin"
    };

    private ActivityPlayersBinding binding;
    private CricketRepository repository;

    private final List<PlayerEntity> allPlayers = new ArrayList<>();
    private final List<PlayerEntity> filteredPlayers = new ArrayList<>();
    private PlayersAdapter adapter;

    private ImageView pendingPhotoPreview;
    private MaterialButton pendingRemovePhotoBtn;
    private String pendingPhotoPath = "";

    private ActivityResultLauncher<String> pickPhotoLauncher;
    private ActivityResultLauncher<String> exportBackupLauncher;
    private ActivityResultLauncher<String[]> importBackupLauncher;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityPlayersBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        repository = CricketRepository.getInstance(this);

        registerLaunchers();

        binding.btnBack.setOnClickListener(v -> finish());
        binding.btnAddPlayer.setOnClickListener(v -> showPlayerDialog(null));
        binding.btnExportBackup.setOnClickListener(v -> {
            String stamp = new SimpleDateFormat("yyyyMMdd_HHmm", Locale.US).format(new Date());
            exportBackupLauncher.launch("gully_cricket_backup_" + stamp + ".json");
        });
        binding.btnImportBackup.setOnClickListener(v ->
                importBackupLauncher.launch(new String[]{"application/json", "text/*", "*/*"}));

        binding.swShowArchived.setOnCheckedChangeListener((b, checked) -> applyFilter());
        binding.etSearch.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                applyFilter();
            }

            @Override
            public void afterTextChanged(Editable s) {}
        });

        adapter = new PlayersAdapter();
        binding.rvPlayers.setLayoutManager(new LinearLayoutManager(this));
        binding.rvPlayers.setAdapter(adapter);

        repository.getAllPlayersLive().observe(this, list -> {
            allPlayers.clear();
            if (list != null) {
                allPlayers.addAll(list);
            }
            applyFilter();
        });
    }

    private void registerLaunchers() {
        pickPhotoLauncher = registerForActivityResult(
                new ActivityResultContracts.GetContent(),
                uri -> {
                    if (uri == null) return;
                    repository.getIoExecutor().execute(() -> {
                        String savedPath = copyPhotoToInternalStorage(uri);
                        runOnUiThread(() -> {
                            if (savedPath != null) {
                                pendingPhotoPath = savedPath;
                                updatePhotoPreview(pendingPhotoPreview, pendingRemovePhotoBtn, savedPath);
                            } else {
                                Toast.makeText(this, "Could not load photo", Toast.LENGTH_SHORT).show();
                            }
                        });
                    });
                }
        );

        exportBackupLauncher = registerForActivityResult(
                new ActivityResultContracts.CreateDocument("application/json"),
                uri -> {
                    if (uri == null) return;
                    repository.getIoExecutor().execute(() -> {
                        try {
                            String json = BackupManager.exportToJson(this);
                            try (OutputStream os = getContentResolver().openOutputStream(uri)) {
                                if (os == null) throw new Exception("Unable to open destination file");
                                os.write(json.getBytes(StandardCharsets.UTF_8));
                            }
                            runOnUiThread(() -> Toast.makeText(this,
                                    "Backup exported successfully!", Toast.LENGTH_LONG).show());
                        } catch (Exception e) {
                            runOnUiThread(() -> Toast.makeText(this,
                                    "Export failed: " + e.getMessage(), Toast.LENGTH_LONG).show());
                        }
                    });
                }
        );

        importBackupLauncher = registerForActivityResult(
                new ActivityResultContracts.OpenDocument(),
                uri -> {
                    if (uri == null) return;
                    repository.getIoExecutor().execute(() -> {
                        try {
                            StringBuilder sb = new StringBuilder();
                            try (InputStream is = getContentResolver().openInputStream(uri)) {
                                if (is == null) throw new Exception("Unable to open backup file");
                                try (BufferedReader reader = new BufferedReader(
                                        new InputStreamReader(is, StandardCharsets.UTF_8))) {
                                    String line;
                                    while ((line = reader.readLine()) != null) {
                                        sb.append(line).append('\n');
                                    }
                                }
                            }
                            BackupManager.ImportResult res = BackupManager.importFromJson(this, sb.toString());
                            runOnUiThread(() -> new AlertDialog.Builder(this)
                                    .setTitle("Backup Imported")
                                    .setMessage(res.toSummary())
                                    .setPositiveButton("OK", null)
                                    .show());
                        } catch (Exception e) {
                            runOnUiThread(() -> Toast.makeText(this,
                                    "Import failed: " + e.getMessage(), Toast.LENGTH_LONG).show());
                        }
                    });
                }
        );
    }

    private String copyPhotoToInternalStorage(Uri uri) {
        try {
            File dir = new File(getFilesDir(), "player_photos");
            if (!dir.exists() && !dir.mkdirs()) {
                return null;
            }
            File outFile = new File(dir, "player_" + System.currentTimeMillis() + ".jpg");
            Bitmap decoded;
            try (InputStream is = getContentResolver().openInputStream(uri)) {
                if (is == null) return null;
                decoded = BitmapFactory.decodeStream(is);
            }
            if (decoded == null) return null;
            // Downscale for fast list rendering & compact storage
            int maxDim = 256;
            int w = decoded.getWidth();
            int h = decoded.getHeight();
            if (w > maxDim || h > maxDim) {
                float scale = Math.min((float) maxDim / w, (float) maxDim / h);
                decoded = Bitmap.createScaledBitmap(decoded, Math.max(1, (int) (w * scale)), Math.max(1, (int) (h * scale)), true);
            }
            try (FileOutputStream fos = new FileOutputStream(outFile)) {
                decoded.compress(Bitmap.CompressFormat.JPEG, 85, fos);
            }
            return outFile.getAbsolutePath();
        } catch (Exception e) {
            return null;
        }
    }

    private void updatePhotoPreview(ImageView iv, MaterialButton removeBtn, String path) {
        if (iv == null) return;
        if (path != null && !path.isEmpty() && new File(path).exists()) {
            Bitmap bm = BitmapFactory.decodeFile(path);
            if (bm != null) {
                iv.setImageBitmap(bm);
                if (removeBtn != null) removeBtn.setVisibility(View.VISIBLE);
                return;
            }
        }
        iv.setImageDrawable(null);
        if (removeBtn != null) removeBtn.setVisibility(View.GONE);
    }

    private void applyFilter() {
        boolean showArchived = binding.swShowArchived.isChecked();
        String query = binding.etSearch.getText() == null
                ? "" : binding.etSearch.getText().toString().trim().toLowerCase(Locale.ROOT);

        filteredPlayers.clear();
        for (PlayerEntity p : allPlayers) {
            if (!showArchived && p.isArchived) continue;
            if (!query.isEmpty()) {
                boolean nameMatch = p.name.toLowerCase(Locale.ROOT).contains(query);
                boolean nickMatch = p.nickname != null && p.nickname.toLowerCase(Locale.ROOT).contains(query);
                if (!nameMatch && !nickMatch) continue;
            }
            filteredPlayers.add(p);
        }

        binding.tvEmpty.setVisibility(filteredPlayers.isEmpty() ? View.VISIBLE : View.GONE);
        adapter.notifyDataSetChanged();
    }

    private void showPlayerDialog(PlayerEntity existing) {
        View view = LayoutInflater.from(this).inflate(R.layout.dialog_edit_player, null);

        ImageView ivPreview = view.findViewById(R.id.ivPreviewPhoto);
        MaterialButton btnPick = view.findViewById(R.id.btnPickPhoto);
        MaterialButton btnRemove = view.findViewById(R.id.btnRemovePhoto);
        TextInputEditText etName = view.findViewById(R.id.etName);
        TextInputEditText etNickname = view.findViewById(R.id.etNickname);
        Spinner spBat = view.findViewById(R.id.spBattingStyle);
        Spinner spBowl = view.findViewById(R.id.spBowlingStyle);

        spBat.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, BATTING_STYLES));
        spBowl.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, BOWLING_STYLES));

        pendingPhotoPreview = ivPreview;
        pendingRemovePhotoBtn = btnRemove;
        pendingPhotoPath = existing != null && existing.photoPath != null ? existing.photoPath : "";
        updatePhotoPreview(ivPreview, btnRemove, pendingPhotoPath);

        if (existing != null) {
            etName.setText(existing.name);
            etNickname.setText(existing.nickname != null ? existing.nickname : "");
            selectSpinnerValue(spBat, BATTING_STYLES, existing.battingStyle);
            selectSpinnerValue(spBowl, BOWLING_STYLES, existing.bowlingStyle);
        }

        btnPick.setOnClickListener(v -> pickPhotoLauncher.launch("image/*"));
        btnRemove.setOnClickListener(v -> {
            pendingPhotoPath = "";
            updatePhotoPreview(ivPreview, btnRemove, "");
        });

        AlertDialog dialog = new AlertDialog.Builder(this)
                .setTitle(existing == null ? "Add Player" : "Edit Player")
                .setView(view)
                .setPositiveButton("Save", null)
                .setNegativeButton("Cancel", null)
                .create();

        dialog.setOnShowListener(d -> dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(v -> {
            String name = etName.getText() == null ? "" : etName.getText().toString().trim();
            if (name.isEmpty()) {
                etName.setError("Name is required");
                return;
            }
            String nickname = etNickname.getText() == null ? "" : etNickname.getText().toString().trim();
            String batStyle = spBat.getSelectedItemPosition() == 0 ? "" : BATTING_STYLES[spBat.getSelectedItemPosition()];
            String bowlStyle = spBowl.getSelectedItemPosition() == 0 ? "" : BOWLING_STYLES[spBowl.getSelectedItemPosition()];
            String photoPath = pendingPhotoPath;

            repository.getIoExecutor().execute(() -> {
                PlayerEntity duplicate = repository.getPlayerDao().findByNameSync(name);
                if (duplicate != null && (existing == null || duplicate.id != existing.id)) {
                    runOnUiThread(() -> etName.setError("A player with this name already exists"));
                    return;
                }

                if (existing == null) {
                    PlayerEntity np = new PlayerEntity(name, System.currentTimeMillis());
                    np.nickname = nickname;
                    np.photoPath = photoPath;
                    np.battingStyle = batStyle;
                    np.bowlingStyle = bowlStyle;
                    repository.getPlayerDao().insert(np);
                } else {
                    existing.name = name;
                    existing.nickname = nickname;
                    existing.photoPath = photoPath;
                    existing.battingStyle = batStyle;
                    existing.bowlingStyle = bowlStyle;
                    repository.getPlayerDao().update(existing);
                }

                runOnUiThread(() -> {
                    pendingPhotoPreview = null;
                    pendingRemovePhotoBtn = null;
                    dialog.dismiss();
                    Toast.makeText(this, existing == null ? "Player saved!" : "Player updated!", Toast.LENGTH_SHORT).show();
                });
            });
        }));

        dialog.setOnDismissListener(d -> {
            pendingPhotoPreview = null;
            pendingRemovePhotoBtn = null;
        });

        dialog.show();
    }

    private static void selectSpinnerValue(Spinner spinner, String[] options, String value) {
        if (value == null || value.isEmpty()) {
            spinner.setSelection(0);
            return;
        }
        for (int i = 0; i < options.length; i++) {
            if (options[i].equalsIgnoreCase(value)) {
                spinner.setSelection(i);
                return;
            }
        }
        spinner.setSelection(0);
    }

    private class PlayersAdapter extends RecyclerView.Adapter<PlayersAdapter.VH> {
        @NonNull
        @Override
        public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_player_library, parent, false);
            return new VH(v);
        }

        @Override
        public void onBindViewHolder(@NonNull VH h, int position) {
            PlayerEntity p = filteredPlayers.get(position);
            h.tvName.setText(p.getDisplayName());
            h.tvArchivedBadge.setVisibility(p.isArchived ? View.VISIBLE : View.GONE);
            h.btnArchive.setText(p.isArchived ? "Restore" : "Archive");

            String initials = p.name.isEmpty() ? "?" : p.name.substring(0, 1).toUpperCase(Locale.ROOT);
            h.tvInitials.setText(initials);
            if (p.photoPath != null && !p.photoPath.isEmpty() && new File(p.photoPath).exists()) {
                Bitmap bm = BitmapFactory.decodeFile(p.photoPath);
                if (bm != null) {
                    h.ivPhoto.setImageBitmap(bm);
                    h.ivPhoto.setVisibility(View.VISIBLE);
                    h.tvInitials.setVisibility(View.GONE);
                } else {
                    h.ivPhoto.setVisibility(View.GONE);
                    h.tvInitials.setVisibility(View.VISIBLE);
                }
            } else {
                h.ivPhoto.setVisibility(View.GONE);
                h.tvInitials.setVisibility(View.VISIBLE);
            }

            List<String> styles = new ArrayList<>();
            if (p.battingStyle != null && !p.battingStyle.isEmpty()) styles.add(p.battingStyle);
            if (p.bowlingStyle != null && !p.bowlingStyle.isEmpty()) styles.add(p.bowlingStyle);
            if (styles.isEmpty()) {
                h.tvStyles.setVisibility(View.GONE);
            } else {
                h.tvStyles.setVisibility(View.VISIBLE);
                StringBuilder sb = new StringBuilder();
                for (int i = 0; i < styles.size(); i++) {
                    if (i > 0) sb.append(" • ");
                    sb.append(styles.get(i));
                }
                h.tvStyles.setText(sb.toString());
            }

            h.btnEdit.setOnClickListener(v -> showPlayerDialog(p));
            h.btnArchive.setOnClickListener(v -> {
                boolean nextArchived = !p.isArchived;
                repository.setPlayerArchived(p.id, nextArchived, () -> runOnUiThread(() ->
                        Toast.makeText(PlayersActivity.this,
                                nextArchived ? p.name + " archived (stats kept)" : p.name + " restored",
                                Toast.LENGTH_SHORT).show()));
            });
            h.btnDelete.setOnClickListener(v -> confirmDeletePlayer(p));
        }

        private void confirmDeletePlayer(PlayerEntity p) {
            AlertDialog.Builder builder = new AlertDialog.Builder(PlayersActivity.this)
                    .setTitle("Delete " + p.name + "?")
                    .setMessage("This permanently deletes " + p.name + " and removes them from match rosters. "
                            + "To keep their stats and scorecards, archive them instead.")
                    .setPositiveButton("Delete", (d, w) -> repository.getIoExecutor().execute(() -> {
                        if (p.photoPath != null && !p.photoPath.isEmpty()) {
                            File photo = new File(p.photoPath);
                            if (photo.exists()) {
                                //noinspection ResultOfMethodCallIgnored
                                photo.delete();
                            }
                        }
                        repository.getPlayerDao().delete(p);
                        runOnUiThread(() -> Toast.makeText(PlayersActivity.this,
                                p.name + " deleted", Toast.LENGTH_SHORT).show());
                    }))
                    .setNegativeButton("Cancel", null);

            if (!p.isArchived) {
                builder.setNeutralButton("Archive Instead", (d, w) ->
                        repository.setPlayerArchived(p.id, true, () -> runOnUiThread(() ->
                                Toast.makeText(PlayersActivity.this,
                                        p.name + " archived (stats kept)", Toast.LENGTH_SHORT).show())));
            }
            builder.show();
        }

        @Override
        public int getItemCount() {
            return filteredPlayers.size();
        }

        class VH extends RecyclerView.ViewHolder {
            ImageView ivPhoto;
            TextView tvInitials, tvName, tvStyles, tvArchivedBadge;
            MaterialButton btnEdit, btnArchive, btnDelete;

            VH(View v) {
                super(v);
                ivPhoto = v.findViewById(R.id.ivPhoto);
                tvInitials = v.findViewById(R.id.tvInitials);
                tvName = v.findViewById(R.id.tvName);
                tvStyles = v.findViewById(R.id.tvStyles);
                tvArchivedBadge = v.findViewById(R.id.tvArchivedBadge);
                btnEdit = v.findViewById(R.id.btnEdit);
                btnArchive = v.findViewById(R.id.btnArchive);
                btnDelete = v.findViewById(R.id.btnDelete);
            }
        }
    }
}
