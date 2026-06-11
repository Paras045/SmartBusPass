package com.smartbuspass.app.passes;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.ViewModel;

import com.smartbuspass.app.model.BusPass;
import com.smartbuspass.app.utils.FirebaseHelper;

import java.util.List;

/**
 * ViewModel for PassesFragment — provides all user passes as LiveData.
 */
public class PassesViewModel extends ViewModel {

    private final FirebaseHelper        firebaseHelper;
    private LiveData<List<BusPass>>     passesLiveData;

    public PassesViewModel() {
        firebaseHelper = new FirebaseHelper();
    }

    public LiveData<List<BusPass>> getPasses() {
        if (passesLiveData == null) {
            passesLiveData = firebaseHelper.getPassesLiveData();
        }
        return passesLiveData;
    }
}
