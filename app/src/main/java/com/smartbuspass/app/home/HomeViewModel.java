package com.smartbuspass.app.home;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.ViewModel;

import com.smartbuspass.app.model.BusPass;
import com.smartbuspass.app.model.User;
import com.smartbuspass.app.utils.FirebaseHelper;

import java.util.List;

/**
 * ViewModel for HomeFragment — exposes user data and active pass.
 */
public class HomeViewModel extends ViewModel {

    private final FirebaseHelper firebaseHelper;
    private LiveData<User>          userLiveData;
    private LiveData<List<BusPass>> passesLiveData;

    public HomeViewModel() {
        firebaseHelper = new FirebaseHelper();
    }

    public LiveData<User> getUser() {
        if (userLiveData == null) {
            userLiveData = firebaseHelper.getUserLiveData();
        }
        return userLiveData;
    }

    public LiveData<List<BusPass>> getPasses() {
        if (passesLiveData == null) {
            passesLiveData = firebaseHelper.getPassesLiveData();
        }
        return passesLiveData;
    }
}
