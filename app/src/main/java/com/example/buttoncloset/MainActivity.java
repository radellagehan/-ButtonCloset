package com.example.buttoncloset;

import android.animation.Animator;
import android.animation.AnimatorListenerAdapter;
import android.animation.ObjectAnimator;
import android.animation.ValueAnimator;
import android.content.Context;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.net.Uri;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.util.Log;
import android.util.TypedValue;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.animation.AccelerateDecelerateInterpolator;
import android.view.animation.OvershootInterpolator;
import android.view.inputmethod.InputMethodManager;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.widget.RadioButton;
import android.widget.ScrollView;
import android.widget.SeekBar;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.core.content.FileProvider;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FirebaseFirestore;

import java.io.File;
import java.io.FileOutputStream;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Random;
import java.util.Set;

public class MainActivity extends AppCompatActivity {

    private static final String[] THEME_KEYS = {"picnic", "disco", "berry", "fairy", "emo", "sailor", "hoodie"};
    private static final String[] THEME_LABELS = {"Picnic Gingham", "Disco Sparkle", "Cozy Strawberry",
            "Fairy Garden", "Emo Midnight", "Sailor Cherry", "Pastel Hoodie"};

    private static final String[] TAP_LINES = {"Hehe, twirl!", "Is my bow straight?", "Party time!",
            "More sparkle, please!", "Button check!"};

    // Views
    private ScrollView scroll;
    private View stage;
    private EditText etName;
    private TextView hintName, hintTheme, seekOut, plate, say, tvGreeting, tvFormTitle;
    private Spinner spTheme;
    private SeekBar seek;
    private GirlView girl;
    private ArenaView arena;
    private FlowLayout chips;
    private SparkleView sparkles;
    private Button btnGo, btnShare, btnReset, btnHistory, btnLogout, btnClearForm;
    private ProgressBar pbLoading;

    // RadioButtons
    private RadioButton rbHairBuns, rbHairPigtails, rbHairBow, rbHairWavy, rbHairEmo;
    private RadioButton rbColorBrown, rbColorBlack, rbColorBlonde, rbColorPink, rbColorLilac, rbColorMint;
    private RadioButton rbShoeAuto, rbShoeSneaker, rbShoeMj, rbShoeBoots, rbShoePlat;

    // CheckBoxes
    private CheckBox cbCrown, cbHeart, cbBag, cbNecklace, cbCatEars, cbChoker, cbPack;

    // State & Firebase
    private boolean dressed = false;
    private final Random rnd = new Random();
    private Animator running;

    private FirebaseAuth auth;
    private FirebaseFirestore db;
    private String currentUid;
    private String editingOutfitId = null;
    private long editingCreatedAt = 0;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        auth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();

        FirebaseUser currentUser = auth.getCurrentUser();
        if (currentUser == null) {
            startActivity(new Intent(this, LoginActivity.class));
            finish();
            return;
        }
        currentUid = currentUser.getUid();

        setContentView(R.layout.activity_main);
        getWindow().setBackgroundDrawable(new PartyBackground(getResources().getDisplayMetrics().density));

        View root = findViewById(R.id.root);
        ViewCompat.setOnApplyWindowInsetsListener(root, (v, insets) -> {
            Insets bars = insets.getInsets(WindowInsetsCompat.Type.systemBars() | WindowInsetsCompat.Type.ime());
            v.setPadding(bars.left, bars.top, bars.right, 0);
            findViewById(R.id.scroll).setPadding(0, 0, 0, bars.bottom);
            return insets;
        });

        scroll = findViewById(R.id.scroll);
        stage = findViewById(R.id.stage);
        etName = findViewById(R.id.etName);
        hintName = findViewById(R.id.hintName);
        hintTheme = findViewById(R.id.hintTheme);
        seekOut = findViewById(R.id.seekOut);
        plate = findViewById(R.id.plate);
        say = findViewById(R.id.say);
        tvGreeting = findViewById(R.id.tvWelcomeGreeting);
        tvFormTitle = findViewById(R.id.tvFormTitle);

