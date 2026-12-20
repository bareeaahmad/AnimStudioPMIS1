package com.example.animstudiopmis;

import android.text.SpannableString;
import android.text.Spanned;
import android.text.style.TypefaceSpan;

public class FontUtil {

    // Shows digits and the % sign in a normal font, everything else stays as is
    public static CharSequence withDigits(String text) {
        if (text == null) {
            return "";
        }
        SpannableString spannable = new SpannableString(text);
        for (int i = 0; i < text.length(); i++) {
            char c = text.charAt(i);
            if ((c >= '0' && c <= '9') || c == '%') {
                spannable.setSpan(new TypefaceSpan("sans-serif"), i, i + 1,
                        Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
            }
        }
        return spannable;
    }
}