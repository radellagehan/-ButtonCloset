package com.example.buttoncloset;

import android.content.Context;
import android.text.format.DateFormat;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public class OutfitAdapter extends RecyclerView.Adapter<OutfitAdapter.OutfitViewHolder> {

    public interface OnOutfitActionListener {
        void onEdit(Outfit outfit);
        void onDelete(Outfit outfit);
        void onShare(Outfit outfit);
    }

    private static final Map<String, String> THEME_LABELS = new HashMap<>();
    private static final Map<String, String> HAIR_LABELS = new HashMap<>();
    private static final Map<String, String> COLOR_LABELS = new HashMap<>();
    private static final Map<String, String> SHOE_LABELS = new HashMap<>();
    private static final Map<String, String> ACC_LABELS = new HashMap<>();

    static {
        THEME_LABELS.put("picnic", "Picnic Gingham");
        THEME_LABELS.put("disco", "Disco Sparkle");
        THEME_LABELS.put("berry", "Cozy Strawberry");
        THEME_LABELS.put("fairy", "Fairy Garden");
        THEME_LABELS.put("emo", "Emo Midnight");
        THEME_LABELS.put("sailor", "Sailor Cherry");
        THEME_LABELS.put("hoodie", "Pastel Hoodie");

        HAIR_LABELS.put("buns", "Twin buns");
        HAIR_LABELS.put("pigtails", "Pigtails");
        HAIR_LABELS.put("bow", "Big bow");
        HAIR_LABELS.put("wavy", "Long & wavy");
        HAIR_LABELS.put("emo", "Emo swoop");

        COLOR_LABELS.put("brown", "Chestnut");
        COLOR_LABELS.put("black", "Midnight");
        COLOR_LABELS.put("blonde", "Honey");
        COLOR_LABELS.put("pink", "Bubblegum");
        COLOR_LABELS.put("lilac", "Lilac");
        COLOR_LABELS.put("mint", "Mint");

        SHOE_LABELS.put("auto", "Matching shoes");
        SHOE_LABELS.put("sneaker", "Chunky sneakers");
        SHOE_LABELS.put("mj", "Mary Janes");
        SHOE_LABELS.put("boots", "Combat boots");
        SHOE_LABELS.put("plat", "Platforms");

        ACC_LABELS.put("crown", "Star crown");
        ACC_LABELS.put("heart", "Heart shades");
        ACC_LABELS.put("bag", "Tote bag");
        ACC_LABELS.put("necklace", "Button necklace");
        ACC_LABELS.put("catears", "Cat ears");
        ACC_LABELS.put("choker", "Choker");
        ACC_LABELS.put("pack", "Backpack");
    }

    private final Context context;
    private final List<Outfit> list = new ArrayList<>();
    private final OnOutfitActionListener listener;

    public OutfitAdapter(Context context, OnOutfitActionListener listener) {
        this.context = context;
        this.listener = listener;
    }

    public void setOutfits(List<Outfit> outfits) {
        this.list.clear();
        if (outfits != null) this.list.addAll(outfits);
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public OutfitViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(context).inflate(R.layout.item_outfit, parent, false);
        return new OutfitViewHolder(v);
    }

    @Override
    public void onBindViewHolder(@NonNull OutfitViewHolder holder, int position) {
        Outfit o = list.get(position);
        holder.tvName.setText(o.getName());

        String themeName = THEME_LABELS.containsKey(o.getTheme()) ? THEME_LABELS.get(o.getTheme()) : o.getTheme();
        holder.tvTheme.setText(themeName);

        String hairName = HAIR_LABELS.containsKey(o.getHair()) ? HAIR_LABELS.get(o.getHair()) : o.getHair();
        String colorName = COLOR_LABELS.containsKey(o.getColor()) ? COLOR_LABELS.get(o.getColor()) : o.getColor();
        String shoeName = SHOE_LABELS.containsKey(o.getShoe()) ? SHOE_LABELS.get(o.getShoe()) : o.getShoe();
        holder.tvSummary.setText(hairName + " · " + colorName + " hair · " + shoeName);

        List<String> accList = o.getAccessories();
        if (accList == null || accList.isEmpty()) {
            holder.tvAccessories.setText("Extras: No accessories");
        } else {
            StringBuilder sb = new StringBuilder("Extras: ");
            for (int i = 0; i < accList.size(); i++) {
                if (i > 0) sb.append(", ");
                String key = accList.get(i);
                sb.append(ACC_LABELS.containsKey(key) ? ACC_LABELS.get(key) : key);
            }
            holder.tvAccessories.setText(sb.toString());
        }

        holder.tvSparkle.setText("Sparkle: " + o.getSparkleLevel() + "%");

        if (o.getCreatedAt() > 0) {
            Calendar cal = Calendar.getInstance(Locale.ENGLISH);
            cal.setTimeInMillis(o.getCreatedAt());
            String dateStr = DateFormat.format("dd MMM yyyy, HH:mm", cal).toString();
            holder.tvDate.setText(dateStr);
        } else {
            holder.tvDate.setText("");
        }

        holder.btnEdit.setOnClickListener(v -> {
            if (listener != null) listener.onEdit(o);
        });

        holder.btnDelete.setOnClickListener(v -> {
            if (listener != null) listener.onDelete(o);
        });

        holder.btnShare.setOnClickListener(v -> {
            if (listener != null) listener.onShare(o);
        });
    }

    @Override
    public int getItemCount() {
        return list.size();
    }

    static class OutfitViewHolder extends RecyclerView.ViewHolder {
        TextView tvName, tvTheme, tvSummary, tvAccessories, tvSparkle, tvDate;
        Button btnEdit, btnDelete, btnShare;

        public OutfitViewHolder(@NonNull View v) {
            super(v);
            tvName = v.findViewById(R.id.tvOutfitName);
            tvTheme = v.findViewById(R.id.tvTheme);
            tvSummary = v.findViewById(R.id.tvSummary);
            tvAccessories = v.findViewById(R.id.tvAccessories);
            tvSparkle = v.findViewById(R.id.tvSparkle);
            tvDate = v.findViewById(R.id.tvDate);
            btnEdit = v.findViewById(R.id.btnEditItem);
            btnDelete = v.findViewById(R.id.btnDeleteItem);
            btnShare = v.findViewById(R.id.btnShareItem);
        }
    }
}
