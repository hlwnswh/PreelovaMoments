package id.my.byhilwa.preelovamoments.data

data class Memory(
    val id: String,
    val title: String,
    val date: String,
    val story: String,
    val photoPath: String,
    val createdAt: Long,
    val category: String = CATEGORY_LAINNYA
) {
    companion object {
        const val CATEGORY_PASANGAN = "Pasangan"
        const val CATEGORY_TEMAN = "Teman"
        const val CATEGORY_KELUARGA = "Keluarga"
        const val CATEGORY_DIRI_SENDIRI = "Diri Sendiri"
        const val CATEGORY_LAINNYA = "Lainnya"

        val ALL_CATEGORIES = listOf(
            CATEGORY_PASANGAN,
            CATEGORY_TEMAN,
            CATEGORY_KELUARGA,
            CATEGORY_DIRI_SENDIRI,
            CATEGORY_LAINNYA
        )
    }
}
