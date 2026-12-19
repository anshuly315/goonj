package com.maxrave.domain.data.radio

/**
 * Other stream links for a live station, best first, for when its own link stops working. The
 * player tries them in order and keeps the first that plays. Set by the radio module at app start;
 * null where there is no station directory. An empty list means "none known", including offline.
 */
object StationFallback {
    @Volatile
    var finder: (suspend (stationId: String) -> List<String>)? = null
}
