package com.example.photoeditorapp.ui

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.example.photoeditorapp.R

class FrameAdapter(
    private val frames: List<String>,
    private val onFrameClick: (String) -> Unit
) : RecyclerView.Adapter<FrameAdapter.FrameViewHolder>() {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): FrameViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_frame, parent, false)
        return FrameViewHolder(view)
    }

    override fun onBindViewHolder(holder: FrameViewHolder, position: Int) {
        val frameUrl = frames[position]
        Glide.with(holder.image.context).load(frameUrl).into(holder.image)

        holder.image.setOnClickListener {
            onFrameClick(frameUrl)
        }
    }

    override fun getItemCount(): Int = frames.size

    class FrameViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val image: ImageView = view.findViewById(R.id.frame_design)
    }
}