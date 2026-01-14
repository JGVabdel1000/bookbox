package he2b.be.letterbox

import android.app.Application
import he2b.be.letterbox.model.BookRepository

class LetterboxApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        BookRepository.initDatabase(this)
    }
}
