package com.ctis487.onephoto.retrofit

/*
 * Constants (base URL, JSON path, database and table names). Same idea as Constants in the WEEK14 RoomRetrofitOrders lecture example.
 */

object Constants {
    const val baseUrl = "https://jsonkeeper.com/"

    // TODO: paste jsonkeeper/onephoto.json into https://jsonkeeper.com, press Save,
    // and put the code from the link here (for https://jsonkeeper.com/b/ABCD use "b/ABCD").
    const val JSON_PATH = "b/2UMQH"

    const val DbNAME = "PhotoDB"
    const val ENTRY = "EntryTable"
    const val POST = "PostTable"

    // EXTRA Intent extra keys
    const val EXTRA_DATE = "date"

    // EXTRA Worker
    const val REMINDER_WORK = "daily_reminder"
    const val CHANNEL_ID = "reminder_channel"
    const val REMINDER_HOUR = 20 // 8 PM
}
