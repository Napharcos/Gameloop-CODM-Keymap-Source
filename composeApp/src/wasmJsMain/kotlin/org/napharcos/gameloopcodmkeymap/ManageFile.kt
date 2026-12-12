package org.napharcos.gameloopcodmkeymap

import gameloopcodmkeymap.composeapp.generated.resources.Res
import kotlinx.browser.document
import org.w3c.dom.HTMLAnchorElement
import org.w3c.dom.url.URL
import org.w3c.files.Blob
import org.w3c.files.BlobPropertyBag

@OptIn(ExperimentalWasmJsInterop::class)
object ManageFile {
    private lateinit var defaultMPText_16_9: String
    private lateinit var defaultBRText_16_9: String
    private lateinit var defaultDMZText_16_9: String

    private lateinit var defaultMPText_16_10: String
    private lateinit var defaultBRText_16_10: String
    private lateinit var defaultDMZText_16_10: String
    
    private const val SIMPLE_END = """</KeyMapping>"""
    private const val WHEEL_END = """</KeyMappingEx>"""

    private val removableMPKeys = listOf(
        RemoveButtonData(
            id = xKey,
            description = "Mark",
            simpleStart = $$"""<KeyMapping ItemName="$xName"""",
            wheelStart = $$"""<KeyMappingEx ItemName="$xName""""
        )
    )

    private val removableBRKeys = listOf(
        RemoveButtonData(
            id = xKey,
            description = "Mark",
            simpleStart = $$"""<KeyMapping ItemName="$xName"""",
            wheelStart = $$"""<KeyMappingEx ItemName="$xName""""
        ),
        RemoveButtonData(
            id = key3,
            description = "Grenades",
            simpleStart = $$"""<KeyMapping ItemName="$3Name"""",
            wheelStart = $$"""<KeyMappingEx ItemName="$3Name""""
        )
    )

    private val removableDMZKeys = listOf(
        RemoveButtonData(
            id = xKey,
            description = "Mark",
            simpleStart = $$"""<KeyMapping ItemName="$xName"""",
            wheelStart = $$"""<KeyMappingEx ItemName="$xName""""
        ),
        RemoveButtonData(
            id = key3,
            description = "Grenades",
            simpleStart = $$"""<KeyMapping ItemName="$3Name"""",
            wheelStart = $$"""<KeyMappingEx ItemName="$3Name""""
        ),
        RemoveButtonData(
            id = hKey,
            description = "Armor",
            simpleStart = $$"""<KeyMapping ItemName="$hName"""",
            wheelStart = $$"""<KeyMappingEx ItemName="$hName""""
        )
    )

    suspend fun initTexts() {
        defaultMPText_16_9 = Res.readBytes("files/mp-default_16_9.xml").decodeToString()
        defaultBRText_16_9 = Res.readBytes("files/br-default_16_9.xml").decodeToString()
        defaultDMZText_16_9 = Res.readBytes("files/dmz-default_16_9.xml").decodeToString()

        defaultMPText_16_10 = Res.readBytes("files/mp-default_16_10.xml").decodeToString()
        defaultBRText_16_10 = Res.readBytes("files/br-default_16_10.xml").decodeToString()
        defaultDMZText_16_10 = Res.readBytes("files/dmz-default_16_10.xml").decodeToString()
    }

    fun downloadFile(replaceFire: Boolean, mod: Mod, ratio: ScreenRatio, removeArmor: Boolean, removeBuyStation: Boolean) {
        val text = createCodmText(ratio, replaceFire, mod, removeArmor, removeBuyStation)
        @Suppress("RedundantNullableReturnType")
        val content: JsAny? = text.toJsString()
        val blob = Blob(arrayOf(content).toJsArray(), BlobPropertyBag(type = "text/plain"))
        val url = URL.createObjectURL(blob)
        val link = document.createElement("a") as HTMLAnchorElement
        link.href = url
        link.download = "${mod.displayName}_${ratio.fileName}.txt"
        document.body?.appendChild(link)
        link.click()
        document.body?.removeChild(link)
        URL.revokeObjectURL(url)
    }

    private fun createCodmText(ratio: ScreenRatio, replaceFire: Boolean, mod: Mod, removeArmor: Boolean, applyBuyStation: Boolean): String {
        var editedCODMText = when (mod) {
            Mod.MP -> if (ratio == ScreenRatio.R_16_10) defaultMPText_16_10 else defaultMPText_16_9
            Mod.BR -> if (ratio == ScreenRatio.R_16_10) defaultBRText_16_10 else defaultBRText_16_9
            Mod.DMZ -> if (ratio == ScreenRatio.R_16_10) defaultDMZText_16_10 else defaultDMZText_16_9
        }
        
        editedCODMText = editedCODMText.removeDuplicateButtons(mod)

        if (!applyBuyStation)
            editedCODMText = removeBuyStationButton(editedCODMText)

        if (!removeArmor)
            editedCODMText = removeArmorButton(editedCODMText)

        editedCODMText = applyMode(
            baseText = editedCODMText,
            keys = mod.getKeys()
        )

        if (replaceFire && mod != Mod.DMZ)
            editedCODMText = replaceFire(editedCODMText)

        return editedCODMText
    }

    private fun applyMode(
        baseText: String,
        keys: List<KeyData>
    ): String = keys.fold(baseText) { acc, k -> acc.replaceKeys(k) }

    private fun String.removeDuplicateButtons(mod: Mod): String {
        val (modList, removeList) = when (mod) {
            Mod.MP -> mpKeys to removableMPKeys
            Mod.BR -> brKeys to removableBRKeys
            Mod.DMZ -> dmzKeys to removableDMZKeys
        }

        return removeList.fold(this) { acc, removeData ->
            val applyWheel = modList.firstOrNull { it.id == removeData.id }?.applyWheel

            if (applyWheel != false)
                removeButton(acc, removeData.simpleStart, SIMPLE_END)
            else removeButton(acc, removeData.wheelStart, WHEEL_END)
        }
    }

    private fun replaceFire(codmText: String): String {
        val defaultFire = """Point_X="0.854688" Point_Y="0.745833""""
        val newFire = """Point_X="0.060937" Point_Y="0.519444""""

        return codmText.replace(defaultFire, newFire)
    }

    private fun removeArmorButton(codmText: String): String {
        val armorButtonStart = """<KeyMapping ItemName="$4Name""""

        return removeButton(codmText, armorButtonStart, SIMPLE_END)
    }

    private fun removeBuyStationButton(codmText: String): String {
        val buyStationButtonStart = $$"""<KeyMapping ItemName="$nName""""

        return removeButton(codmText, buyStationButtonStart, SIMPLE_END)
    }

    private fun removeButton(codmText: String, start: String, end: String): String {
        val startIndex = codmText.indexOf(start)
        if (startIndex == -1) return codmText

        val endIndex = codmText.indexOf(end, startIndex)
        if (endIndex == -1) return codmText

        val fullEndIndex = endIndex + end.length

        return codmText.substring(0, startIndex) + codmText.substring(fullEndIndex)
    }

    fun String.replaceKeys(keyData: KeyData): String {
        var text = this
        text = text.replace(("$" + keyData.id.substringBefore(key) + name), keyData.currentKey)
        text = text.replace(("$" + keyData.id.substringBefore(key) + CODE), keyData.currentCode.toString())
        return text
    }
    
    private data class RemoveButtonData(
        val id: String,
        val description: String,
        val simpleStart: String,
        val wheelStart: String
    )
}