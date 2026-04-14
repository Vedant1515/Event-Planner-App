package com.example.eventplanner.ui;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.eventplanner.R;
import com.example.eventplanner.model.Event;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class EventAdapter extends RecyclerView.Adapter<EventAdapter.EventViewHolder> {

    public interface OnEventClickListener {
        void onEventClick(Event event);
    }

    public interface OnEventDeleteListener {
        void onEventDelete(Event event);
    }

    private List<Event> events;
    private final OnEventClickListener clickListener;
    private final OnEventDeleteListener deleteListener;

    public EventAdapter(List<Event> events,
                        OnEventClickListener clickListener,
                        OnEventDeleteListener deleteListener) {
        this.events = events;
        this.clickListener = clickListener;
        this.deleteListener = deleteListener;
    }

    public void setEvents(List<Event> events) {
        this.events = events;
        notifyDataSetChanged();
    }

    public Event getEventAt(int position) {
        return events.get(position);
    }

    @NonNull
    @Override
    public EventViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_event, parent, false);
        return new EventViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull EventViewHolder holder, int position) {
        holder.bind(events.get(position), clickListener, deleteListener);
    }

    @Override
    public int getItemCount() {
        return events != null ? events.size() : 0;
    }

    static class EventViewHolder extends RecyclerView.ViewHolder {

        private final TextView textTitle;
        private final TextView textCategory;
        private final TextView textLocation;
        private final TextView textDateTime;
        private final ImageButton btnDelete;

        EventViewHolder(@NonNull View itemView) {
            super(itemView);
            textTitle    = itemView.findViewById(R.id.text_title);
            textCategory = itemView.findViewById(R.id.text_category);
            textLocation = itemView.findViewById(R.id.text_location);
            textDateTime = itemView.findViewById(R.id.text_date_time);
            btnDelete    = itemView.findViewById(R.id.btn_delete);
        }

        void bind(Event event,
                  OnEventClickListener clickListener,
                  OnEventDeleteListener deleteListener) {

            textTitle.setText(event.getTitle());
            textCategory.setText(event.getCategory());

            String loc = event.getLocation();
            textLocation.setText((loc != null && !loc.isEmpty()) ? loc : "No location set");

            SimpleDateFormat sdf = new SimpleDateFormat(
                    "EEE, dd MMM yyyy 'at' h:mm a", Locale.getDefault());
            textDateTime.setText(sdf.format(new Date(event.getDateTime())));

            itemView.setOnClickListener(v -> clickListener.onEventClick(event));

            // ImageButton naturally consumes the touch event so the card's click won't fire
            btnDelete.setOnClickListener(v -> deleteListener.onEventDelete(event));
        }
    }
}
