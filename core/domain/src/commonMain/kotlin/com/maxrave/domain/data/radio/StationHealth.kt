package com.maxrave.domain.data.radio

/**
 * How live stations fare when played: the player reports each start that reached audio (true) and
 * each time it gave up on a station (false). The radio module keeps the record and uses it for the
 * "Plays reliably" filter. Null where nothing listens.
 */
object StationHealth {
    @Volatile
    var report: ((stationId: String, ok: Boolean) -> Unit)? = null
}
