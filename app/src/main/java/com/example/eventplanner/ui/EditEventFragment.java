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
import androidx.navigation.Navigation;

import com.example.eventplanner.R;
import com.example.eventplanner.model.Event;
import com.example.eventplanner.viewmodel.EventViewModel;
import com.google.android.material.snackbar.Snackbar;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Locale;

public class EditEventFragment extends Fragment {

    private EditText editTitle;
    private EditText editLocation;
    private Spinner spinnerCategory;
    private TextView textDate;
    private TextView textTime;
    private Button btnPickDate;
    private Button btnPickTime;
    private Button btnUpdate;

    private EventViewModel viewModel;
    private Calendar selectedCalendar;
    private Event currentEvent;
    private int eventId = -1;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_edit_event, container, false);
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
        btnUpdate = view.findViewById(R.id.btn_update);

        setupCategorySpinner();

        selectedCalendar = Calendar.getInstance();
        viewModel = new ViewModelProvider(requireActivity()).get(EventViewModel.class);

        if (getArguments() != null) {
            eventId = getArguments().getInt("eventId", -1);
        }

        if (eventId != -1) {
            viewModel.getEventById(eventId).observe(getViewLifecycleOwner(), event -> {
                // Only pre-fill fields the first time (avoid overwriting user edits)
                if (event != null && currentEvent == null) {
                    currentEvent = event;
                    populateFields(event);
                }
            });
        }

        btnPickDate.setOnClickListener(v -> showDatePicker());
        btnPickTime.setOnClickListener(v -> showTimePicker());
        btnUpdate.setOnClickListener(v -> updateEvent(view));
    }

    private void setupCategorySpinner() {
        ArrayAdapter<CharSequence> adapter = ArrayAdapter.createFromResource(
                requireContext(),
                R.array.categories,
                android.R.layout.simple_spinner_item);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerCategory.setAdapter(adapter);
    }

    private void populateFields(Event event) {
        editTitle.setText(event.getTitle());
        editLocation.setText(event.getLocation() != null ? event.getLocation() : "");

        // Set spinner selection to match existing category
        String[] categories = getResources().getStringArray(R.array.categories);
        for (int i = 0; i < categories.length; i++) {
            if (categories[i].equals(event.getCategory())) {
                spinnerCategory.setSelection(i);
                break;
            }
        }

        selectedCalendar.setTimeInMillis(event.getDateTime());

        SimpleDateFormat dateFormat =
                new SimpleDateFormat("EEE, dd MMM yyyy", Locale.getDefault());
        SimpleDateFormat timeFormat =
                new SimpleDateFormat("h:mm a", Locale.getDefault());

        textDate.setText(dateFormat.format(selectedCalendar.getTime()));
        textTime.setText(timeFormat.format(selectedCalendar.getTime()));
    }

    private void showDatePicker() {
        DatePickerDialog dialog = new DatePickerDialog(
                requireContext(),
                (datePicker, year, month, day) -> {
                    selectedCalendar.set(Calendar.YEAR, year);
                    selectedCalendar.set(Calendar.MONTH, month);
                    selectedCalendar.set(Calendar.DAY_OF_MONTH, day);
                    SimpleDateFormat sdf =
                            new SimpleDateFormat("EEE, dd MMM yyyy", Locale.getDefault());
                    textDate.setText(sdf.format(selectedCalendar.getTime()));
                },
                selectedCalendar.get(Calendar.YEAR),
                selectedCalendar.get(Calendar.MONTH),
                selectedCalendar.get(Calendar.DAY_OF_MONTH));
        dialog.show();
    }

    private void showTimePicker() {
        TimePickerDialog dialog = new TimePickerDialog(
                requireContext(),
                (timePicker, hour, minute) -> {
                    selectedCalendar.set(Calendar.HOUR_OF_DAY, hour);
                    selectedCalendar.set(Calendar.MINUTE, minute);
                    selectedCalendar.set(Calendar.SECOND, 0);
                    selectedCalendar.set(Calendar.MILLISECOND, 0);
                    SimpleDateFormat sdf =
                            new SimpleDateFormat("h:mm a", Locale.getDefault());
                    textTime.setText(sdf.format(selectedCalendar.getTime()));
                },
                selectedCalendar.get(Calendar.HOUR_OF_DAY),
                selectedCalendar.get(Calendar.MINUTE),
                false);
        dialog.show();
    }

    private void updateEvent(View view) {
        if (currentEvent == null) {
            Snackbar.make(view, "Error loading event", Snackbar.LENGTH_SHORT).show();
            return;
        }

        String title = editTitle.getText().toString().trim();
        String location = editLocation.getText().toString().trim();
        String category = spinnerCategory.getSelectedItem().toString();

        if (TextUtils.isEmpty(title)) {
            Snackbar.make(view, "Title cannot be empty", Snackbar.LENGTH_SHORT).show();
            return;
        }

        if (isDateBeforeToday(selectedCalendar)) {
            Snackbar.make(view, "Date cannot be in the past", Snackbar.LENGTH_SHORT).show();
            return;
        }

        currentEvent.setTitle(title);
        currentEvent.setCategory(category);
        currentEvent.setLocation(location);
        currentEvent.setDateTime(selectedCalendar.getTimeInMillis());

        viewModel.update(currentEvent);

        Snackbar.make(view, "Event updated successfully!", Snackbar.LENGTH_SHORT).show();
        Navigation.findNavController(view).popBackStack();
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
}
