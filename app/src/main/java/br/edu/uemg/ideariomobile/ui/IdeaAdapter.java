package br.edu.uemg.ideariomobile.ui;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import java.util.List;

import br.edu.uemg.ideariomobile.R;
import br.edu.uemg.ideariomobile.model.IdeaModel;
import br.edu.uemg.ideariomobile.utils.BadgeStyleHelper;

public class IdeaAdapter extends ArrayAdapter<IdeaModel> {

    public IdeaAdapter(@NonNull Context context, @NonNull List<IdeaModel> items) {
        super(context, 0, items);
    }

    @NonNull
    @Override
    public View getView(int position, @Nullable View convertView, @NonNull ViewGroup parent) {
        View view = convertView;
        if (view == null) {
            view = LayoutInflater.from(getContext()).inflate(R.layout.item_idea, parent, false);
        }

        IdeaModel idea = getItem(position);
        if (idea == null) {
            return view;
        }

        TextView txtTitle = view.findViewById(R.id.txtItemTitle);
        TextView txtDescription = view.findViewById(R.id.txtItemDescription);
        TextView txtMediaIcons = view.findViewById(R.id.txtItemMediaIcons);
        TextView txtCategory = view.findViewById(R.id.txtItemCategory);
        TextView txtPriority = view.findViewById(R.id.txtItemPriority);
        TextView txtStatus = view.findViewById(R.id.txtItemStatus);

        txtTitle.setText(idea.getTitle());
        txtDescription.setText(idea.getDescription());

        StringBuilder icons = new StringBuilder();
        if (idea.hasPhoto()) icons.append("📷");
        if (idea.hasVideo()) icons.append("🎥");
        if (idea.hasAudio()) icons.append("🎙️");
        if (idea.hasSketch()) icons.append("🎨");
        if (idea.hasLocation()) icons.append("📍");
        txtMediaIcons.setText(icons.toString());

        BadgeStyleHelper.applyCategory(getContext(), txtCategory, idea.getCategoryName());
        BadgeStyleHelper.applyPriority(getContext(), txtPriority, idea.getPriority());
        BadgeStyleHelper.applyStatus(getContext(), txtStatus, idea.getStatus());

        return view;
    }
}