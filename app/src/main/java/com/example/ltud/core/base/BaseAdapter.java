package com.example.ltud.core.base;

import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.ListAdapter;
import androidx.recyclerview.widget.RecyclerView;
import androidx.viewbinding.ViewBinding;

/** Single-view-type list adapter. Subclasses supply identity, binding, and interactions. */
public abstract class BaseAdapter<T, VB extends ViewBinding>
        extends ListAdapter<T, BaseAdapter.BaseViewHolder<VB>> {

    protected BaseAdapter(@NonNull DiffUtil.ItemCallback<T> diffCallback) {
        super(diffCallback);
    }

    @NonNull
    protected abstract VB createBinding(@NonNull LayoutInflater inflater, @NonNull ViewGroup parent);

    protected abstract void bind(@NonNull VB binding, @NonNull T item);

    @NonNull
    @Override
    public final BaseViewHolder<VB> onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        return new BaseViewHolder<>(createBinding(LayoutInflater.from(parent.getContext()), parent));
    }

    @Override
    public final void onBindViewHolder(@NonNull BaseViewHolder<VB> holder, int position) {
        bind(holder.binding, getItem(position));
    }

    public static final class BaseViewHolder<VB extends ViewBinding> extends RecyclerView.ViewHolder {
        @NonNull public final VB binding;

        private BaseViewHolder(@NonNull VB binding) {
            super(binding.getRoot());
            this.binding = binding;
        }
    }
}
