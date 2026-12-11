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

public class MemberViewModel extends AndroidViewModel {

    private AppRepository mRepository;
    private LiveData<List<Member>> mMembers;
    private LiveData<List<Expense>> mExpenses;
    private LiveData<List<Payment>> mPayments;

    public MemberViewModel(@NonNull Application application) {
        super(application);
        mRepository = new AppRepository(application);
        mMembers = mRepository.getActiveMembers();
        mExpenses = mRepository.getAllExpenses();
        mPayments = mRepository.getAllPayments();
    }

    public LiveData<List<Member>> getMembers() {
        return mMembers;
    }

    public LiveData<List<Expense>> getExpenses() {
        return mExpenses;
    }

    public LiveData<List<Payment>> getPayments() {
        return mPayments;
    }

    public void getMember(long id, AppRepository.Callback<Member> cb) {
        mRepository.getMember(id, cb);
    }

    public void getSettings(AppRepository.Callback<Map<String, String>> cb) {
        mRepository.getSettings(cb);
    }

    public void addPayment(Payment p, AppRepository.Callback<Boolean> cb) {
        mRepository.addPayment(p, cb);
    }

    public void renameMe(long id, String name, AppRepository.Callback<Boolean> cb) {
        mRepository.renameMember(id, name, cb);
    }

    public void runInBackground(Runnable r) {
        mRepository.execute(r);
    }
}
