package com.example.myloveapp.ai.local

import java.io.Closeable
import java.net.HttpURLConnection
import java.net.URL

class AndroidHttpFetch : HttpFetch {
    override fun open(url: String, rangeFrom: Long?): HttpBody {
        val connection = (URL(url).openConnection() as HttpURLConnection).apply {
            instanceFollowRedirects = true
            connectTimeout = 20_000
            readTimeout = 60_000
            setRequestProperty("User-Agent", "MyLove/1.0 (on-device model)")
            if (rangeFrom != null && rangeFrom > 0L) {
                setRequestProperty("Range", "bytes=$rangeFrom-")
            }
        }
        val code = connection.responseCode
        val stream = if (code in 200..299) {
            connection.inputStream
        } else {
            connection.errorStream ?: java.io.ByteArrayInputStream(ByteArray(0))
        }
        val total = contentRangeTotal(connection.getHeaderField("Content-Range"))
            ?: connection.contentLengthLong.takeIf { it > 0L && (rangeFrom == null || rangeFrom == 0L) }
        return HttpBody(code, stream, total, Closeable { connection.disconnect() })
    }

    private fun contentRangeTotal(header: String?): Long? {
        return header?.substringAfter('/', "")?.toLongOrNull()?.takeIf { it > 0L }
    }
}
