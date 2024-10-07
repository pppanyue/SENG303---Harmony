package nz.ac.canterbury.seng303.harmony.models

// TODO: deprecate the class, since quotes are stored in string resources
data class Quote(
    var description: String
) {
    companion object {
        fun getDefaultQuotes(): List<Quote> {
            return listOf(
                Quote("Success is not final, failure is not fatal: It is the courage to continue that counts."),
                Quote("BlahBlah")
            )
        }
    }
}