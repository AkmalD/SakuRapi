package com.sakurapi.app.ui.navigation

sealed class Screen(val route: String) {
    data object Beranda : Screen("beranda")
    data object Laporan : Screen("laporan")
    data object CatatTransaksi : Screen("catat_transaksi?txId={txId}") {
        const val ARG_TX_ID = "txId"
        const val NO_TX_ID = -1L

        fun createRoute(txId: Long? = null): String =
            if (txId != null && txId > 0L) {
                "catat_transaksi?txId=$txId"
            } else {
                "catat_transaksi?txId=$NO_TX_ID"
            }
    }
}
