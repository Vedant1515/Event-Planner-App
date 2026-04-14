package com.example.eventplanner.ui;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.navigation.Navigation;
import androidx.recyclerview.widget.ItemTouchHelper;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.eventplanner.R;
import com.example.eventplanner.model.Event;
import com.example.eventplanner.viewmodel.EventViewModel;
import com.google.android.material.snackbar.Snackbar;

import java.util.ArrayList;

public class EventListFragment extends Fragment
        implements EventAdapter.OnEventClickListener, EventAdapter.OnEventDeleteListener {

    private EventViewModel viewModel;
    private EventAdapter adapter;
    private RecyclerView recyclerView;
    private View emptyView;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_event_list, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        recyclerView = view.findViewById(R.id.recycler_view);
        emptyView = view.findViewById(R.id.empty_view);

        adapter = new EventAdapter(new ArrayList<>(), this, this);
        recyclerView.setLayoutManager(new LinearLayoutManager(requireContext()));
        recyclerView.setAdapter(adapter);

        viewModel = new ViewModelProvider(requireActivity()).get(EventViewModel.class);

        viewModel.getAllEvents().observe(getViewLifecycleOwner(), events -> {
            adapter.setEvents(events);
            if (events == null || events.isEmpty()) {
                recyclerView.setVisibility(View.GONE);
                emptyView.setVisibility(View.VISIBLE);
            } else {
                recyclerView.setVisibility(View.VISIBLE);
                emptyView.setVisibility(View.GONE);
            }
        });

        setupSwipeToDelete(view);
    }

    private void setupSwipeToDelete(View rootView) {
        ItemTouchHelper.SimpleCallback swipeCallback =
                new ItemTouchHelper.SimpleCallback(0,
                        ItemTouchHelper.LEFT | ItemTouchHelper.RIGHT) {

                    @Override
                    public boolean onMove(@NonNull RecyclerView rv,
                                         @NonNull RecyclerView.ViewHolder vh,
                                         @NonNull RecyclerView.ViewHolder target) {
                        return false;
                    }

                    @Override
                    public void onSwiped(@NonNull RecyclerView.ViewHolder viewHolder,
                                        int direction) {
                        int position = viewHolder.getAdapterPosition();
                        Event deletedEvent = adapter.getEventAt(position);
                        viewModel.delete(deletedEvent);

                        Snackbar.make(rootView, "Event deleted", Snackbar.LENGTH_LONG)
                                .setAction("UNDO", v -> viewModel.insert(deletedEvent))
                                .show();
                    }
                };
        new ItemTouchHelper(swipeCallback).attachToRecyclerView(recyclerView);
    }

    @Override
    public void onEventClick(Event event) {
        Bundle bundle = new Bundle();
        bundle.putInt("eventId", event.getId());
        Navigation.findNavController(requireView())
                .navigate(R.id.action_eventListFragment_to_editEventFragment, bundle);
    }

    @Override
    public void onEventDelete(Event event) {
        viewModel.delete(event);
        Snackbar.make(requireView(), "Event deleted", Snackbar.LENGTH_LONG)
                .setAction("UNDO", v -> viewModel.insert(event))
                .show();
    }
}
