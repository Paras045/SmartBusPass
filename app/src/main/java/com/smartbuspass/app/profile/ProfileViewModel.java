package com.smartbuspass.app.profile;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.ViewModel;

import com.smartbuspass.app.model.User;
import com.smartbuspass.app.utils.FirebaseHelper;

public class ProfileViewModel extends ViewModel {

    private final FirebaseHelper firebaseHelper;
    private LiveData<User>       userLiveData;

    public ProfileViewModel() {
        firebaseHelper = new FirebaseHelper();
    }

    public LiveData<User> getUser() {
        if (userLiveData == null) {
            userLiveData = firebaseHelper.getUserLiveData();
        }
        return userLiveData;
    }

    public void signOut() {
        firebaseHelper.signOut();
    }
}
