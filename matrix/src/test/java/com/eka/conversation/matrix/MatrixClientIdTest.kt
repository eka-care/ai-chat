package com.eka.conversation.matrix

import okhttp3.OkHttpClient
import okhttp3.Protocol
import okhttp3.Request
import okhttp3.Response
import okhttp3.ResponseBody.Companion.toResponseBody
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class MatrixClientIdTest {
    /** The client-id that leaves the app for [url]; the last interceptor answers instead of the network. */
    private fun sentClientId(url: String): String? {
        var sent: String? = null
        val client = OkHttpClient.Builder().addInterceptor(MatrixClientId).addInterceptor { chain ->
            sent = chain.request().header("client-id")
            Response.Builder().request(chain.request()).protocol(Protocol.HTTP_1_1)
                .code(200).message("OK").body("".toResponseBody()).build()
        }.build()
        client.newCall(Request.Builder().url(url).build()).execute().close()
        return sent
    }

    @Test fun ekaHostsGetTheAppsClientId() {
        MatrixClientId.value = "androiddoc"
        assertEquals("androiddoc", sentClientId("https://matrix.eka.care/reloaded/x"))
        assertEquals("androiddoc", sentClientId("https://matrix.dev.eka.care/reloaded/x"))
    }

    @Test fun otherHostsDoNot() {
        assertNull(sentClientId("https://bucket.s3.ap-south-1.amazonaws.com/f?X-Amz-Signature=1"))
        assertNull(sentClientId("https://eka.care.evil.com/"))
        assertNull(sentClientId("https://noteka.care/"))
    }
}
