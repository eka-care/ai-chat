package com.eka.conversation.matrix

import okhttp3.HttpUrl
import okhttp3.Interceptor
import okhttp3.Response

/**
 * Adds `client-id` to every call to an eka.care host (HTTP, HTTP stream and web socket handshake).
 * Eka's firewall answers 400 without it. File uploads share the client but go to pre-signed
 * storage links, which must not get it.
 */
object MatrixClientId : Interceptor {
    /** The host app's id, e.g. "androiddoc". Set it once in Application.onCreate. */
    @Volatile
    var value: String = "android"

    override fun intercept(chain: Interceptor.Chain): Response {
        val request = chain.request()
        if (!isEkaHost(request.url)) return chain.proceed(request)
        return chain.proceed(request.newBuilder().header("client-id", value).build())
    }

    internal fun isEkaHost(url: HttpUrl): Boolean =
        url.host == "eka.care" || url.host.endsWith(".eka.care")
}
