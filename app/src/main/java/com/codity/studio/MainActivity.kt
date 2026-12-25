package com.codity.studio

import android.app.Activity
import android.os.Bundle
import android.webkit.*
import android.content.Intent
import android.content.Context
import android.content.ServiceConnection
import android.content.ComponentName
import android.os.IBinder
import android.net.Uri
import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties
import java.security.KeyStore
import javax.crypto.Cipher
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey
import javax.crypto.spec.GCMParameterSpec
import android.util.Base64
import android.view.*
import android.widget.*
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.io.FileInputStream
import java.io.FileOutputStream
import java.util.zip.ZipEntry
import java.util.zip.ZipOutputStream

class MainActivity : Activity() {
    companion object { const val DISCORD_APP_ID = "1585702042154959121" }
    private lateinit var web: WebView
    private lateinit var projects: File
    private var pendingAuthCallback: String? = null
    private var pendingDiscordCallback: String? = null
    private var discordRpcConnection: com.discord.socialsdk.rpc.IDiscordRpcConnection? = null
    private var discordRpcBound = false
    private var discordRpcDetails = ""
    private var discordRpcState = ""
    private var discordRpcStartedAt = System.currentTimeMillis() / 1000
    private val discordRpcCallback = object : com.discord.socialsdk.rpc.IDiscordRpcCallback.Stub() {
        override fun onFrame(frame: String?) {
            val message = frame ?: "Discord RPC response received."
            if (::web.isInitialized) web.post { web.evaluateJavascript("window.codityRpcStatus && window.codityRpcStatus('frame', " + JSONObject.quote(message.take(220)) + ")", null) }
        }
        override fun onClose(code: Int, message: String?) {
            discordRpcConnection = null
            if (::web.isInitialized) web.post { web.evaluateJavascript("window.codityRpcStatus && window.codityRpcStatus('disconnected', " + JSONObject.quote("Discord RPC closed ($code): " + (message ?: "connection ended")) + ")", null) }
        }
    }
    private val discordRpcServiceConnection = object : ServiceConnection {
        override fun onServiceConnected(name: ComponentName?, binder: IBinder?) {
            try {
                val service = com.discord.socialsdk.rpc.IDiscordRpcService.Stub.asInterface(binder)
                discordRpcConnection = service.connect(DISCORD_APP_ID.toLong(), "1", discordRpcCallback)
                val connection = discordRpcConnection ?: throw IllegalStateException("Discord rejected the RPC handshake.")
                sendDiscordRpcFrame(connection, discordRpcDetails, discordRpcState)
                if (::web.isInitialized) web.post { web.evaluateJavascript("window.codityRpcStatus && window.codityRpcStatus('connected', 'Connected to Discord. Rich Presence update sent.')", null) }
            } catch (e: Exception) {
                if (::web.isInitialized) web.post { web.evaluateJavascript("window.codityRpcStatus && window.codityRpcStatus('error', " + JSONObject.quote(e.message ?: "Discord RPC handshake failed") + ")", null) }
                stopDiscordRpcInternal()
            }
        }
        override fun onServiceDisconnected(name: ComponentName?) {
            discordRpcConnection = null
            discordRpcBound = false
            if (::web.isInitialized) web.post { web.evaluateJavascript("window.codityRpcStatus && window.codityRpcStatus('disconnected', 'Discord app disconnected.')", null) }
        }
    }
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = android.graphics.Color.rgb(8,8,8)
        window.navigationBarColor = android.graphics.Color.rgb(8,8,8)
        projects = File(filesDir, "projects").apply { mkdirs() }
        web = WebView(this)
        web.setBackgroundColor(android.graphics.Color.rgb(8,8,8))
        web.settings.javaScriptEnabled = true
        web.settings.domStorageEnabled = true
        web.settings.allowFileAccess = true
        web.settings.allowContentAccess = false
        web.settings.javaScriptCanOpenWindowsAutomatically = false
        web.settings.setSupportMultipleWindows(false)
        web.webViewClient = object : WebViewClient() {
            override fun onPageFinished(view: WebView?, url: String?) { super.onPageFinished(view, url); pendingAuthCallback?.let { raw -> view?.evaluateJavascript("window.codityAuthCallback && window.codityAuthCallback("+JSONObject.quote(raw)+")", null); pendingAuthCallback=null }; pendingDiscordCallback?.let { raw -> view?.evaluateJavascript("window.codityDiscordCallback && window.codityDiscordCallback("+JSONObject.quote(raw)+")", null); pendingDiscordCallback=null } }
            override fun shouldOverrideUrlLoading(view: WebView?, request: WebResourceRequest?): Boolean {
                val u = request?.url ?: return true
                return !u.toString().startsWith("file:///android_asset/") && u.scheme != "about"
            }
        }
        web.addJavascriptInterface(CodityBridge(), "Codity")
        setContentView(web)
        if (intent?.data?.scheme == "codity") pendingAuthCallback=intent.data.toString()
        if (intent?.data?.scheme == "discord-$DISCORD_APP_ID") pendingDiscordCallback=intent.data.toString()
        web.loadUrl("file:///android_asset/web/index.html")
    }
    override fun onNewIntent(intent: Intent) { super.onNewIntent(intent); setIntent(intent); if(intent.data?.scheme=="codity"){ val raw=intent.data.toString(); web.post { web.evaluateJavascript("window.codityAuthCallback && window.codityAuthCallback("+JSONObject.quote(raw)+")",null) } }; if(intent.data?.scheme=="discord-$DISCORD_APP_ID"){ val raw=intent.data.toString(); web.post { web.evaluateJavascript("window.codityDiscordCallback && window.codityDiscordCallback("+JSONObject.quote(raw)+")",null) } } }
    private fun sendDiscordRpcFrame(connection: com.discord.socialsdk.rpc.IDiscordRpcConnection, details: String, state: String) {
        val activity = JSONObject()
        if (details.isNotBlank()) activity.put("details", details)
        if (state.isNotBlank()) activity.put("state", state)
        activity.put("type", 0)
        activity.put("timestamps", JSONObject().put("start", discordRpcStartedAt))
        val frame = JSONObject().put("cmd", "SET_ACTIVITY")
            .put("args", JSONObject().put("pid", android.os.Process.myPid()).put("activity", activity))
            .put("nonce", System.currentTimeMillis().toString())
        connection.sendFrame(frame.toString())
    }
    private fun stopDiscordRpcInternal() {
        try { discordRpcConnection?.sendFrame(JSONObject().put("cmd", "SET_ACTIVITY").put("args", JSONObject().put("pid", android.os.Process.myPid()).put("activity", JSONObject.NULL)).put("nonce", System.currentTimeMillis().toString()).toString()) } catch (_: Exception) { }
        try { discordRpcConnection?.disconnect() } catch (_: Exception) { }
        discordRpcConnection = null
        if (discordRpcBound) { try { unbindService(discordRpcServiceConnection) } catch (_: Exception) { }; discordRpcBound = false }
    }
    override fun onDestroy() { stopDiscordRpcInternal(); super.onDestroy() }
    override fun onBackPressed() { if (web.canGoBack()) web.goBack() else super.onBackPressed() }

    inner class CodityBridge {
        @JavascriptInterface fun discordRpcStart(details: String, state: String): String = try {
            require(details.length <= 128 && state.length <= 128) { "Activity text must be 128 characters or fewer." }
            require(details.isNotBlank() || state.isNotBlank()) { "Enter activity details or state." }
            discordRpcDetails = details.trim(); discordRpcState = state.trim(); discordRpcStartedAt = System.currentTimeMillis() / 1000
            if (discordRpcConnection != null) {
                sendDiscordRpcFrame(discordRpcConnection!!, discordRpcDetails, discordRpcState)
                "UPDATED"
            } else {
                if (!discordRpcBound) {
                    val intent = Intent("com.discord.socialsdk.rpc.IDiscordRpcService").setPackage("com.discord")
                    val ok = bindService(intent, discordRpcServiceConnection, Context.BIND_AUTO_CREATE)
                    if (!ok) throw IllegalStateException("Discord RPC service unavailable. Update Discord and make sure you are signed in.")
                    discordRpcBound = true
                }
                "CONNECTING"
            }
        } catch (e: Exception) { "ERROR:" + (e.message ?: e.javaClass.simpleName) }
        @JavascriptInterface fun discordRpcStop(): String = try { stopDiscordRpcInternal(); "OK" } catch (_: Exception) { "ERROR" }
        private fun safeName(s: String) = s.trim().replace(Regex("[^A-Za-z0-9._ -]"), "_").take(64).ifBlank { "Untitled" }
        private fun project(name: String): File { val f = File(projects, safeName(name)); require(f.canonicalPath.startsWith(projects.canonicalPath + File.separator)); return f }
        @JavascriptInterface fun listProjects(): String = try { JSONArray().also { a -> projects.listFiles()?.filter { it.isDirectory }?.sortedBy { it.name.lowercase() }?.forEach { d -> a.put(JSONObject().put("name",d.name).put("updated",d.lastModified())) } }.toString() } catch(e:Exception){"[]"}
        @JavascriptInterface fun createProject(name: String): String = try {
            val d=project(name); if(d.exists()) "EXISTS" else { d.mkdirs()
            File(d,"index.html").writeText("<!doctype html>\n<html lang=\"en\"><head><meta charset=\"utf-8\"><meta name=\"viewport\" content=\"width=device-width,initial-scale=1\"><title>"+safeName(name)+"</title><link rel=\"stylesheet\" href=\"style.css\"></head><body><main><h1>Made to Create.</h1><p>Your new Codity project is ready.</p></main><script src=\"app.js\"></script></body></html>")
            File(d,"style.css").writeText("*{box-sizing:border-box}body{margin:0;background:#0b1118;color:#eaf5f4;font:16px system-ui}main{max-width:760px;margin:12vh auto;padding:32px}h1{color:#20d6c7;font-size:clamp(2rem,7vw,4rem)}")
            File(d,"app.js").writeText("console.log('Hello from Codity');\n")
            "OK" }
        } catch(e:Exception){"ERROR:"+e.message}
        @JavascriptInterface fun readFile(projectName:String,path:String):String = try { val f=resolve(project(projectName),path); if(!f.isFile) "" else f.readText() } catch(e:Exception){""}
        @JavascriptInterface fun writeFile(projectName:String,path:String,content:String):String = try { val root=project(projectName); val f=resolve(root,path); f.parentFile?.mkdirs(); val tmp=File(f.parentFile,f.name+".codity-tmp"); tmp.writeText(content); if(f.exists()&&!f.delete()) throw Exception("Cannot replace file"); if(!tmp.renameTo(f)) throw Exception("Cannot save file"); "OK" } catch(e:Exception){"ERROR:"+e.message}
        @JavascriptInterface fun listFiles(projectName:String):String = try { val root=project(projectName); val a=JSONArray(); fun walk(dir:File,prefix:String){dir.listFiles()?.sortedBy{it.name.lowercase()}?.forEach{f-> if(f.name.endsWith(".codity-tmp")) return@forEach; val p=if(prefix.isEmpty()) f.name else "$prefix/${f.name}"; if(f.isDirectory) walk(f,p) else a.put(p)}}; walk(root,""); a.toString() } catch(e:Exception){"[]"}
        @JavascriptInterface fun deleteProject(name:String):String = try { val d=project(name); if(!d.exists()) "NOT_FOUND" else { d.deleteRecursively(); "OK" } } catch(e:Exception){"ERROR"}
        @JavascriptInterface fun renameProject(oldName:String,newName:String):String = try { val a=project(oldName); val b=project(newName); if(!a.exists()||b.exists()) "INVALID" else if(a.renameTo(b)) "OK" else "ERROR" } catch(e:Exception){"ERROR"}
        @JavascriptInterface fun exportProject(name:String):String = try { val d=project(name); if(!d.exists()) "NOT_FOUND" else { val out=File(cacheDir,safeName(name)+".zip"); ZipOutputStream(FileOutputStream(out)).use { z -> fun add(f:File,base:String){ f.listFiles()?.forEach { c -> val p=if(base.isEmpty()) c.name else "$base/${c.name}"; if(c.isDirectory)add(c,p) else { z.putNextEntry(ZipEntry(p)); FileInputStream(c).use{it.copyTo(z)}; z.closeEntry() } } }; add(d,"") }; "ZIP_READY:"+out.name } } catch(e:Exception){"ERROR:"+e.message}
        @JavascriptInterface fun appInfo():String = JSONObject().put("version","4.0.0").put("android",android.os.Build.VERSION.RELEASE).put("sdk",android.os.Build.VERSION.SDK_INT).put("projects",projects.absolutePath).toString()
        // Termux integration uses its documented RUN_COMMAND service. Commands are always
        // initiated by an explicit user action in the Runtime screen; Codity does not run them at startup.
        @JavascriptInterface fun termuxInfo(): String = try {
            val pm = packageManager
            val info = try { pm.getPackageInfo("com.termux", 0) } catch (_: Exception) { null }
            val granted = checkSelfPermission("com.termux.permission.RUN_COMMAND") == android.content.pm.PackageManager.PERMISSION_GRANTED
            JSONObject().put("installed", info != null).put("version", info?.versionName ?: "")
                .put("permissionGranted", granted).put("android", android.os.Build.VERSION.RELEASE)
                .put("supported", android.os.Build.VERSION.SDK_INT >= 23).toString()
        } catch (e: Exception) { JSONObject().put("installed", false).put("permissionGranted", false).put("error", e.message ?: "Detection failed").toString() }
        @JavascriptInterface fun openTermux(): String = try {
            val launch = packageManager.getLaunchIntentForPackage("com.termux") ?: return "NOT_INSTALLED"
            startActivity(launch.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)); "OK"
        } catch (e: Exception) { "ERROR:" + (e.message ?: e.javaClass.simpleName) }
        @JavascriptInterface fun openCodityAppSettings(): String = try {
            val u = Uri.parse("package:" + packageName)
            startActivity(Intent(android.provider.Settings.ACTION_APPLICATION_DETAILS_SETTINGS, u).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)); "OK"
        } catch (e: Exception) { "ERROR:" + (e.message ?: e.javaClass.simpleName) }
        @JavascriptInterface fun runTermuxCommand(command: String, workdir: String): String = try {
            require(command.isNotBlank()) { "Enter a command first." }
            require(command.length <= 6000) { "Command is too long (maximum 6000 characters)." }
            require(command.none { it == '\u0000' }) { "Command contains an invalid character." }
            val info = try { packageManager.getPackageInfo("com.termux", 0) } catch (_: Exception) { null }
            require(info != null) { "Termux is not installed." }
            require(checkSelfPermission("com.termux.permission.RUN_COMMAND") == android.content.pm.PackageManager.PERMISSION_GRANTED) {
                "Grant Codity the 'Run commands in Termux environment' permission in Android App info."
            }
            val cwd = workdir.trim().ifBlank { "~/" }
            require(cwd.length <= 512 && !cwd.contains('\u0000')) { "Invalid working directory." }
            val intent = Intent("com.termux.RUN_COMMAND").setClassName("com.termux", "com.termux.app.RunCommandService")
                .putExtra("com.termux.RUN_COMMAND_PATH", "/data/data/com.termux/files/usr/bin/bash")
                .putExtra("com.termux.RUN_COMMAND_ARGUMENTS", arrayOf("-lc", command))
                .putExtra("com.termux.RUN_COMMAND_WORKDIR", cwd)
                .putExtra("com.termux.RUN_COMMAND_BACKGROUND", false)
                .putExtra("com.termux.RUN_COMMAND_SESSION_ACTION", "0")
                .putExtra("com.termux.RUN_COMMAND_COMMAND_DESCRIPTION", "Command launched from Codity Runtime Manager")
            startService(intent)
            "SENT"
        } catch (e: Exception) { "ERROR:" + (e.message ?: e.javaClass.simpleName) }
        // AES-GCM envelope backed by a non-exportable Android Keystore key.
        private fun secretKey(): SecretKey {
            val ks=KeyStore.getInstance("AndroidKeyStore").apply{load(null)}
            (ks.getKey("codity.v3.master",null) as? SecretKey)?.let{return it}
            val kg=KeyGenerator.getInstance(KeyProperties.KEY_ALGORITHM_AES,"AndroidKeyStore")
            kg.init(KeyGenParameterSpec.Builder("codity.v3.master",KeyProperties.PURPOSE_ENCRYPT or KeyProperties.PURPOSE_DECRYPT).setBlockModes(KeyProperties.BLOCK_MODE_GCM).setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE).setRandomizedEncryptionRequired(true).build())
            return kg.generateKey()
        }
        @JavascriptInterface fun secureStore(name:String,value:String):String = try {
            require(name.matches(Regex("[A-Za-z0-9._-]{1,80}")))
            val c=Cipher.getInstance("AES/GCM/NoPadding"); c.init(Cipher.ENCRYPT_MODE,secretKey())
            val encrypted=c.doFinal(value.toByteArray(Charsets.UTF_8))
            getSharedPreferences("codity_secure_v3",MODE_PRIVATE).edit().putString(name,Base64.encodeToString(c.iv,Base64.NO_WRAP)+":"+Base64.encodeToString(encrypted,Base64.NO_WRAP)).apply()
            "OK"
        } catch(e:Exception){"ERROR:"+e.javaClass.simpleName}
        @JavascriptInterface fun secureRead(name:String):String {
            return try {
                require(name.matches(Regex("[A-Za-z0-9._-]{1,80}")))
                val raw=getSharedPreferences("codity_secure_v3",MODE_PRIVATE).getString(name,null) ?: return ""
                val parts=raw.split(":",limit=2); val c=Cipher.getInstance("AES/GCM/NoPadding")
                c.init(Cipher.DECRYPT_MODE,secretKey(),GCMParameterSpec(128,Base64.decode(parts[0],Base64.NO_WRAP)))
                String(c.doFinal(Base64.decode(parts[1],Base64.NO_WRAP)),Charsets.UTF_8)
            } catch(e:Exception){""}
        }
        @JavascriptInterface fun secureDelete(name:String):String = try { getSharedPreferences("codity_secure_v3",MODE_PRIVATE).edit().remove(name).apply(); "OK" } catch(e:Exception){"ERROR"}
        private fun discordToken(): JSONObject? = try {
            val raw = secureRead("discord.oauth_tokens")
            if (raw.isBlank()) null else JSONObject(raw)
        } catch (_: Exception) { null }
        private fun discordHttp(url: String, method: String, body: String? = null, bearer: String? = null): Pair<Int, String> {
            val conn = (java.net.URL(url).openConnection() as java.net.HttpURLConnection)
            conn.requestMethod = method
            conn.connectTimeout = 15000
            conn.readTimeout = 20000
            conn.setRequestProperty("Accept", "application/json")
            if (body != null) {
                conn.doOutput = true
                conn.setRequestProperty("Content-Type", "application/x-www-form-urlencoded")
                conn.outputStream.use { it.write(body.toByteArray(Charsets.UTF_8)) }
            }
            if (bearer != null) conn.setRequestProperty("Authorization", "Bearer $bearer")
            val code = conn.responseCode
            val stream = if (code in 200..299) conn.inputStream else conn.errorStream
            val text = stream?.bufferedReader()?.use { it.readText() } ?: "{}"
            conn.disconnect()
            return code to text
        }
        private fun form(values: Map<String, String>): String = values.entries.joinToString("&") { (k,v) ->
            java.net.URLEncoder.encode(k, "UTF-8") + "=" + java.net.URLEncoder.encode(v, "UTF-8")
        }
        @JavascriptInterface fun discordExchange(code: String, verifier: String): String = try {
            require(code.length in 8..2048 && verifier.matches(Regex("[A-Za-z0-9._~-]{43,128}")))
            val redirect = "discord-$DISCORD_APP_ID:/authorize/callback"
            val payload = form(mapOf("client_id" to DISCORD_APP_ID, "grant_type" to "authorization_code", "code" to code, "redirect_uri" to redirect, "code_verifier" to verifier))
            val (status, raw) = discordHttp("https://discord.com/api/v10/oauth2/token", "POST", payload)
            if (status !in 200..299) throw IllegalStateException("Discord token exchange failed (HTTP $status): " + (try { JSONObject(raw).optString("error_description", JSONObject(raw).optString("error", "Unknown error")) } catch (_: Exception) { "Unknown error" }))
            val token = JSONObject(raw)
            require(token.has("access_token")) { "Discord did not return an access token." }
            token.put("expires_at", System.currentTimeMillis()/1000 + token.optLong("expires_in", 604800))
            val stored = secureStore("discord.oauth_tokens", token.toString())
            if (stored != "OK") throw IllegalStateException("Could not securely store Discord session.")
            "{\"ok\":true,\"expires_at\":${token.optLong("expires_at")}}"
        } catch (e: Exception) { JSONObject().put("ok", false).put("error", e.message ?: "Discord sign-in failed").toString() }
        @JavascriptInterface fun discordProfile(): String = try {
            var token = discordToken() ?: throw IllegalStateException("No Discord session. Sign in first.")
            if (token.optLong("expires_at", 0) < System.currentTimeMillis()/1000 + 60) {
                val refresh = token.optString("refresh_token")
                if (refresh.isBlank()) throw IllegalStateException("Discord session expired. Sign in again.")
                val body = form(mapOf("client_id" to DISCORD_APP_ID, "grant_type" to "refresh_token", "refresh_token" to refresh))
                val (status, raw) = discordHttp("https://discord.com/api/v10/oauth2/token", "POST", body)
                if (status !in 200..299) throw IllegalStateException("Discord session refresh failed. Sign in again.")
                token = JSONObject(raw).put("expires_at", System.currentTimeMillis()/1000 + JSONObject(raw).optLong("expires_in", 604800))
                secureStore("discord.oauth_tokens", token.toString())
            }
            val (status, raw) = discordHttp("https://discord.com/api/v10/users/@me", "GET", bearer = token.getString("access_token"))
            if (status !in 200..299) throw IllegalStateException("Discord profile request failed (HTTP $status).")
            val profile = JSONObject(raw)
            JSONObject().put("ok", true).put("id", profile.optString("id")).put("username", profile.optString("username")).put("global_name", profile.optString("global_name")).put("avatar", profile.optString("avatar")).put("expires_at", token.optLong("expires_at")).toString()
        } catch (e: Exception) { JSONObject().put("ok", false).put("error", e.message ?: "Could not load Discord profile").toString() }
        @JavascriptInterface fun discordDisconnect(): String = try {
            val token = discordToken()
            if (token != null) {
                val access = token.optString("access_token")
                if (access.isNotBlank()) {
                    val body = form(mapOf("client_id" to DISCORD_APP_ID, "token" to access, "token_type_hint" to "access_token"))
                    try { discordHttp("https://discord.com/api/v10/oauth2/token/revoke", "POST", body) } catch (_: Exception) { }
                }
            }
            secureDelete("discord.oauth_tokens")
        } catch (_: Exception) { secureDelete("discord.oauth_tokens") }
        @JavascriptInterface fun openExternal(url:String):String = try {
            val u=Uri.parse(url); require(u.scheme=="https" || u.scheme=="http")
            startActivity(Intent(Intent.ACTION_VIEW,u).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)); "OK"
        } catch(e:Exception){"ERROR:"+e.javaClass.simpleName}
        private fun resolve(root:File,path:String):File { val f=File(root,path); require(f.canonicalPath.startsWith(root.canonicalPath+File.separator)); return f }
    }
}
