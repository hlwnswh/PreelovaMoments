package id.my.byhilwa.preelovamoments.data

data class Countdown(
    val id: String,
    val title: String,
    val targetDate: String,
    val targetMillis: Long,
    val createdAt: Long
)
