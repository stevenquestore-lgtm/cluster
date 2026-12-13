package com.bloodchaos.clusterban

import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf

data class ClusterInfo(
    val id: String,
    val title: String,
    val host: String,
    val region: String
)

object FilterState {
    val clusters = listOf(
        ClusterInfo("C0", "RU C0", "login0.tanksblitz.ru", "Москва"),
        ClusterInfo("C1", "RU C1", "login1.tanksblitz.ru", "Москва"),
        ClusterInfo("C2", "RU C2", "login2.tanksblitz.ru", "Красноярск"),
        ClusterInfo("C3", "RU C3", "login3.tanksblitz.ru", "Екатеринбург"),
        ClusterInfo("C4", "RU C4", "login4.tanksblitz.ru", "Новосибирск")
    )

    // true = заблокирован, false = разрешен
    val blockedMap = mutableStateMapOf(
        "login0.tanksblitz.ru" to true,
        "login1.tanksblitz.ru" to true,
        "login2.tanksblitz.ru" to false,
        "login3.tanksblitz.ru" to true,
        "login4.tanksblitz.ru" to true
    )

    val isVpnRunning = mutableStateOf(false)

    fun isHostBlocked(domain: String): Boolean {
        val clean = domain.lowercase().trimEnd('.')
        return blockedMap[clean] == true
    }

    fun allowOnlyCluster(targetHost: String) {
        clusters.forEach { cluster ->
            blockedMap[cluster.host] = (cluster.host != targetHost)
        }
    }

    fun blockAllClusters() {
        clusters.forEach { cluster ->
            blockedMap[cluster.host] = true
        }
    }
}
