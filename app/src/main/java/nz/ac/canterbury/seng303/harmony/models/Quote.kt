package nz.ac.canterbury.seng303.harmony.models

data class Quote(
    var description: String
) {
    companion object {
        fun getDefaultQuotes(): List<Quote> {
            return listOf(
                Quote("Success is not final, failure is not fatal: It is the courage to continue that counts."),
                Quote("BlahBlah")
                // TODO: use string resources to map the Quotes
            )
        }
    }
}