package com.hasib.pdfreader;

import android.net.Uri;

/** One PDF file found on the phone. */
public class PdfItem {
    public final String name;
    public final long sizeBytes;
    public final Uri uri;

    public PdfItem(String name, long sizeBytes, Uri uri) {
        this.name = name;
        this.sizeBytes = sizeBytes;
        this.uri = uri;
    }

    public String sizeText() {
        if (sizeBytes <= 0) return "";
        double kb = sizeBytes / 1024.0;
        if (kb < 1024) return String.format("%.0f KB", kb);
        return String.format("%.1f MB", kb / 1024.0);
    }
}
