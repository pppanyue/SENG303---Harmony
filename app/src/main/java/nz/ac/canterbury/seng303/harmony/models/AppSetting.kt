package nz.ac.canterbury.seng303.harmony.models

// this model is used for persist storaging some app settings
data class AppSetting(
    val id: Int,
    val settingName: String,
    val enable: Boolean,
    val value: List<String>
) : Identifiable {
    companion object {
        fun getDefaultSettings(): List<AppSetting> {
            return listOf(
                AppSetting(
                    1,
                    "DailyNotificationTime",
                    false,
                    listOf("17","00")
                ),
                AppSetting(
                    2,
                    "PossiblePreferences?",
                    true,
                    listOf("")
                )
            )
        }
    }
    override fun getIdentifier(): Int {
        return id;
    }
}