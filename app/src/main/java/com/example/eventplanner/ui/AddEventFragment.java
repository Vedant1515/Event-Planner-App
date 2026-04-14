package com.example.eventplanner.ui;

import android.app.DatePickerDialog;
import android.app.TimePickerDialog;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;

import com.example.eventplanner.R;
import com.example.eventplanner.model.Event;
import com.example.eventplanner.viewmodel.EventViewModel;
import com.google.android.material.snackbar.Snackbar;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Locale;

public class AddEventFragment extends Fragment {

    private EditText editTitle;
    private EditText editLocation;
    private Spinner spinnerCategory;
    private TextView textDate;
    private TextView textTime;
    private Button btnPickDate;
    private Button btnPickTime;
    private Button btnSave;

    private EventViewModel viewModel;
    private Calendar selectedCalendar;
    private boolean isDatePicked = false;
    private boolean isTimePicked = false;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_add_event, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        editTitle = view.findViewById(R.id.edit_title);
        editLocation = view.findViewById(R.id.edit_location);
        spinnerCategory = view.findViewById(R.id.spinner_category);
        textDate = view.findViewById(R.id.text_date);
        textTime = view.findViewById(R.id.text_time);
        btnPickDate = view.findViewById(R.id.btn_pick_date);
        btnPickTime = view.findViewById(R.id.btn_pick_time);
        btnSave = view.findViewById(R.id.btn_save);

        setupCategorySpinner();

        selectedCalendar = Calendar.getInstance();
        viewModel = new ViewModelProvider(requireActivity()).get(EventViewModel.class);

        btnPickDate.setOnClickListener(v -> showDatePicker());
        btnPickTime.setOnClickListener(v -> showTimePicker());
        btnSave.setOnClickListener(v -> saveEvent(view));
    }

    private void setupCategorySpinner() {
        ArrayAdapter<CharSequence> categoryAdapter = ArrayAdapter.createFromResource(
                requireContext(),
                R.array.categories,
                android.R.layout.simple_spinner_item);
        categoryAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerCategory.setAdapter(categoryAdapter);
    }

    private void showDatePicker() {
        Calendar now = Calendar.getInstance();
        DatePickerDialog dialog = new DatePickerDialog(
                requireContext(),
                (datePicker, year, month, day) -> {
                    selectedCalendar.set(Calendar.YEAR, year);
                    selectedCalendar.set(Calendar.MONTH, month);
                    selectedCalendar.set(Calendar.DAY_OF_MONTH, day);
                    isDatePicked = true;
                    SimpleDateFormat sdf =
                            new SimpleDateFormat("EEE, dd MMM yyyy", Locale.getDefault());
                    textDate.setText(sdf.format(selectedCalendar.getTime()));
                },
                now.get(Calendar.YEAR),
                now.get(Calendar.MONTH),
                now.get(Calendar.DAY_OF_MONTH));
        dialog.show();
    }

    private void showTimePicker() {
        Calendar now = Calendar.getInstance();
        TimePickerDialog dialog = new TimePickerDialog(
                requireContext(),
                (timePicker, hour, minute) -> {
                    selectedCalendar.set(Calendar.HOUR_OF_DAY, hour);
                    selectedCalendar.set(Calendar.MINUTE, minute);
                    selectedCalendar.set(Calendar.SECOND, 0);
                    selectedCalendar.set(Calendar.MILLISECOND, 0);
                    isTimePicked = true;
                    SimpleDateFormat sdf =
                            new SimpleDateFormat("h:mm a", Locale.getDefault());
                    textTime.setText(sdf.format(selectedCalendar.getTime()));
                },
                now.get(Calendar.HOUR_OF_DAY),
                now.get(Calendar.MINUTE),
                false);
        dialog.show();
    }

    private void saveEvent(View view) {
        String title = editTitle.getText().toString().trim();
        String location = editLocation.getText().toString().trim();
        String category = spinnerCategory.getSelectedItem().toString();

        if (TextUtils.isEmpty(title)) {
            Snackbar.make(view, "Title cannot be empty", Snackbar.LENGTH_SHORT).show();
            return;
        }

        if (!isDatePicked) {
            Snackbar.make(view, "Please select a date", Snackbar.LENGTH_SHORT).show();
            return;
        }

        // Validate: selected date must not be before today (compare day-level)
        if (isDateBeforeToday(selectedCalendar)) {
            Snackbar.make(view, "Date cannot be in the past", Snackbar.LENGTH_SHORT).show();
            return;
        }

        // If no time picked, default to end of day so the day is still valid
        if (!isTimePicked) {
            selectedCalendar.set(Calendar.HOUR_OF_DAY, 23);
            selectedCalendar.set(Calendar.MINUTE, 59);
            selectedCalendar.set(Calendar.SECOND, 0);
            selectedCalendar.set(Calendar.MILLISECOND, 0);
        }

        Event event = new Event();
        event.setTitle(title);
        event.setCategory(category);
        event.setLocation(location);
        event.setDateTime(selectedCalendar.getTimeInMillis());

        viewModel.insert(event);
        clearForm();

        Snackbar.make(view, "Event saved successfully!", Snackbar.LENGTH_SHORT).show();
    }

    private boolean isDateBeforeToday(Calendar cal) {
        Calendar todayStart = Calendar.getInstance();
        todayStart.set(Calendar.HOUR_OF_DAY, 0);
        todayStart.set(Calendar.MINUTE, 0);
        todayStart.set(Calendar.SECOND, 0);
        todayStart.set(Calendar.MILLISECOND, 0);

        Calendar selectedStart = (Calendar) cal.clone();
        selectedStart.set(Calendar.HOUR_OF_DAY, 0);
        selectedStart.set(Calendar.MINUTE, 0);
        selectedStart.set(Calendar.SECOND, 0);
        selectedStart.set(Calendar.MILLISECOND, 0);

        return selectedStart.before(todayStart);
    }

    private void clearForm() {
        editTitle.setText("");
        editLocation.setText("");
        spinnerCategory.setSelection(0);
        textDate.setText(R.string.no_date_selected);
        textTime.setText(R.string.no_time_selected);
        selectedCalendar = Calendar.getInstance();
        isDatePicked = false;
        isTimePicked = false;
    }
}
