package com.smartbuspass.app.profile;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;

import com.google.android.material.bottomsheet.BottomSheetDialog;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;
import com.google.firebase.firestore.FirebaseFirestore;
import com.smartbuspass.app.R;
import com.smartbuspass.app.auth.LoginActivity;
import com.smartbuspass.app.model.User;
import com.smartbuspass.app.utils.Constants;
import com.smartbuspass.app.utils.PreferenceManager;
import com.bumptech.glide.Glide;

public class ProfileFragment extends Fragment {

    private ProfileViewModel viewModel;
    private TextView tvProfileName, tvProfileEmail, tvInfoName, tvInfoEmail, tvInfoPhone;
    private TextView tvTotalPasses, tvActivePasses;
    private de.hdodenhof.circleimageview.CircleImageView ivProfilePhoto;

    private User currentUser;

    private final String[] AVATARS = {
        "https://api.dicebear.com/7.x/avataaars/png?seed=Felix",
        "https://api.dicebear.com/7.x/avataaars/png?seed=Aneka",
        "https://api.dicebear.com/7.x/avataaars/png?seed=Kiki",
        "https://api.dicebear.com/7.x/avataaars/png?seed=Jack"
    };

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_profile, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        viewModel       = new ViewModelProvider(this).get(ProfileViewModel.class);
        tvProfileName   = view.findViewById(R.id.tv_profile_name);
        tvProfileEmail  = view.findViewById(R.id.tv_profile_email);
        tvInfoName      = view.findViewById(R.id.tv_info_name);
        tvInfoEmail     = view.findViewById(R.id.tv_info_email);
        tvInfoPhone     = view.findViewById(R.id.tv_info_phone);
        tvTotalPasses   = view.findViewById(R.id.tv_total_passes);
        tvActivePasses  = view.findViewById(R.id.tv_active_passes);
        ivProfilePhoto  = view.findViewById(R.id.iv_profile_photo);

        view.findViewById(R.id.btn_edit_profile).setOnClickListener(v -> showEditProfileDialog());

        view.findViewById(R.id.btn_logout).setOnClickListener(v -> confirmLogout());

