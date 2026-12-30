package com.example.decora;

import android.graphics.Bitmap;
import android.net.Uri;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.ScrollView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.FileProvider;
import androidx.fragment.app.Fragment;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.chip.Chip;
import com.google.android.material.chip.ChipGroup;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

import java.io.File;
import java.io.IOException;

public class CreateDesignFragment extends Fragment {

    private ScrollView scroll;
    private ImageView imgPhoto, imgBefore, imgAfter;
    private View photoHint, progressBox, resultBox;
    private TextInputLayout tilPrompt;
    private TextInputEditText etPrompt;
    private ChipGroup chipStyles;
    private MaterialButton btnGenerate, btnSaveDesign, btnSaveDevice;

    private Bitmap originalBitmap, resultBitmap;
    private Uri cameraUri;
    private String lastStyle, lastPrompt;
    private boolean designSaved;

    private final ActivityResultLauncher<String> pickImage =
            registerForActivityResult(new ActivityResultContracts.GetContent(), uri -> {
                if (uri != null) loadPhoto(uri);
            });

    private final ActivityResultLauncher<Uri> takePicture =
            registerForActivityResult(new ActivityResultContracts.TakePicture(), success -> {
                if (success && cameraUri != null) loadPhoto(cameraUri);
            });

    public static CreateDesignFragment newInstance(@Nullable String style) {
        CreateDesignFragment f = new CreateDesignFragment();
        Bundle b = new Bundle();
        b.putString("style", style);
        f.setArguments(b);
        return f;
    }
    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        View v = inflater.inflate(R.layout.fragment_create, container, false);

        scroll = v.findViewById(R.id.scrollCreate);
        imgPhoto = v.findViewById(R.id.imgPhoto);
        imgBefore = v.findViewById(R.id.imgBefore);
        imgAfter = v.findViewById(R.id.imgAfter);
        photoHint = v.findViewById(R.id.photoHint);
        progressBox = v.findViewById(R.id.progressBox);
        resultBox = v.findViewById(R.id.resultBox);
        tilPrompt = v.findViewById(R.id.tilPrompt);
        etPrompt = v.findViewById(R.id.etPrompt);
        chipStyles = v.findViewById(R.id.chipStyles);
        btnGenerate = v.findViewById(R.id.btnGenerate);
        btnSaveDesign = v.findViewById(R.id.btnSaveDesign);
        btnSaveDevice = v.findViewById(R.id.btnSaveDevice);

        String[] styles = getResources().getStringArray(R.array.design_styles);
        String wanted = getArguments() != null ? getArguments().getString("style") : null;
        for (int i = 0; i < styles.length; i++) {
            Chip chip = (Chip) inflater.inflate(R.layout.item_style_chip, chipStyles, false);
            chip.setId(View.generateViewId());
            chip.setText(styles[i]);
            chipStyles.addView(chip);
            boolean select = wanted != null ? styles[i].equals(wanted) : i == 0;
            if (select) chip.setChecked(true);
        }

        v.findViewById(R.id.btnCamera).setOnClickListener(x -> openCamera());
        v.findViewById(R.id.btnGallery).setOnClickListener(x -> pickImage.launch("image/*"));
        btnGenerate.setOnClickListener(x -> generate());
        btnSaveDesign.setOnClickListener(x -> saveDesign());
        btnSaveDevice.setOnClickListener(x -> saveToDevice());
        return v;
    }

    private void openCamera() {
        try {
            File dir = new File(requireContext().getCacheDir(), "camera");
            if (!dir.exists()) dir.mkdirs();
            File file = new File(dir, "capture.jpg");
            cameraUri = FileProvider.getUriForFile(requireContext(),
                    requireContext().getPackageName() + ".fileprovider", file);
            takePicture.launch(cameraUri);
        } catch (Exception e) {
            Toast.makeText(requireContext(), R.string.msg_no_camera, Toast.LENGTH_SHORT).show();
        }
    }

    private void loadPhoto(Uri uri) {
        try {
            originalBitmap = ImageUtils.decodeUri(requireContext(), uri);
            imgPhoto.setImageBitmap(originalBitmap);
            photoHint.setVisibility(View.GONE);
            resultBox.setVisibility(View.GONE);
            resultBitmap = null;
        } catch (Exception e) {
            Toast.makeText(requireContext(), R.string.msg_photo_error, Toast.LENGTH_SHORT).show();
        }
    }

    private void generate() {
        tilPrompt.setError(null);

        if (originalBitmap == null) {
            Toast.makeText(requireContext(), R.string.err_no_photo, Toast.LENGTH_SHORT).show();
            return;
        }
        String prompt = etPrompt.getText() == null ? "" : etPrompt.getText().toString().trim();
        if (prompt.length() < 5) {
            tilPrompt.setError(getString(R.string.err_prompt));
            return;
        }

        Chip checked = chipStyles.findViewById(chipStyles.getCheckedChipId());
        lastStyle = checked != null ? checked.getText().toString() : "Modern";
        lastPrompt = prompt;

        btnGenerate.setEnabled(false);
        resultBox.setVisibility(View.GONE);
        progressBox.setVisibility(View.VISIBLE);

        AiService.generate(originalBitmap, lastStyle, prompt, new AiService.Callback() {
            @Override
            public void onResult(Bitmap result) {
                if (!isAdded() || getView() == null) return;
                resultBitmap = result;
                designSaved = false;

                imgBefore.setImageBitmap(originalBitmap);
                imgAfter.setImageBitmap(result);
                btnSaveDesign.setText(R.string.btn_save_design);
                btnSaveDesign.setEnabled(true);

                progressBox.setVisibility(View.GONE);
                resultBox.setVisibility(View.VISIBLE);
                btnGenerate.setEnabled(true);
                scroll.post(() -> scroll.fullScroll(View.FOCUS_DOWN));
            }

            @Override
            public void onError(String message) {
                if (!isAdded() || getView() == null) return;
                progressBox.setVisibility(View.GONE);
                btnGenerate.setEnabled(true);
                Toast.makeText(requireContext(), message, Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void saveDesign() {
        if (resultBitmap == null || designSaved) return;
        try {
            String originalPath = ImageUtils.saveToAppStorage(requireContext(), originalBitmap, "orig");
            String resultPath = ImageUtils.saveToAppStorage(requireContext(), resultBitmap, "result");

            String email = ((DashboardActivity) requireActivity()).getEmail();
            Design d = new Design(email, lastStyle + " Redesign", lastPrompt, lastStyle,
                    originalPath, resultPath);
            DesignDbHelper.getInstance(requireContext()).insertDesign(d);

            designSaved = true;
            btnSaveDesign.setText(R.string.btn_saved);
            btnSaveDesign.setEnabled(false);
            Toast.makeText(requireContext(), R.string.msg_design_saved, Toast.LENGTH_SHORT).show();
        } catch (IOException e) {
            Toast.makeText(requireContext(), e.getMessage(), Toast.LENGTH_SHORT).show();
        }
    }

    private void saveToDevice() {
        if (resultBitmap == null) return;
        try {
            String where = ImageUtils.saveToGallery(requireContext(), resultBitmap);
            Toast.makeText(requireContext(), getString(R.string.msg_saved_device, where),
                    Toast.LENGTH_LONG).show();
        } catch (IOException e) {
            Toast.makeText(requireContext(), e.getMessage(), Toast.LENGTH_SHORT).show();
        }
    }
}