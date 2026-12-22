package id.my.byhilwa.preelovamoments.data

data class Wishlist(
    val id: String,
    val title: String,
    val description: String,
    val targetDate: String,
    val isCompleted: Boolean,
    val createdAt: Long
)
