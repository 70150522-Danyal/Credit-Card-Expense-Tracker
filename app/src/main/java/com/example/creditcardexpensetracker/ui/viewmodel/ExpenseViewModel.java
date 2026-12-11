package com.example.creditcardexpensetracker.ui.viewmodel;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;

import com.example.creditcardexpensetracker.data.AppRepository;
import com.example.creditcardexpensetracker.data.Expense;
import com.example.creditcardexpensetracker.data.Member;

import java.util.List;
import java.util.Map;

public class ExpenseViewModel extends AndroidViewModel {

    private AppRepository mRepository;
    private LiveData<List<Member>> mMembers;

    public ExpenseViewModel(@NonNull Application application) {
        super(application);
        mRepository = new AppRepository(application);
        mMembers = mRepository.getActiveMembers();
    }

    public LiveData<List<Member>> getMembers() {
        return mMembers;
    }

    public void getExpense(long id, AppRepository.Callback<Expense> cb) {
        mRepository.getExpense(id, cb);
    }

    public void getSettings(AppRepository.Callback<Map<String, String>> cb) {
        mRepository.getSettings(cb);
    }

    public void save(Expense e, AppRepository.Callback<Void> cb) {
        mRepository.saveExpense(e, cb);
    }

    public void delete(Expense e, AppRepository.Callback<Void> cb) {
        mRepository.deleteExpense(e, cb);
    }
}
