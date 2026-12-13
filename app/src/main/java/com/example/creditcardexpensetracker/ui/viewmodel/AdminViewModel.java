package com.example.creditcardexpensetracker.ui.viewmodel;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;

import com.example.creditcardexpensetracker.data.AppRepository;
import com.example.creditcardexpensetracker.data.Expense;
import com.example.creditcardexpensetracker.data.Member;
import com.example.creditcardexpensetracker.data.Payment;

import java.util.List;
import java.util.Map;

public class AdminViewModel extends AndroidViewModel {

    private AppRepository mRepository;
    private LiveData<List<Member>> mMembers;
    private LiveData<List<Member>> mAllMembers;
    private LiveData<List<Expense>> mExpenses;
    private LiveData<List<Payment>> mPayments;

    public AdminViewModel(@NonNull Application application) {
        super(application);
        mRepository = new AppRepository(application);
        mMembers = mRepository.getActiveMembers();
        mAllMembers = mRepository.getAllMembers();
        mExpenses = mRepository.getAllExpenses();
        mPayments = mRepository.getAllPayments();
    }

    public LiveData<List<Member>> getMembers() {
        return mMembers;
    }

    public LiveData<List<Member>> getAllMembers() {
        return mAllMembers;
    }

    public LiveData<List<Expense>> getExpenses() {
        return mExpenses;
    }

    public LiveData<List<Payment>> getPayments() {
        return mPayments;
    }

    public void addMember(String name) {
        mRepository.addMember(name, null);
    }

    public void updateMember(Member m) {
        mRepository.updateMember(m, null);
    }

    public void deleteExpense(Expense e) {
        mRepository.deleteExpense(e, null);
    }

    public void getSettings(AppRepository.Callback<Map<String, String>> cb) {
        mRepository.getSettings(cb);
    }

    public void saveSettings(Map<String, String> values, AppRepository.Callback<Void> cb) {
        mRepository.saveSettings(values, cb);
    }

    public void addDemoData(AppRepository.Callback<Void> cb) {
        mRepository.addDemoData(cb);
    }

    public void changePin(String current, String newPin, AppRepository.Callback<Boolean> cb) {
        mRepository.changePin(current, newPin, cb);
    }
}
