package com.example.kosku.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.kosku.R;
import com.example.kosku.util.KosImageHelper;

/** Swipeable photos at the top of the kos detail screen (used by a ViewPager2). */
public class GalleryAdapter extends RecyclerView.Adapter<GalleryAdapter.PhotoViewHolder> {

    private long[] photoIds = new long[0];
    private int colorIndex;
    private String firstPhotoTransitionName;

    /** The first photo carries this name so the tapped list photo can fly into it. */
    public void setFirstPhotoTransitionName(String name) {
        firstPhotoTransitionName = name;
    }

    public void setPhotos(long[] photoIds, int colorIndex) {
        this.photoIds = photoIds;
        this.colorIndex = colorIndex;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public PhotoViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_gallery_photo, parent, false);
        return new PhotoViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull PhotoViewHolder holder, int position) {
        KosImageHelper.bind(holder.imgPhoto, photoIds[position], colorIndex, 48);
        holder.imgPhoto.setTransitionName(position == 0 ? firstPhotoTransitionName : null);
        holder.imgPhoto.setContentDescription(holder.itemView.getContext().getString(
                R.string.cd_photo, position + 1, photoIds.length));
    }

    @Override
    public int getItemCount() {
        return photoIds.length;
    }

    static class PhotoViewHolder extends RecyclerView.ViewHolder {
        final ImageView imgPhoto;

        PhotoViewHolder(@NonNull View itemView) {
            super(itemView);
            imgPhoto = (ImageView) itemView;
        }
    }
}
