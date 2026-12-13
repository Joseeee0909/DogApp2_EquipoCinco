package com.dogapp.utils

import android.graphics.Typeface
import android.os.Handler
import android.os.Looper
import android.widget.TextView
import androidx.core.content.res.ResourcesCompat
import com.dogapp.R

/**
 * Aplica al título "DogApp" la fuente externa Lilita One de Google Fonts.
 * Se asigna por código porque la fuente global del tema también se descarga de forma
 * asíncrona y, al llegar después, reemplazaría la que se declare en el XML.
 */
fun TextView.applyDogAppTitleFont() {
    ResourcesCompat.getFont(
        context,
        R.font.lilita_one,
        object : ResourcesCompat.FontCallback() {
            override fun onFontRetrieved(typeface: Typeface) = setTypeface(typeface, Typeface.BOLD)

            // Sin conexión ni copia local se conserva la fuente del sistema en negrita
            override fun onFontRetrievalFailed(reason: Int) = Unit
        },
        Handler(Looper.getMainLooper())
    )
}
