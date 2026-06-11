package com.smartbuspass.app.utils;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QuerySnapshot;

import com.smartbuspass.app.model.BusPass;
import com.smartbuspass.app.model.User;

import java.util.ArrayList;
import java.util.List;

/**
 * Helper class that wraps Firebase Auth and Firestore operations,
 * exposing LiveData results for use in ViewModels.
 */
public class FirebaseHelper {

    private final FirebaseAuth      auth;
    private final FirebaseFirestore db;

    public FirebaseHelper() {
        auth = FirebaseAuth.getInstance();
        db   = FirebaseFirestore.getInstance();
    }

    // ── Auth ───────────────────────────────────────────────────────────────

    public FirebaseUser getCurrentUser() {
        return auth.getCurrentUser();
    }

    public String getCurrentUserId() {
        FirebaseUser u = auth.getCurrentUser();
        return u != null ? u.getUid() : null;
    }

    public void signOut() {
        auth.signOut();
    }

    // ── User document ──────────────────────────────────────────────────────

    /**
     * Creates a user profile document in Firestore.
     */
    public void createUserDocument(User user, OnCompleteListener listener) {
        db.collection(Constants.COLLECTION_USERS)
          .document(user.getUid())
          .set(user)
          .addOnSuccessListener(aVoid -> listener.onSuccess())
          .addOnFailureListener(listener::onFailure);
    }

    /**
     * Updates the current user's FCM registration token in Firestore.
     */
    public void updateFcmToken(String token) {
        String uid = getCurrentUserId();
        if (uid == null || token == null) return;
        db.collection(Constants.COLLECTION_USERS)
          .document(uid)
          .update("fcmToken", token);
    }

    /**
     * Fetches the current user's profile as LiveData.
     */
    public LiveData<User> getUserLiveData() {
        MutableLiveData<User> liveData = new MutableLiveData<>();
        String uid = getCurrentUserId();
        if (uid == null) return liveData;

        db.collection(Constants.COLLECTION_USERS)
          .document(uid)
          .addSnapshotListener((snapshot, error) -> {
              if (error != null || snapshot == null) return;
              User user = snapshot.toObject(User.class);
              liveData.postValue(user);
          });
        return liveData;
    }

    // ── Passes ─────────────────────────────────────────────────────────────

    /**
     * Fetches all passes for the current user as LiveData.
     */
    public LiveData<List<BusPass>> getPassesLiveData() {
        MutableLiveData<List<BusPass>> liveData = new MutableLiveData<>();
        String uid = getCurrentUserId();
        if (uid == null) return liveData;

        db.collection(Constants.COLLECTION_PASSES)
          .whereEqualTo("userId", uid)
          .orderBy("purchasedAt", com.google.firebase.firestore.Query.Direction.DESCENDING)
          .addSnapshotListener((snapshots, error) -> {
              if (error != null || snapshots == null) return;
              List<BusPass> passes = new ArrayList<>();
              for (DocumentSnapshot doc : snapshots.getDocuments()) {
                  BusPass pass = doc.toObject(BusPass.class);
                  if (pass != null) passes.add(pass);
              }
              liveData.postValue(passes);
          });
        return liveData;
    }

    /**
     * Adds a new pass document to Firestore.
     */
    public void addPass(BusPass pass, OnCompleteListener listener) {
        db.collection(Constants.COLLECTION_PASSES)
          .add(pass)
          .addOnSuccessListener(ref -> {
              pass.setPassId(ref.getId());
              listener.onSuccess();
          })
          .addOnFailureListener(listener::onFailure);
    }

    // ── Callback interface ─────────────────────────────────────────────────

    public interface OnCompleteListener {
        void onSuccess();
        void onFailure(Exception e);
    }
}
