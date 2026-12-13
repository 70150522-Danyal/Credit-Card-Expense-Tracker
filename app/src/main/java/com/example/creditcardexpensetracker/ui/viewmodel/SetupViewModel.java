package com.example.creditcardexpensetracker.ui.viewmodel;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;

import com.example.creditcardexpensetracker.data.AppRepository;

public class SetupViewModel extends AndroidViewModel {

    private AppRepository mRepository;

    public SetupViewModel(@NonNull Application application) {
        super(application);
        mRepository = new AppRepository(application);
    }

    public void setupDemo(AppRepository.Callback<Void> cb) {
        mRepository.setupDemo(cb);
    }

    public void setup(String adminName, String cardName, String pin, AppRepository.Callback<Long> cb) {
        mRepository.setup(adminName, cardName, pin, cb);
    }
}
