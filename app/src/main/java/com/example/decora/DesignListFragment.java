package com.example.decora;

import android.content.Intent;
import android.graphics.Bitmap;
import android.net.Uri;
import android.os.Bundle;
import android.view.ContextMenu;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.PopupMenu;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.core.content.FileProvider;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

import java.io.File;
import java.io.IOException;
import java.util.List;

public class DesignListFragment extends Fragment implements DesignAdapter.Listener {

    private boolean favoritesOnly;
    private DesignAdapter adapter;
    private RecyclerView recycler;
    private TextView tvEmpty;
    private DesignDbHelper db;

    public static DesignListFragment newInstance(boolean favoritesOnly) {
        DesignListFragment f = new DesignListFragment();
        Bundle b = new Bundle();
        b.putBoolean("favoritesOnly", favoritesOnly);
        f.setArguments(b);
        return f;
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        View v = inflater.inflate(R.layout.fragment_design_list, container, false);
        favoritesOnly = getArguments() != null && getArguments().getBoolean("favoritesOnly");
        db = DesignDbHelper.getInstance(requireContext());

        recycler = v.findViewById(R.id.recyclerDesigns);
        tvEmpty = v.findViewById(R.id.tvEmpty);
        tvEmpty.setText(favoritesOnly ? R.string.empty_favorites : R.string.empty_designs);

        adapter = new DesignAdapter(this);
        recycler.setLayoutManager(new LinearLayoutManager(requireContext()));
        recycler.setAdapter(adapter);
        return v;
    }

    @Override
    public void onResume() {
        super.onResume();
        loadData();
    }

    private void loadData() {
        String email = ((DashboardActivity) requireActivity()).getEmail();
        List<Design> list = db.getDesigns(email, favoritesOnly);
        adapter.setItems(list);
        updateEmpty();
    }

    private void updateEmpty() {
        boolean empty = adapter.getItemCount() == 0;
        tvEmpty.setVisibility(empty ? View.VISIBLE : View.GONE);
        recycler.setVisibility(empty ? View.GONE : View.VISIBLE);
    }

    // =====================  Adapter callbacks  =====================

    @Override
    public void onClick(Design d) {
        showDetails(d);
    }

    @Override
    public void onFavoriteToggle(Design d, int position) {
        toggleFavorite(d, position);
    }

    /** POPUP MENU: opened by tapping the three-dot button. */
    @Override
    public void onMore(View anchor, Design d, int position) {
        PopupMenu popup = new PopupMenu(requireContext(), anchor);
        popup.getMenuInflater().inflate(R.menu.popup_design, popup.getMenu());
        popup.getMenu().findItem(R.id.pop_favorite)
                .setTitle(d.favorite ? R.string.action_remove_fav : R.string.action_add_fav);

        popup.setOnMenuItemClickListener(item -> {
            int id = item.getItemId();
            if (id == R.id.pop_view) {
                showDetails(d);
            } else if (id == R.id.pop_favorite) {
                toggleFavorite(d, position);
            } else if (id == R.id.pop_save_device) {
                saveToDevice(d);
            } else if (id == R.id.pop_share) {
                shareDesign(d);
            }
            return true;
        });
        popup.show();
    }

    /** CONTEXT MENU: opened by long-pressing a design. */
    @Override
    public void onCreateContextMenu(ContextMenu menu, Design d, int position) {
        requireActivity().getMenuInflater().inflate(R.menu.context_design, menu);
        menu.setHeaderTitle(d.title);

        // Each item has its own listener, so only this tab reacts
        for (int i = 0; i < menu.size(); i++) {
            menu.getItem(i).setOnMenuItemClickListener(item -> {
                int id = item.getItemId();
                if (id == R.id.ctx_rename) {
                    showRenameDialog(d, position);
                } else if (id == R.id.ctx_delete) {
                    confirmDelete(d, position);
                }
                return true;
            });
        }
    }

    // =====================  Actions  =====================

