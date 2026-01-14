package he2b.be.letterbox.model

data class Passage(
    val id: Int = 0,
    val bookId: String,
    val page: Int?,
    val excerpt: String,
    val note: String?,
    val createdAt: Long = System.currentTimeMillis()
)
