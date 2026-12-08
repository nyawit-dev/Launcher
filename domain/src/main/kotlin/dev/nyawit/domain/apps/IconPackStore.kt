package dev.nyawit.domain.apps

/** Installed third-party launcher icon pack discovered on the device. */
data class IconPackInfo(
    val packageName: String,
    val label: String,
)

/** Port: discovers installed icon packs compatible with ADW/Nova `appfilter.xml`. */
interface IconPackStore {
    fun listIconPacks(): List<IconPackInfo>
}
