package com.example.loginpage;

import android.os.Bundle;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentActivity;
import androidx.viewpager2.adapter.FragmentStateAdapter;

public class MarksPagerAdapter extends FragmentStateAdapter {

    String roll;

    public MarksPagerAdapter(@NonNull FragmentActivity fa, String roll) {
        super(fa);
        this.roll = roll;
    }

    @NonNull
    @Override
    public Fragment createFragment(int position) {

        Bundle bundle = new Bundle();
        bundle.putString("roll", roll);

        if (position == 0) {
            InternalsFragment fragment = new InternalsFragment();
            fragment.setArguments(bundle);
            return fragment;
        } else {
            SemesterFragment fragment = new SemesterFragment();
            fragment.setArguments(bundle);
            return fragment;
        }
    }

    @Override
    public int getItemCount() {
        return 2;
    }
}
