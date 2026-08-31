package com.example.loginpage;

import android.os.Bundle;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;

import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

public class InternalsFragment extends Fragment {

    TextView txtMarks, txtTotal;

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {

        View view = inflater.inflate(R.layout.fragment_marks, container, false);

        txtMarks = view.findViewById(R.id.txtMarks);
        txtTotal = view.findViewById(R.id.txtTotal);

        // ✅ Get roll number safely
        String roll = null;
        if (getArguments() != null) {
            roll = getArguments().getString("roll");
        }

        // ❌ If roll missing
        if (TextUtils.isEmpty(roll)) {
            Toast.makeText(getContext(), "Roll number missing", Toast.LENGTH_SHORT).show();
            txtMarks.setText("Error: Roll not found");
            txtTotal.setText("");
            return view;
        }

        // 🔥 Firebase reference (MATCHES YOUR DB)
        DatabaseReference ref = FirebaseDatabase.getInstance()
                .getReference("marks")
                .child(roll)
                .child("Internals");

        txtMarks.setText("Loading...");

        ref.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {

                if (!snapshot.exists()) {
                    txtMarks.setText("No internal marks found");
                    txtTotal.setText("");
                    return;
                }

                int total = 0;
                StringBuilder data = new StringBuilder();

                for (DataSnapshot sub : snapshot.getChildren()) {

                    String subject = sub.getKey();

                    Integer mark = sub.getValue(Integer.class);

                    if (mark != null) {
                        total += mark;

                        data.append(subject)
                                .append(" : ")
                                .append(mark)
                                .append("\n");
                    } else {
                        data.append(subject)
                                .append(" : Invalid\n");
                    }
                }

                txtMarks.setText(data.toString());
                txtTotal.setText("Total: " + total);
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                txtMarks.setText("Failed to load data");
                txtTotal.setText("");
            }
        });

        return view;
    }
}