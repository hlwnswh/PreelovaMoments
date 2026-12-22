package id.my.byhilwa.preelovamoments.data

data class Letter(
    val id: String,
    val title: String,
    val content: String,
    val openDate: String,
    val isOpened: Boolean,
    val createdAt: Long
)