        spTheme = findViewById(R.id.spTheme);
        seek = findViewById(R.id.seek);
        girl = findViewById(R.id.girl);
        arena = findViewById(R.id.arena);
        chips = findViewById(R.id.chips);
        sparkles = findViewById(R.id.sparkles);
        btnGo = findViewById(R.id.btnGo);
        btnShare = findViewById(R.id.btnShare);
        btnReset = findViewById(R.id.btnReset);
        btnHistory = findViewById(R.id.btnHistory);
        btnLogout = findViewById(R.id.btnLogout);
        pbLoading = findViewById(R.id.pbLoadingMain);

        arena.setBubble(say);

        // Greeting name
        String intentUserName = getIntent().getStringExtra("userName");
        if (intentUserName == null || intentUserName.isEmpty()) {
            intentUserName = currentUser.getDisplayName() != null ? currentUser.getDisplayName() : "Fashionista";
        }
        tvGreeting.setText("Welcome, " + intentUserName + "! ✨");

        // Bind RadioButtons
        rbHairBuns = findViewById(R.id.rbHairBuns);
        rbHairPigtails = findViewById(R.id.rbHairPigtails);
        rbHairBow = findViewById(R.id.rbHairBow);
        rbHairWavy = findViewById(R.id.rbHairWavy);
        rbHairEmo = findViewById(R.id.rbHairEmo);

        rbColorBrown = findViewById(R.id.rbColorBrown);
        rbColorBlack = findViewById(R.id.rbColorBlack);
        rbColorBlonde = findViewById(R.id.rbColorBlonde);
        rbColorPink = findViewById(R.id.rbColorPink);
        rbColorLilac = findViewById(R.id.rbColorLilac);
        rbColorMint = findViewById(R.id.rbColorMint);

        rbShoeAuto = findViewById(R.id.rbShoeAuto);
        rbShoeSneaker = findViewById(R.id.rbShoeSneaker);
        rbShoeMj = findViewById(R.id.rbShoeMj);
        rbShoeBoots = findViewById(R.id.rbShoeBoots);
        rbShoePlat = findViewById(R.id.rbShoePlat);

        // Bind CheckBoxes
        cbCrown = findViewById(R.id.cbCrown);
        cbHeart = findViewById(R.id.cbHeart);
        cbBag = findViewById(R.id.cbBag);
        cbNecklace = findViewById(R.id.cbNecklace);
        cbCatEars = findViewById(R.id.cbCatEars);
        cbChoker = findViewById(R.id.cbChoker);
        cbPack = findViewById(R.id.cbPack);

        // Setup radio group unchecking logic
        setupRadioGroup(rbHairBuns, rbHairPigtails, rbHairBow, rbHairWavy, rbHairEmo);
        setupRadioGroup(rbColorBrown, rbColorBlack, rbColorBlonde, rbColorPink, rbColorLilac, rbColorMint);
        setupRadioGroup(rbShoeAuto, rbShoeSneaker, rbShoeMj, rbShoeBoots, rbShoePlat);

        // Setup CheckBox change listeners
        View.OnClickListener checkListener = v -> draw();
        cbCrown.setOnClickListener(checkListener);
        cbHeart.setOnClickListener(checkListener);
        cbBag.setOnClickListener(checkListener);
        cbNecklace.setOnClickListener(checkListener);
        cbCatEars.setOnClickListener(checkListener);
        cbChoker.setOnClickListener(checkListener);
        cbPack.setOnClickListener(checkListener);

