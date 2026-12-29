package id.waktusalat.data

import java.time.LocalDate

data class ForbiddenFasting(
    val name: String,
    val reason: String
)

fun getNationalHoliday(date: LocalDate, hijriString: String? = null): String? {
    val month = date.monthValue
    val day = date.dayOfMonth
    if (month == 1 && day == 1) return "Tahun Baru Masehi"
    if (month == 5 && day == 1) return "Hari Buruh Internasional"
    if (month == 6 && day == 1) return "Hari Lahir Pancasila"
    if (month == 8 && day == 17) return "Hari Kemerdekaan RI"
    if (month == 12 && day == 25) return "Hari Raya Natal"

    if (hijriString != null) {
        when {
            hijriString.contains("1 Muharam") -> return "Tahun Baru Islam (1 Muharam)"
            hijriString.contains("12 Rabiulawal") -> return "Maulid Nabi Muhammad SAW"
            hijriString.contains("27 Rajab") -> return "Isra Mikraj Nabi Muhammad SAW"
            hijriString.contains("1 Syawal") -> return "Hari Raya Idul Fitri (1 Syawal)"
            hijriString.contains("2 Syawal") -> return "Hari Raya Idul Fitri (2 Syawal)"
            hijriString.contains("10 Zulhijah") || hijriString.contains("10 Dzulhijjah") -> return "Hari Raya Idul Adha (10 Zulhijah)"
        }
    }
    return null
}

fun getForbiddenFastingInfo(date: LocalDate, hijriString: String? = null): ForbiddenFasting? {
    if (hijriString != null) {
        when {
            hijriString.contains("1 Syawal") -> return ForbiddenFasting(
                name = "Hari Raya Idul Fitri (1 Syawal)",
                reason = "Hari Raya Idul Fitri adalah hari kemenangan. Rasulullah SAW melarang puasa agar umat Islam merayakan nikmat dan menikmati hidangan nikmat Allah SWT (HR. Bukhari & Muslim)."
            )
            hijriString.contains("10 Zulhijah") || hijriString.contains("10 Dzulhijjah") -> return ForbiddenFasting(
                name = "Hari Raya Idul Adha (10 Dzulhijjah)",
                reason = "Hari Raya Kurban disyariatkan menyembelih kurban dan memakan dagingnya. Haram berpuasa pada hari ini (HR. Muslim)."
            )
            hijriString.contains("11 Zulhijah") || hijriString.contains("11 Dzulhijjah") -> return ForbiddenFasting(
                name = "Hari Tasyrik Pertama (11 Dzulhijjah)",
                reason = "Hari Tasyrik adalah hari makan, minum, dan berdzikir kepada Allah SWT (HR. Muslim no. 1141)."
            )
            hijriString.contains("12 Zulhijah") || hijriString.contains("12 Dzulhijjah") -> return ForbiddenFasting(
                name = "Hari Tasyrik Kedua (12 Dzulhijjah)",
                reason = "Hari Tasyrik adalah hari makan, minum, dan berdzikir kepada Allah SWT (HR. Muslim no. 1141)."
            )
            hijriString.contains("13 Zulhijah") || hijriString.contains("13 Dzulhijjah") -> return ForbiddenFasting(
                name = "Hari Tasyrik Ketiga (13 Dzulhijjah)",
                reason = "Hari Tasyrik adalah hari makan, minum, dan berdzikir kepada Allah SWT (HR. Muslim no. 1141)."
            )
            hijriString.contains("30 Syakban") -> return ForbiddenFasting(
                name = "Hari Syak (30 Syakban)",
                reason = "Haram mendahului puasa Ramadan pada hari keraguan / hari syak (HR. Bukhari)."
            )
        }
    }

    // Fixed Masehi simulations if Hijri string is not provided
    val month = date.monthValue
    val day = date.dayOfMonth
    if (month == 3 && day == 20) return ForbiddenFasting(
        name = "Hari Raya Idul Fitri (1 Syawal)",
        reason = "Hari Raya Idul Fitri adalah hari kemenangan. Rasulullah SAW melarang puasa agar umat Islam merayakan nikmat dan menikmati hidangan nikmat Allah SWT."
    )
    if (month == 5 && day == 27) return ForbiddenFasting(
        name = "Hari Raya Idul Adha (10 Dzulhijjah)",
        reason = "Hari Raya Kurban disyariatkan menyembelih kurban dan memakan dagingnya."
    )
    if (month == 5 && (day in 28..30)) return ForbiddenFasting(
        name = "Hari Tasyrik ($day Dzulhijjah)",
        reason = "Hari Tasyrik adalah hari makan, minum, dan berdzikir kepada Allah SWT (HR. Muslim)."
    )

    return null
}
