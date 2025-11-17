package com.example.recycleviewer;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.util.Base64;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.PopupMenu;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.Collections;

public class StudentAdapter extends RecyclerView.Adapter<StudentAdapter.StudentViewHolder> {

    private Context context;
    private ArrayList<Student> studentList;
    private OnItemClickListener listener;

    public interface OnItemClickListener {
        void onEditClick(int position);

        void onDeleteClick(int position);
    }

    public StudentAdapter(Context context, ArrayList<Student> studentList) {
        this.context = context;
        this.studentList = studentList;
    }

    public void setOnItemClickListener(OnItemClickListener listener) {
        this.listener = listener;
    }

    @NonNull
    @Override
    public StudentViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.student_item, parent, false);
        return new StudentViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull StudentViewHolder holder, int position) {
        Student student = studentList.get(position);

        holder.tvName.setText(student.getName());
        holder.tvIdNumber.setText(student.getId());
        holder.tvSectionBlock.setText(student.getSectionBlock());

        if (student.getImageUrl() != null && !student.getImageUrl().isEmpty()) {
            try {
                byte[] decodedString = Base64.decode(student.getImageUrl(), Base64.DEFAULT);
                Bitmap decodedBitmap = BitmapFactory.decodeByteArray(decodedString, 0, decodedString.length);
                holder.ivProfile.setImageBitmap(decodedBitmap);
            } catch (Exception e) {
                holder.ivProfile.setImageResource(android.R.drawable.ic_menu_gallery);
            }
        } else {
            holder.ivProfile.setImageResource(android.R.drawable.ic_menu_gallery);
        }

        holder.btnMenu.setOnClickListener(v -> {
            PopupMenu popupMenu = new PopupMenu(context, holder.btnMenu);
            popupMenu.getMenu().add("Edit");
            popupMenu.getMenu().add("Delete");

            popupMenu.setOnMenuItemClickListener(item -> {
                if (item.getTitle().equals("Edit")) {
                    if (listener != null) {
                        listener.onEditClick(holder.getAdapterPosition());
                    }
                    return true;
                } else if (item.getTitle().equals("Delete")) {
                    if (listener != null) {
                        listener.onDeleteClick(holder.getAdapterPosition());
                    }
                    return true;
                }
                return false;
            });

            popupMenu.show();
        });
    }

    @Override
    public int getItemCount() {
        return studentList.size();
    }

    public void addStudent(Student student) {
        studentList.add(student);
        notifyItemInserted(studentList.size() - 1);
    }

    public void moveItem(int fromPosition, int toPosition) {
        Collections.swap(studentList, fromPosition, toPosition);
        notifyItemMoved(fromPosition, toPosition);
    }

    public static class StudentViewHolder extends RecyclerView.ViewHolder {
        ImageView ivProfile;
        TextView tvName;
        TextView tvIdNumber;
        TextView tvSectionBlock;
        ImageButton btnMenu;

        public StudentViewHolder(@NonNull View itemView) {
            super(itemView);
            ivProfile = itemView.findViewById(R.id.ivProfile);
            tvName = itemView.findViewById(R.id.tvName);
            tvIdNumber = itemView.findViewById(R.id.tvIdNumber);
            tvSectionBlock = itemView.findViewById(R.id.tvSectionBlock);
            btnMenu = itemView.findViewById(R.id.btnMenu);
        }
    }
}