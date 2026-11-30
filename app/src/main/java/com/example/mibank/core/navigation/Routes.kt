package com.example.mibank.core.navigation

object Routes {
    const val SPLASH = "splash"
    const val LOGIN = "login"
    const val REGISTER = "register"
    const val PIN = "pin/{phone}"
    const val HOME = "home"
    const val TRANSFER = "transfer"
    const val TRANSFER_CONFIRM = "transfer/confirm/{phone}/{amount}?note={note}"
    const val RECEIPT = "receipt/{txId}"
    const val HISTORY = "history"
    const val TX_DETAIL = "history/{txId}"
    const val PROFILE = "profile"
}
