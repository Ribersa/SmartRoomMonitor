package com.smartroommonitor.domain.model

enum class Role(val label: String, val avatar: String) {
    Staff("Staff", "ST"),
    Pengunjung("Pengunjung", "PE"),
    Unknown("Tidak diketahui", "?");

    val canControl: Boolean get() = this == Staff

    companion object {
        fun from(raw: String?): Role = when (raw) {
            "Staff" -> Staff
            "Pengunjung" -> Pengunjung
            else -> Unknown
        }
    }
}