    private void showDetails(Design d) {
        View view = LayoutInflater.from(requireContext()).inflate(R.layout.dialog_design_detail, null);

        Bitmap before = ImageUtils.loadThumbnail(d.originalUri, 600);
        Bitmap after = ImageUtils.loadThumbnail(d.resultUri, 600);
        if (before != null && after != null) {
            ((ImageView) view.findViewById(R.id.imgBefore)).setImageBitmap(before);
            ((ImageView) view.findViewById(R.id.imgAfter)).setImageBitmap(after);
        } else {
            view.findViewById(R.id.imagesRow).setVisibility(View.GONE);
        }
        String style = d.style + (d.originalUri == null ? "  •  " + getString(R.string.label_sample) : "");
        ((TextView) view.findViewById(R.id.tvDetailStyle)).setText(style);
        ((TextView) view.findViewById(R.id.tvDetailPrompt)).setText(d.prompt);

        new MaterialAlertDialogBuilder(requireContext())
                .setTitle(d.title)
                .setView(view)
                .setPositiveButton(R.string.btn_close, null)
                .show();
    }

    private void toggleFavorite(Design d, int position) {
        d.favorite = !d.favorite;
        db.setFavorite(d.id, d.favorite);
        Toast.makeText(requireContext(),
                d.favorite ? R.string.msg_fav_added : R.string.msg_fav_removed,
                Toast.LENGTH_SHORT).show();

        if (favoritesOnly && !d.favorite) {
            adapter.removeAt(position);
            updateEmpty();
        } else {
            adapter.changedAt(position);
        }
    }

    private void showRenameDialog(Design d, int position) {
        View view = LayoutInflater.from(requireContext()).inflate(R.layout.dialog_rename, null);
        TextInputLayout til = view.findViewById(R.id.tilTitle);
        TextInputEditText et = view.findViewById(R.id.etTitle);
        et.setText(d.title);
        et.setSelection(et.length());

        AlertDialog dialog = new MaterialAlertDialogBuilder(requireContext())
                .setTitle(R.string.dialog_rename_title)
                .setView(view)
                .setPositiveButton(R.string.btn_save, null)   // set below so it can stay open on error
                .setNegativeButton(R.string.btn_cancel, null)
                .create();

        dialog.setOnShowListener(x ->
                dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(b -> {
                    String title = et.getText() == null ? "" : et.getText().toString().trim();
                    if (title.isEmpty()) {
                        til.setError(getString(R.string.err_required));
                        return;
                    }
                    d.title = title;
                    db.updateTitle(d.id, title);
                    adapter.changedAt(position);
                    Toast.makeText(requireContext(), R.string.msg_renamed, Toast.LENGTH_SHORT).show();
                    dialog.dismiss();
                }));
        dialog.show();
    }

    private void confirmDelete(Design d, int position) {
        new MaterialAlertDialogBuilder(requireContext())
                .setTitle(R.string.delete_title)
                .setMessage(getString(R.string.delete_message, d.title))
                .setPositiveButton(R.string.action_delete, (dlg, which) -> {
                    db.deleteDesign(d.id);
                    ImageUtils.deleteFile(d.originalUri);
                    ImageUtils.deleteFile(d.resultUri);
                    adapter.removeAt(position);
                    updateEmpty();
                    Toast.makeText(requireContext(), R.string.msg_deleted, Toast.LENGTH_SHORT).show();
                })
                .setNegativeButton(R.string.btn_cancel, null)
                .show();
    }

    private void saveToDevice(Design d) {
        Bitmap bmp = ImageUtils.loadFromPath(d.resultUri);
        if (bmp == null) {
            Toast.makeText(requireContext(), R.string.msg_no_image, Toast.LENGTH_SHORT).show();
            return;
        }
        try {
            String where = ImageUtils.saveToGallery(requireContext(), bmp);
            Toast.makeText(requireContext(), getString(R.string.msg_saved_device, where),
                    Toast.LENGTH_LONG).show();
        } catch (IOException e) {
            Toast.makeText(requireContext(), String.valueOf(e.getMessage()), Toast.LENGTH_SHORT).show();
        }
    }

    private void shareDesign(Design d) {
        Intent send = new Intent(Intent.ACTION_SEND);
        send.putExtra(Intent.EXTRA_TEXT, getString(R.string.share_text, d.title, d.style));

        if (d.resultUri != null && new File(d.resultUri).exists()) {
            Uri uri = FileProvider.getUriForFile(requireContext(),
                    requireContext().getPackageName() + ".fileprovider", new File(d.resultUri));
            send.setType("image/jpeg");
            send.putExtra(Intent.EXTRA_STREAM, uri);
            send.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
        } else {
            send.setType("text/plain");   // sample designs share text only
        }
        startActivity(Intent.createChooser(send, getString(R.string.share_chooser)));
    }
}