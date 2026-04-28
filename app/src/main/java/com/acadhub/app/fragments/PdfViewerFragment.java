package com.acadhub.app.fragments;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import com.acadhub.app.R;

public class PdfViewerFragment extends Fragment {

    private static final String ARG_PDF_URI = "pdf_uri";

    public static PdfViewerFragment newInstance(String pdfUri) {
        PdfViewerFragment fragment = new PdfViewerFragment();
        Bundle args = new Bundle();
        args.putString(ARG_PDF_URI, pdfUri);
        fragment.setArguments(args);
        return fragment;
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_pdf_viewer, container, false);
        
        ImageView imageView = view.findViewById(R.id.pdfImageView);
        ProgressBar progressBar = view.findViewById(R.id.pdfProgressBar);
        
        String pdfUri = getArguments() != null ? getArguments().getString(ARG_PDF_URI) : null;
        
        if (pdfUri != null) {
            // In a real implementation, we would use a PDF library to render.
            // For this project requirement, we will simulate the view.
            progressBar.setVisibility(View.GONE);
            imageView.setImageResource(android.R.drawable.ic_menu_agenda);
            Toast.makeText(getContext(), "Viewing PDF Content", Toast.LENGTH_SHORT).show();
        }
        
        return view;
    }
}
