package dev.nyawit.platform.apps

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import org.xmlpull.v1.XmlPullParser
import java.io.StringReader

class AndroidIconPackStoreTest {

    @Test
    fun parseAppFilter_extractsValidItemsAndIgnoresIncompleteOnes() {
        val xml = """
            <?xml version="1.0" encoding="utf-8"?>
            <resources>
                <iconback img1="iconback" />
                <item component="ComponentInfo{com.example.one/com.example.one.MainActivity}" drawable="ic_one" />
                <item component="ComponentInfo{com.example.two/.HomeActivity}" drawable="ic_two" />
                <item component="" drawable="missing_component" />
                <item component="ComponentInfo{com.example.three/Main}" drawable="" />
            </resources>
        """.trimIndent()

        // Use javax.xml / standard pull parser or kxml2 if available via XmlPullParserFactory?
        // In Android Gradle Plugin's android.jar stub, XmlPullParserFactory is stubbed, so implement a minimal test check via XmlPullParser if needed;
        // let's check if kxml2 is available in runtime:
        val parser = createXmlPullParser(xml)
        val result = AndroidIconPackStore.parseAppFilter(parser)

        assertEquals(2, result.size)
        assertEquals("ic_one", result["ComponentInfo{com.example.one/com.example.one.MainActivity}"])
        assertEquals("ic_two", result["ComponentInfo{com.example.two/.HomeActivity}"])
        assertNull(result["ComponentInfo{com.example.three/Main}"])
    }

    private fun createXmlPullParser(xml: String): XmlPullParser {
        val doc = javax.xml.parsers.DocumentBuilderFactory.newInstance()
            .newDocumentBuilder()
            .parse(org.xml.sax.InputSource(StringReader(xml)))
        val items = doc.getElementsByTagName("item")
        val events = mutableListOf<Pair<Int, Map<String, String>>>()
        events += XmlPullParser.START_DOCUMENT to emptyMap()
        for (i in 0 until items.length) {
            val el = items.item(i) as org.w3c.dom.Element
            val attrs = mutableMapOf<String, String>()
            if (el.hasAttribute("component")) attrs["component"] = el.getAttribute("component")
            if (el.hasAttribute("drawable")) attrs["drawable"] = el.getAttribute("drawable")
            events += XmlPullParser.START_TAG to attrs
            events += XmlPullParser.END_TAG to emptyMap()
        }
        events += XmlPullParser.END_DOCUMENT to emptyMap()

        var idx = 0
        return object : XmlPullParser {
            override fun getEventType(): Int = events[idx].first
            override fun next(): Int {
                idx++
                return events[idx].first
            }
            override fun getName(): String? = if (events[idx].first == XmlPullParser.START_TAG) "item" else null
            override fun getAttributeValue(namespace: String?, name: String?): String? = events[idx].second[name]
            override fun setFeature(name: String?, state: Boolean) {}
            override fun getFeature(name: String?): Boolean = false
            override fun setProperty(name: String?, value: Any?) {}
            override fun getProperty(name: String?): Any? = null
            override fun setInput(reader: java.io.Reader?) {}
            override fun setInput(inputStream: java.io.InputStream?, inputEncoding: String?) {}
            override fun getInputEncoding(): String? = null
            override fun defineEntityReplacementText(entityName: String?, replacementText: String?) {}
            override fun getNamespaceCount(depth: Int): Int = 0
            override fun getNamespacePrefix(pos: Int): String? = null
            override fun getNamespaceUri(pos: Int): String? = null
            override fun getNamespace(prefix: String?): String? = null
            override fun getDepth(): Int = 1
            override fun getPositionDescription(): String = ""
            override fun getLineNumber(): Int = 0
            override fun getColumnNumber(): Int = 0
            override fun isWhitespace(): Boolean = false
            override fun getText(): String? = null
            override fun getTextCharacters(holderForStartAndLength: IntArray?): CharArray? = null
            override fun getNamespace(): String = ""
            override fun getPrefix(): String? = null
            override fun isEmptyElementTag(): Boolean = false
            override fun getAttributeCount(): Int = events[idx].second.size
            override fun getAttributeNamespace(index: Int): String = ""
            override fun getAttributeName(index: Int): String = ""
            override fun getAttributePrefix(index: Int): String? = null
            override fun getAttributeType(index: Int): String = "CDATA"
            override fun isAttributeDefault(index: Int): Boolean = false
            override fun getAttributeValue(index: Int): String = ""
            override fun nextToken(): Int = next()
            override fun require(type: Int, namespace: String?, name: String?) {}
            override fun nextText(): String = ""
            override fun nextTag(): Int = next()
        }
    }
}
