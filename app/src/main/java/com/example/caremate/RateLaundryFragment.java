package com.example.caremate;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.RadioGroup;
import android.widget.TextView;

import androidx.fragment.app.Fragment;

/** Lab 7: a Fragment with its own layout, shown inside Laundry Details */
public class RateLaundryFragment extends Fragment {

    private TextView rateText;

    public RateLaundryFragment() {
        // Required empty public constructor
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {

        View view = inflater.inflate(R.layout.fragment_rate_laundry, container, false);

        rateText = view.findViewById(R.id.rateText);
        RadioGroup radioGroup = view.findViewById(R.id.rateRadioGroup);

        radioGroup.setOnCheckedChangeListener(new RadioGroup.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(RadioGroup group, int checkedId) {
                if (checkedId == R.id.yesRadio) {
                    rateText.setText(R.string.rate_thanks_yes);
                } else if (checkedId == R.id.noRadio) {
                    rateText.setText(R.string.rate_thanks_no);
                }
            }
        });
        return view;
    }
}
