package app.lockleaf

import android.app.Application
import com.tom_roush.pdfbox.android.PDFBoxResourceLoader

class LockleafApp : Application() {
    override fun onCreate() {
        super.onCreate()
        PDFBoxResourceLoader.init(this)
    }
}