        viewModel.getUser().observe(getViewLifecycleOwner(), this::bindUser);
    }

    private void bindUser(User user) {
        if (user == null) return;
        currentUser = user;
        String name  = user.getFullName() != null ? user.getFullName() : "User";
        String email = user.getEmail()    != null ? user.getEmail()    : "";
        String phone = user.getPhone()    != null && !user.getPhone().isEmpty() ? user.getPhone() : "No Phone Number";

        tvProfileName.setText(name);
        tvProfileEmail.setText(email);
        tvInfoName.setText(name);
        tvInfoEmail.setText(email);
        tvInfoPhone.setText(phone);
        tvTotalPasses.setText(String.valueOf(user.getTotalPasses()));
        tvActivePasses.setText(String.valueOf(user.getActivePasses()));

        if (user.getPhotoUrl() != null && !user.getPhotoUrl().isEmpty()) {
            Glide.with(this)
                .load(user.getPhotoUrl())
                .placeholder(R.drawable.ic_person)
                .error(R.drawable.ic_person)
                .into(ivProfilePhoto);
        } else {
            ivProfilePhoto.setImageResource(R.drawable.ic_person);
        }
    }

    private void showEditProfileDialog() {
        if (currentUser == null) return;

        BottomSheetDialog dialog = new BottomSheetDialog(requireContext());
        View view = getLayoutInflater().inflate(R.layout.dialog_edit_profile, null);
        dialog.setContentView(view);

        TextInputLayout tilName = view.findViewById(R.id.til_edit_name);
        TextInputEditText etName = view.findViewById(R.id.et_edit_name);
        TextInputEditText etPhone = view.findViewById(R.id.et_edit_phone);

        de.hdodenhof.circleimageview.CircleImageView ivAvatar1 = view.findViewById(R.id.iv_avatar_1);
        de.hdodenhof.circleimageview.CircleImageView ivAvatar2 = view.findViewById(R.id.iv_avatar_2);
        de.hdodenhof.circleimageview.CircleImageView ivAvatar3 = view.findViewById(R.id.iv_avatar_3);
        de.hdodenhof.circleimageview.CircleImageView ivAvatar4 = view.findViewById(R.id.iv_avatar_4);

        MaterialButton btnCancel = view.findViewById(R.id.btn_cancel_edit);
        MaterialButton btnSave = view.findViewById(R.id.btn_save_edit);

        // Prepopulate data
        etName.setText(currentUser.getFullName());
        etPhone.setText(currentUser.getPhone());

        // Load avatars
        Glide.with(this).load(AVATARS[0]).placeholder(R.drawable.ic_person).into(ivAvatar1);
        Glide.with(this).load(AVATARS[1]).placeholder(R.drawable.ic_person).into(ivAvatar2);
        Glide.with(this).load(AVATARS[2]).placeholder(R.drawable.ic_person).into(ivAvatar3);
        Glide.with(this).load(AVATARS[3]).placeholder(R.drawable.ic_person).into(ivAvatar4);

        final String[] chosenAvatarUrl = { currentUser.getPhotoUrl() };
        Runnable updateAvatarBorders = () -> {
            ivAvatar1.setBorderColor(AVATARS[0].equals(chosenAvatarUrl[0]) ? getResources().getColor(R.color.primary) : getResources().getColor(R.color.divider));
            ivAvatar2.setBorderColor(AVATARS[1].equals(chosenAvatarUrl[0]) ? getResources().getColor(R.color.primary) : getResources().getColor(R.color.divider));
            ivAvatar3.setBorderColor(AVATARS[2].equals(chosenAvatarUrl[0]) ? getResources().getColor(R.color.primary) : getResources().getColor(R.color.divider));
            ivAvatar4.setBorderColor(AVATARS[3].equals(chosenAvatarUrl[0]) ? getResources().getColor(R.color.primary) : getResources().getColor(R.color.divider));
        };
        updateAvatarBorders.run();

        ivAvatar1.setOnClickListener(v -> { chosenAvatarUrl[0] = AVATARS[0]; updateAvatarBorders.run(); });
        ivAvatar2.setOnClickListener(v -> { chosenAvatarUrl[0] = AVATARS[1]; updateAvatarBorders.run(); });
        ivAvatar3.setOnClickListener(v -> { chosenAvatarUrl[0] = AVATARS[2]; updateAvatarBorders.run(); });
        ivAvatar4.setOnClickListener(v -> { chosenAvatarUrl[0] = AVATARS[3]; updateAvatarBorders.run(); });

        btnCancel.setOnClickListener(v -> dialog.dismiss());

        btnSave.setOnClickListener(v -> {
            String newName = etName.getText() != null ? etName.getText().toString().trim() : "";
            String newPhone = etPhone.getText() != null ? etPhone.getText().toString().trim() : "";

            tilName.setError(null);
            if (newName.isEmpty()) {
                tilName.setError("Name cannot be empty");
                return;
            }

            btnSave.setEnabled(false);
            btnSave.setText("Saving...");

            FirebaseFirestore.getInstance()
                .collection(Constants.COLLECTION_USERS)
                .document(currentUser.getUid())
                .update(
                    "fullName", newName,
                    "phone", newPhone,
                    "photoUrl", chosenAvatarUrl[0]
                ).addOnSuccessListener(aVoid -> {
                    dialog.dismiss();
                    Toast.makeText(requireContext(), "Profile updated successfully", Toast.LENGTH_SHORT).show();
                }).addOnFailureListener(e -> {
                    btnSave.setEnabled(true);
                    btnSave.setText("Save");
                    Toast.makeText(requireContext(), "Failed to update profile", Toast.LENGTH_SHORT).show();
                });
        });

        dialog.show();
    }

    private void confirmLogout() {
        new AlertDialog.Builder(requireContext())
            .setTitle(R.string.logout)
            .setMessage(R.string.logout_confirm)
            .setPositiveButton(R.string.confirm, (dialog, which) -> performLogout())
            .setNegativeButton(R.string.cancel, null)
            .show();
    }

    private void performLogout() {
        viewModel.signOut();
        new PreferenceManager(requireContext()).clearSession();
        startActivity(new Intent(requireContext(), LoginActivity.class)
            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK));
        requireActivity().overridePendingTransition(R.anim.fade_in, R.anim.fade_out);
    }
}