        // Theme dropdown items
        List<String> themeItems = new ArrayList<>();
        themeItems.add("Pick an outfit theme…");
        for (String t : THEME_LABELS) themeItems.add(t);
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, themeItems);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spTheme.setAdapter(adapter);

        // Form listeners
        etName.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int a, int b, int c) { }
            @Override public void onTextChanged(CharSequence s, int a, int b, int c) { }
            @Override public void afterTextChanged(Editable s) { draw(); }
        });

        spTheme.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override public void onItemSelected(AdapterView<?> p, View v, int pos, long id) { draw(); }
            @Override public void onNothingSelected(AdapterView<?> p) { }
        });

        seek.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override public void onProgressChanged(SeekBar s, int v, boolean fromUser) { draw(); }
            @Override public void onStartTrackingTouch(SeekBar s) { }
            @Override public void onStopTrackingTouch(SeekBar s) { }
        });

        // Tap girl animation
        girl.setOnClickListener(v -> {
            twirl();
            int[] loc = new int[2];
            girl.getLocationOnScreen(loc);
            sparkles.burstRaw(loc[0] + girl.getWidth() / 2f, loc[1] + girl.getHeight() * .3f, 10, true);
            if (dressed) say.setText(TAP_LINES[rnd.nextInt(TAP_LINES.length)]);
        });

        // Buttons
        btnClearForm = findViewById(R.id.btnClearForm);
        if (btnClearForm != null) btnClearForm.setOnClickListener(v -> resetForm());

        btnGo.setOnClickListener(v -> saveOutfitToFirestore());
        btnShare.setOnClickListener(v -> shareOutfit());
        btnReset.setOnClickListener(v -> resetForm());

        btnHistory.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, HistoryActivity.class);
            startActivity(intent);
        });

        btnLogout.setOnClickListener(v -> {
            auth.signOut();
            Toast.makeText(MainActivity.this, "Logged out 👋", Toast.LENGTH_SHORT).show();
            Intent intent = new Intent(MainActivity.this, LoginActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
            finish();
        });

        // Check if editing an existing outfit passed from HistoryActivity
        String outfitIdExtra = getIntent().getStringExtra("outfitId");
        if (outfitIdExtra != null && !outfitIdExtra.isEmpty()) {
            loadOutfitFromFirestore(outfitIdExtra);
        } else {
            draw();
        }
    }

    private void setupRadioGroup(RadioButton... buttons) {
        for (RadioButton btn : buttons) {
            btn.setOnClickListener(v -> {
                for (RadioButton other : buttons) {
                    other.setChecked(other == btn);
                }
                draw();
            });
        }
    }

    @Override
    public boolean dispatchTouchEvent(MotionEvent ev) {
        if (ev.getActionMasked() == MotionEvent.ACTION_DOWN && sparkles != null) {
            sparkles.burstRaw(ev.getRawX(), ev.getRawY(), 7, false);
        }
        return super.dispatchTouchEvent(ev);
    }

    // ------------------------------------------------------------------ Get values from native controls
    private String getSelectedHairKey() {
        if (rbHairPigtails.isChecked()) return "pigtails";
        if (rbHairBow.isChecked()) return "bow";
        if (rbHairWavy.isChecked()) return "wavy";
        if (rbHairEmo.isChecked()) return "emo";
        return "buns";
    }

    private String getSelectedColorKey() {
        if (rbColorBlack.isChecked()) return "black";
        if (rbColorBlonde.isChecked()) return "blonde";
        if (rbColorPink.isChecked()) return "pink";
        if (rbColorLilac.isChecked()) return "lilac";
        if (rbColorMint.isChecked()) return "mint";
        return "brown";
    }

    private String getSelectedShoeKey() {
        if (rbShoeSneaker.isChecked()) return "sneaker";
        if (rbShoeMj.isChecked()) return "mj";
        if (rbShoeBoots.isChecked()) return "boots";
        if (rbShoePlat.isChecked()) return "plat";
        return "auto";
    }

    private List<String> getSelectedAccessories() {
        List<String> list = new ArrayList<>();
        if (cbCrown.isChecked()) list.add("crown");
        if (cbHeart.isChecked()) list.add("heart");
        if (cbBag.isChecked()) list.add("bag");
        if (cbNecklace.isChecked()) list.add("necklace");
        if (cbCatEars.isChecked()) list.add("catears");
        if (cbChoker.isChecked()) list.add("choker");
        if (cbPack.isChecked()) list.add("pack");
        return list;
    }

    // ------------------------------------------------------------------ Live Redraw
    private void draw() {
        int pos = spTheme.getSelectedItemPosition();
        String themeKey = pos > 0 ? THEME_KEYS[pos - 1] : "";
        String themeName = pos > 0 ? THEME_LABELS[pos - 1] : "";
        boolean d = dressed && !themeKey.isEmpty();

        String hairKey = getSelectedHairKey();
        String colorKey = getSelectedColorKey();
        String shoeKey = getSelectedShoeKey();
        List<String> acc = getSelectedAccessories();
        int lv = seek.getProgress();
        float l = lv / 100f;
        String nm = etName.getText().toString().trim();

        girl.setState(d, themeKey, hairKey, colorKey, shoeKey, new HashSet<>(acc), l);
        seekOut.setText(lv + " · " + levelText(lv));
        arena.setTwinkles(d ? Math.round(l * 44f) : 0);

        chips.removeAllViews();
        if (d) {
            plate.setText("After: " + (nm.isEmpty() ? "she" : nm) + " is party-ready!");
            say.setText((nm.isEmpty() ? "" : nm + ": ") + "Ta-da! Do I look cute?");

            addChip(themeName);
            addChip(getHairLabel(hairKey) + " · " + getColorLabel(colorKey) + " hair");
            addChip(getShoeLabel(shoeKey));
            if (acc.isEmpty()) {
                addChip("No extras");
            } else {
                StringBuilder sb = new StringBuilder();
                for (String k : acc) {
                    if (sb.length() > 0) sb.append(" + ");
                    sb.append(getAccLabel(k));
                }
                addChip(sb.toString());
            }
            addChip("Sparkle " + lv + "%");
        } else {
            plate.setText("Before: bed hair, plain tee, zero sparkle");
            say.setText(nm.isEmpty() ? "I have nothing to wear…" : nm + ": I have nothing to wear…");
        }
    }

    private String getHairLabel(String key) {
        if ("pigtails".equals(key)) return "Pigtails";
        if ("bow".equals(key)) return "Big bow";
        if ("wavy".equals(key)) return "Long & wavy";
        if ("emo".equals(key)) return "Emo swoop";
        return "Twin buns";
    }

    private String getColorLabel(String key) {
        if ("black".equals(key)) return "Midnight";
        if ("blonde".equals(key)) return "Honey";
        if ("pink".equals(key)) return "Bubblegum";
        if ("lilac".equals(key)) return "Lilac";
        if ("mint".equals(key)) return "Mint";
        return "Chestnut";
    }

    private String getShoeLabel(String key) {
        if ("sneaker".equals(key)) return "Chunky sneakers";
        if ("mj".equals(key)) return "Mary Janes";
        if ("boots".equals(key)) return "Combat boots";
        if ("plat".equals(key)) return "Platforms";
        return "Matching shoes";
    }

    private String getAccLabel(String key) {
        if ("crown".equals(key)) return "Star crown";
        if ("heart".equals(key)) return "Heart shades";
        if ("bag".equals(key)) return "Tote bag";
        if ("necklace".equals(key)) return "Button necklace";
        if ("catears".equals(key)) return "Cat ears";
        if ("choker".equals(key)) return "Choker";
        if ("pack".equals(key)) return "Backpack";
        return key;
    }

    private void addChip(String text) {
        TextView tv = new TextView(this);
        tv.setText(text);
        tv.setTextColor(ContextCompat.getColor(this, R.color.ink));
        tv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13);
        tv.setTypeface(null, android.graphics.Typeface.BOLD);
        tv.setBackgroundResource(R.drawable.bg_chip);
        tv.setPadding(dp(12), dp(3), dp(12), dp(3));
        chips.addView(tv, new ViewGroup.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT));
    }

    private static String levelText(int v) {
        if (v < 20) return "barely a twinkle";
        if (v < 45) return "soft shimmer";
        if (v < 70) return "sparkly";
        if (v < 90) return "glitter bomb";
        return "disco ball energy";
    }

    private int dp(int v) {
        return Math.round(v * getResources().getDisplayMetrics().density);
    }

    // ------------------------------------------------------------------ Save / Edit Outfit in Cloud Firestore
    private void saveOutfitToFirestore() {
        if (pbLoading.getVisibility() == View.VISIBLE) return;

        boolean ok = true;
        String name = etName.getText().toString().trim();
        if (name.length() < 2) {
            hint(hintName, "Give her outfit a name with 2+ letters.");
            ok = false;
        } else hint(hintName, null);

        if (spTheme.getSelectedItemPosition() <= 0) {
            hint(hintTheme, "Choose an outfit theme first.");
            ok = false;
        } else hint(hintTheme, null);

        if (!ok) return;

        dressed = true;
        draw();
        poof();

        int[] loc = new int[2];
        girl.getLocationOnScreen(loc);
        sparkles.burstRaw(loc[0] + girl.getWidth() / 2f, loc[1] + girl.getHeight() / 2f, 26, true);

        hideKeyboard();
        pbLoading.setVisibility(View.VISIBLE);
        btnGo.setEnabled(false);

        int pos = spTheme.getSelectedItemPosition();
        String themeKey = THEME_KEYS[pos - 1];
        String hairKey = getSelectedHairKey();
        String colorKey = getSelectedColorKey();
        String shoeKey = getSelectedShoeKey();
        List<String> accList = getSelectedAccessories();
        int sparkleLevel = seek.getProgress();
        long now = System.currentTimeMillis();

        boolean isEditing = (editingOutfitId != null && !editingOutfitId.isEmpty());
        String docId = isEditing
                ? editingOutfitId
                : db.collection("users").document(currentUid).collection("outfits").document().getId();

        long createdAt = (isEditing && editingCreatedAt > 0) ? editingCreatedAt : now;
        long updatedAt = now;

        Outfit outfit = new Outfit(docId, currentUid, name, themeKey, hairKey, colorKey, shoeKey, accList, sparkleLevel, createdAt, updatedAt);

        db.collection("users").document(currentUid).collection("outfits").document(docId)
                .set(outfit)
                .addOnSuccessListener(aVoid -> {
                    pbLoading.setVisibility(View.GONE);
                    btnGo.setEnabled(true);
                    editingOutfitId = docId;
                    editingCreatedAt = createdAt;
                    btnGo.setText("Update Outfit in Closet ✨");
                    tvFormTitle.setText("Edit Saved Outfit ✏️");
                    Toast.makeText(MainActivity.this, "Outfit saved to closet! ✨👗", Toast.LENGTH_SHORT).show();
                    scroll.post(() -> scroll.smoothScrollTo(0, Math.max(0, stage.getTop() - dp(16))));
                })
                .addOnFailureListener(e -> {
                    pbLoading.setVisibility(View.GONE);
                    btnGo.setEnabled(true);
                    Toast.makeText(MainActivity.this, "Failed to save: " + e.getMessage(), Toast.LENGTH_LONG).show();
                });
    }

    // ------------------------------------------------------------------ Load Outfit for Editing
    private void loadOutfitFromFirestore(String outfitId) {
        pbLoading.setVisibility(View.VISIBLE);
        db.collection("users").document(currentUid).collection("outfits").document(outfitId)
                .get()
                .addOnSuccessListener(documentSnapshot -> {
                    pbLoading.setVisibility(View.GONE);
                    if (documentSnapshot.exists()) {
                        Outfit o = documentSnapshot.toObject(Outfit.class);
                        if (o != null) {
                            editingOutfitId = outfitId;
                            editingCreatedAt = o.getCreatedAt();
                            tvFormTitle.setText("Edit Saved Outfit ✏️");
                            btnGo.setText("Update Outfit in Closet ✨");

                            etName.setText(o.getName());
                            for (int i = 0; i < THEME_KEYS.length; i++) {
                                if (THEME_KEYS[i].equals(o.getTheme())) {
                                    spTheme.setSelection(i + 1);
                                    break;
                                }
                            }

                            // Hair
                            rbHairBuns.setChecked("buns".equals(o.getHair()));
                            rbHairPigtails.setChecked("pigtails".equals(o.getHair()));
                            rbHairBow.setChecked("bow".equals(o.getHair()));
                            rbHairWavy.setChecked("wavy".equals(o.getHair()));
                            rbHairEmo.setChecked("emo".equals(o.getHair()));

                            // Color
                            rbColorBrown.setChecked("brown".equals(o.getColor()));
                            rbColorBlack.setChecked("black".equals(o.getColor()));
                            rbColorBlonde.setChecked("blonde".equals(o.getColor()));
                            rbColorPink.setChecked("pink".equals(o.getColor()));
                            rbColorLilac.setChecked("lilac".equals(o.getColor()));
                            rbColorMint.setChecked("mint".equals(o.getColor()));

                            // Shoe
                            rbShoeAuto.setChecked("auto".equals(o.getShoe()));
                            rbShoeSneaker.setChecked("sneaker".equals(o.getShoe()));
                            rbShoeMj.setChecked("mj".equals(o.getShoe()));
                            rbShoeBoots.setChecked("boots".equals(o.getShoe()));
                            rbShoePlat.setChecked("plat".equals(o.getShoe()));

                            // Accessories
                            List<String> accs = o.getAccessories();
                            if (accs == null) accs = new ArrayList<>();
                            cbCrown.setChecked(accs.contains("crown"));
                            cbHeart.setChecked(accs.contains("heart"));
                            cbBag.setChecked(accs.contains("bag"));
                            cbNecklace.setChecked(accs.contains("necklace"));
                            cbCatEars.setChecked(accs.contains("catears"));
                            cbChoker.setChecked(accs.contains("choker"));
                            cbPack.setChecked(accs.contains("pack"));

                            seek.setProgress(o.getSparkleLevel());

                            dressed = true;
                            draw();
                        }
                    }
                })
                .addOnFailureListener(e -> {
                    pbLoading.setVisibility(View.GONE);
                    Toast.makeText(MainActivity.this, "Failed to load outfit: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                });
    }

    // ------------------------------------------------------------------ Implicit Intent: Share Outfit
    private void shareOutfit() {
        String name = etName.getText().toString().trim();
        if (name.isEmpty()) name = "Sleepy Girl Outfit";
        int pos = spTheme.getSelectedItemPosition();
        String themeName = pos > 0 ? THEME_LABELS[pos - 1] : "Custom Style";

        List<String> accList = getSelectedAccessories();
        String accStr;
        if (accList.isEmpty()) {
            accStr = "None";
        } else {
            StringBuilder sb = new StringBuilder();
            for (int i = 0; i < accList.size(); i++) {
                if (i > 0) sb.append(", ");
                sb.append(getAccLabel(accList.get(i)));
            }
            accStr = sb.toString();
        }

        String shareText = "✨ Check out my outfit in Button Closet! ✨\n\n"
                + "Outfit Name: " + name + "\n"
                + "Theme: " + themeName + "\n"
                + "Hairstyle: " + getHairLabel(getSelectedHairKey()) + "\n"
                + "Hair Color: " + getColorLabel(getSelectedColorKey()) + "\n"
                + "Shoes: " + getShoeLabel(getSelectedShoeKey()) + "\n"
                + "Accessories: " + accStr + "\n"
                + "Sparkle Level: " + seek.getProgress() + "%\n\n"
                + "Designed with Button Closet app! 💕";

        Bitmap bitmap = null;
        try {
            if (girl.getWidth() > 0 && girl.getHeight() > 0) {
                bitmap = Bitmap.createBitmap(girl.getWidth(), girl.getHeight(), Bitmap.Config.ARGB_8888);
                Canvas canvas = new Canvas(bitmap);
                girl.draw(canvas);
            }
        } catch (Exception e) {
            Log.e("MainActivity", "Failed to capture preview bitmap", e);
        }

        Uri imageUri = null;
        if (bitmap != null) {
            try {
                File cacheFolder = new File(getCacheDir(), "shared");
                cacheFolder.mkdirs();
                File imageFile = new File(cacheFolder, "outfit_preview.png");
                FileOutputStream stream = new FileOutputStream(imageFile);
                bitmap.compress(Bitmap.CompressFormat.PNG, 100, stream);
                stream.close();

                imageUri = FileProvider.getUriForFile(this, getPackageName() + ".fileprovider", imageFile);
            } catch (Exception e) {
                Log.e("MainActivity", "Error saving preview bitmap to cache", e);
            }
        }

        Intent sendIntent = new Intent();
        sendIntent.setAction(Intent.ACTION_SEND);
        sendIntent.putExtra(Intent.EXTRA_TEXT, shareText);

        if (imageUri != null) {
            sendIntent.setType("image/png");
            sendIntent.putExtra(Intent.EXTRA_STREAM, imageUri);
            sendIntent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
        } else {
            sendIntent.setType("text/plain");
        }

        Intent shareIntent = Intent.createChooser(sendIntent, "Share your outfit via");
        startActivity(shareIntent);
    }

    private void resetForm() {
        dressed = false;
        editingOutfitId = null;
        editingCreatedAt = 0;
        tvFormTitle.setText("Design Your Outfit");
        btnGo.setText("Save Outfit to Closet ✨");

        etName.setText("");
        spTheme.setSelection(0);

        rbHairBuns.setChecked(true);
        rbHairPigtails.setChecked(false);
        rbHairBow.setChecked(false);
        rbHairWavy.setChecked(false);
        rbHairEmo.setChecked(false);

        rbColorBrown.setChecked(true);
        rbColorBlack.setChecked(false);
        rbColorBlonde.setChecked(false);
        rbColorPink.setChecked(false);
        rbColorLilac.setChecked(false);
        rbColorMint.setChecked(false);

        rbShoeAuto.setChecked(true);
        rbShoeSneaker.setChecked(false);
        rbShoeMj.setChecked(false);
        rbShoeBoots.setChecked(false);
        rbShoePlat.setChecked(false);

        cbCrown.setChecked(false);
        cbHeart.setChecked(false);
        cbBag.setChecked(false);
        cbNecklace.setChecked(false);
        cbCatEars.setChecked(false);
        cbChoker.setChecked(false);
        cbPack.setChecked(false);

        seek.setProgress(40);

        draw();
        poof();
    }

    private void hint(TextView t, String msg) {
        if (msg == null) {
            t.setText("");
            t.setTextColor(ContextCompat.getColor(this, R.color.hint));
        } else {
            t.setText(msg);
            t.setTextColor(ContextCompat.getColor(this, R.color.err));
        }
    }

    private void hideKeyboard() {
        InputMethodManager imm = (InputMethodManager) getSystemService(Context.INPUT_METHOD_SERVICE);
        if (imm != null && getCurrentFocus() != null) {
            imm.hideSoftInputFromWindow(getCurrentFocus().getWindowToken(), 0);
        }
    }

    // ------------------------------------------------------------------ Animations
    private void resetGirlTransform() {
        girl.setRotationY(0f);
        girl.setRotation(0f);
        girl.setScaleX(1f);
        girl.setScaleY(1f);
        girl.setAlpha(1f);
    }

    private void twirl() {
        if (running != null) running.cancel();
        resetGirlTransform();
        ObjectAnimator a = ObjectAnimator.ofFloat(girl, View.ROTATION_Y, 0f, 360f);
        a.setDuration(900);
        a.setInterpolator(new AccelerateDecelerateInterpolator());
        a.addListener(new AnimatorListenerAdapter() {
            @Override public void onAnimationEnd(Animator an) { girl.setRotationY(0f); }
        });
        running = a;
        a.start();
    }

    private void poof() {
        if (running != null) running.cancel();
        resetGirlTransform();
        ValueAnimator v = ValueAnimator.ofFloat(0f, 1f);
        v.setDuration(1000);
        v.setInterpolator(new OvershootInterpolator(2f));
        v.addUpdateListener(an -> {
            float t = (float) an.getAnimatedValue();
            float s = .6f + .4f * t;
            girl.setScaleX(s);
            girl.setScaleY(s);
            girl.setRotation(-10f * (1f - t));
            girl.setAlpha(Math.min(1f, .35f + 1.3f * an.getAnimatedFraction()));
        });
        v.addListener(new AnimatorListenerAdapter() {
            @Override public void onAnimationEnd(Animator an) { resetGirlTransform(); }
        });
        running = v;
        v.start();
    }
}
