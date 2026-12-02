package com.example.buttoncloset;

import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.net.Uri;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.util.Log;
import android.view.View;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.FileProvider;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.Query;

import java.io.File;
import java.io.FileOutputStream;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class HistoryActivity extends AppCompatActivity implements OutfitAdapter.OnOutfitActionListener {

    private RecyclerView rvHistory;
    private TextView tvEmptyState;
    private EditText etSearchOutfit;
    private ProgressBar pbLoading;
    private OutfitAdapter adapter;
    private FirebaseFirestore db;
    private FirebaseAuth auth;
    private String currentUid;
    private final List<Outfit> allOutfits = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_history);
        getWindow().setBackgroundDrawable(new PartyBackground(getResources().getDisplayMetrics().density));

        auth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();

        FirebaseUser user = auth.getCurrentUser();
        if (user == null) {
            startActivity(new Intent(this, LoginActivity.class));
            finish();
            return;
        }
        currentUid = user.getUid();

        View root = findViewById(R.id.root);
        ViewCompat.setOnApplyWindowInsetsListener(root, (v, insets) -> {
            Insets bars = insets.getInsets(WindowInsetsCompat.Type.systemBars() | WindowInsetsCompat.Type.ime());
            v.setPadding(bars.left, bars.top, bars.right, 0);
            findViewById(R.id.scroll).setPadding(0, 0, 0, bars.bottom);
            return insets;
        });

        rvHistory = findViewById(R.id.rvHistory);
        tvEmptyState = findViewById(R.id.tvEmptyState);
        etSearchOutfit = findViewById(R.id.etSearchOutfit);
        pbLoading = findViewById(R.id.pbLoadingHistory);

        rvHistory.setLayoutManager(new LinearLayoutManager(this));
        adapter = new OutfitAdapter(this, this);
        rvHistory.setAdapter(adapter);

        findViewById(R.id.btnBack).setOnClickListener(v -> finish());
        findViewById(R.id.btnAddOutfit).setOnClickListener(v -> {
            Intent intent = new Intent(HistoryActivity.this, MainActivity.class);
            startActivity(intent);
        });

        etSearchOutfit.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) {}
            @Override public void afterTextChanged(Editable s) {
                filterOutfits(s.toString());
            }
        });

        loadOutfits();
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadOutfits();
    }

    private void loadOutfits() {
        pbLoading.setVisibility(View.VISIBLE);
        tvEmptyState.setVisibility(View.GONE);

        db.collection("users").document(currentUid).collection("outfits")
                .orderBy("createdAt", Query.Direction.DESCENDING)
                .get()
                .addOnCompleteListener(task -> {
                    pbLoading.setVisibility(View.GONE);
                    if (task.isSuccessful() && task.getResult() != null) {
                        allOutfits.clear();
                        for (DocumentSnapshot doc : task.getResult().getDocuments()) {
                            Outfit o = doc.toObject(Outfit.class);
                            if (o != null) {
                                o.setId(doc.getId());
                                allOutfits.add(o);
                            }
                        }
                        filterOutfits(etSearchOutfit.getText().toString());
                    } else {
                        String err = task.getException() != null ? task.getException().getMessage() : "Error loading outfits";
                        Toast.makeText(HistoryActivity.this, "Failed to load closet: " + err, Toast.LENGTH_SHORT).show();
                        tvEmptyState.setVisibility(View.VISIBLE);
                        tvEmptyState.setText("Your closet is empty! ✨\nClick '+ New' to design and save your first outfit.");
                    }
                });
    }

    private void filterOutfits(String query) {
        if (query == null || query.trim().isEmpty()) {
            adapter.setOutfits(allOutfits);
            if (allOutfits.isEmpty()) {
                tvEmptyState.setText("Your closet is empty! ✨\nClick '+ New' to design and save your first outfit.");
                tvEmptyState.setVisibility(View.VISIBLE);
            } else {
                tvEmptyState.setVisibility(View.GONE);
            }
            return;
        }

        String lower = query.trim().toLowerCase();
        List<Outfit> filtered = new ArrayList<>();
        for (Outfit o : allOutfits) {
            if (o.getName() != null && o.getName().toLowerCase().contains(lower)) {
                filtered.add(o);
            }
        }
        adapter.setOutfits(filtered);
        if (filtered.isEmpty()) {
            tvEmptyState.setText("No outfits found matching '" + query.trim() + "' 🔍");
            tvEmptyState.setVisibility(View.VISIBLE);
        } else {
            tvEmptyState.setVisibility(View.GONE);
        }
    }

    @Override
    public void onEdit(Outfit outfit) {
        Intent intent = new Intent(HistoryActivity.this, MainActivity.class);
        intent.putExtra("outfitId", outfit.getId());
        startActivity(intent);
    }

    @Override
    public void onDelete(Outfit outfit) {
        new AlertDialog.Builder(this)
                .setTitle("Delete Outfit 🗑️")
                .setMessage("Are you sure you want to delete '" + outfit.getName() + "' from your closet?")
                .setPositiveButton("Delete", (dialog, which) -> deleteOutfitFromFirestore(outfit))
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void deleteOutfitFromFirestore(Outfit outfit) {
        pbLoading.setVisibility(View.VISIBLE);
        db.collection("users").document(currentUid).collection("outfits")
                .document(outfit.getId())
                .delete()
                .addOnSuccessListener(aVoid -> {
                    pbLoading.setVisibility(View.GONE);
                    Toast.makeText(HistoryActivity.this, "Outfit deleted ✨", Toast.LENGTH_SHORT).show();
                    loadOutfits();
                })
                .addOnFailureListener(e -> {
                    pbLoading.setVisibility(View.GONE);
                    Toast.makeText(HistoryActivity.this, "Delete failed: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                });
    }

    @Override
    public void onShare(Outfit outfit) {
        List<String> accList = outfit.getAccessories();
        String accStr;
        if (accList == null || accList.isEmpty()) {
            accStr = "None";
        } else {
            StringBuilder sb = new StringBuilder();
            for (int i = 0; i < accList.size(); i++) {
                if (i > 0) sb.append(", ");
                sb.append(accList.get(i));
            }
            accStr = sb.toString();
        }

        String shareText = "✨ My Outfit from Button Closet ✨\n\n"
                + "Name: " + outfit.getName() + "\n"
                + "Theme: " + outfit.getTheme() + "\n"
                + "Hair: " + outfit.getHair() + " (" + outfit.getColor() + ")\n"
                + "Shoes: " + outfit.getShoe() + "\n"
                + "Accessories: " + accStr + "\n"
                + "Sparkle Level: " + outfit.getSparkleLevel() + "%\n\n"
                + "Designed with Button Closet! 💕";

        Uri imageUri = null;
        try {
            GirlView offscreenGirl = new GirlView(this);
            Set<String> accSet = (accList != null) ? new HashSet<>(accList) : new HashSet<>();
            float level = outfit.getSparkleLevel() / 100f;
            offscreenGirl.setState(true, outfit.getTheme(), outfit.getHair(), outfit.getColor(), outfit.getShoe(), accSet, level);

            int width = Math.round(240 * getResources().getDisplayMetrics().density);
            int height = Math.round(380 * getResources().getDisplayMetrics().density);
            offscreenGirl.measure(
                    View.MeasureSpec.makeMeasureSpec(width, View.MeasureSpec.EXACTLY),
                    View.MeasureSpec.makeMeasureSpec(height, View.MeasureSpec.EXACTLY)
            );
            offscreenGirl.layout(0, 0, width, height);

            Bitmap bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888);
            Canvas canvas = new Canvas(bitmap);
            offscreenGirl.draw(canvas);

            File cacheFolder = new File(getCacheDir(), "shared");
            cacheFolder.mkdirs();
            String safeId = (outfit.getId() != null) ? outfit.getId() : "item";
            File imageFile = new File(cacheFolder, "outfit_preview_" + safeId + ".png");
            FileOutputStream stream = new FileOutputStream(imageFile);
            bitmap.compress(Bitmap.CompressFormat.PNG, 100, stream);
            stream.close();

            imageUri = FileProvider.getUriForFile(this, getPackageName() + ".fileprovider", imageFile);
        } catch (Exception e) {
            Log.e("HistoryActivity", "Failed to generate offscreen preview image", e);
        }

        Intent shareIntent = new Intent(Intent.ACTION_SEND);
        shareIntent.putExtra(Intent.EXTRA_SUBJECT, "Check out my outfit: " + outfit.getName());
        shareIntent.putExtra(Intent.EXTRA_TEXT, shareText);

        if (imageUri != null) {
            shareIntent.setType("image/png");
            shareIntent.putExtra(Intent.EXTRA_STREAM, imageUri);
            shareIntent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
        } else {
            shareIntent.setType("text/plain");
        }

        startActivity(Intent.createChooser(shareIntent, "Share outfit via"));
    }
}
