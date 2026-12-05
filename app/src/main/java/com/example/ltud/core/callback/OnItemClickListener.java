package com.example.ltud.core.callback;

@FunctionalInterface
public interface OnItemClickListener<T> {
    void onItemClick(T item);
}
