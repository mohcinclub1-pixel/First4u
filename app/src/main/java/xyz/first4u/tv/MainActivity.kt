package xyz.first4u.tv

import android.content.res.ColorStateList
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.graphics.Bitmap
import android.graphics.Color
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.os.Bundle
import android.provider.Settings
import android.view.Gravity
import android.view.View
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import androidx.media3.common.MediaItem
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.ui.PlayerView
import com.google.zxing.BarcodeFormat
import com.google.zxing.MultiFormatWriter
import com.google.zxing.common.BitMatrix
import java.net.Inet4Address
import java.net.HttpURLConnection
import java.net.URL
import java.security.MessageDigest
import kotlin.concurrent.thread

class MainActivity : AppCompatActivity() {
 private lateinit var root: LinearLayout
 private var player: ExoPlayer? = null
 private val prefs by lazy { getSharedPreferences("first4u", MODE_PRIVATE) }
 private val blue = Color.rgb(0,140,255)
 private val white = Color.WHITE
 private val deviceId by lazy {
  val id = Settings.Secure.getString(contentResolver, Settings.Secure.ANDROID_ID) ?: "unknown"
  "F4U-" + MessageDigest.getInstance("SHA-256").digest(id.toByteArray()).take(6).joinToString("") { "%02X".format(it) }
 }
 private fun localIpv4Address(): String? {
  val connectivity = getSystemService(ConnectivityManager::class.java)
  val network = connectivity.activeNetwork ?: return null
  val capabilities = connectivity.getNetworkCapabilities(network) ?: return null
  if (!capabilities.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) &&
      !capabilities.hasTransport(NetworkCapabilities.TRANSPORT_ETHERNET)) return null
  return connectivity.getLinkProperties(network)?.linkAddresses
   ?.asSequence()
   ?.map { it.address }
   ?.filterIsInstance<Inet4Address>()
   ?.firstOrNull { !it.isLoopbackAddress && !it.isLinkLocalAddress }
   ?.hostAddress
 }
 override fun onCreate(savedInstanceState: Bundle?) { super.onCreate(savedInstanceState); home() }
 private fun init(title: String) {
  player?.release(); player=null
  root=LinearLayout(this).apply { orientation=LinearLayout.VERTICAL; setPadding(35,22,35,20); setBackgroundColor(Color.rgb(8,18,37)) }
  val scroll=ScrollView(this).apply { isFillViewport=true; addView(root) }; setContentView(scroll)
  text("FIRST4U PRO    /    $title",28,blue)
 }
 private fun text(s:String,size:Int=19,color:Int=white): TextView = TextView(this).apply {
  this.text=s; textSize=size.toFloat();setTextColor(color);setPadding(0,12,0,12);if(size>=25)setTypeface(null,Typeface.BOLD);root.addView(this)
 }
 private fun button(label:String, action:()->Unit) { Button(this).apply { text=label; isAllCaps=false; textSize=20f; isFocusable=true; setTextColor(Color.WHITE)
   backgroundTintList=ColorStateList.valueOf(Color.rgb(14,49,91))
   setPadding(18,14,18,14)
   val lp=LinearLayout.LayoutParams(-1,-2);lp.setMargins(0,7,0,7);layoutParams=lp
   setOnFocusChangeListener { _, focused -> backgroundTintList=ColorStateList.valueOf(if(focused) blue else Color.rgb(14,49,91)) }
   setOnClickListener{action()};root.addView(this) } }
 private fun field(hint:String, value:String=""):EditText = EditText(this).apply { this.hint=hint;setText(value);setSingleLine(true);setTextColor(white);setHintTextColor(Color.LTGRAY);root.addView(this) }
 private fun home() { init("Dashboard")
  text("Your entertainment, your screen.",27)
  text("ANDROID TV  •  Electric Blue Edition",16,Color.LTGRAY)
  button("📺   LIVE TV   /   M3U") { playlist() }
  button("🎬   MOVIES & SERIES") { info("Movies & Series", "Catalog navigation will be enabled when the selected provider integration is ready.") }
  button("🔗   XTREAM CODES") { xtream() }
  button("📡   STALKER / MINISTRA") { portal() }
  button("📱   LOCAL SETUP / QR") { localSetup() }
  button("🔐   ONLINE ACTIVATION") { activation() }
  button("⚙   SETTINGS") { info("Settings", "First4u Pro V2 preview. Licensed playback only.") }
 }
 private fun info(title:String,body:String) {init(title);text(body);button("Back to dashboard"){home()} }
 private fun xtream() {init("Xtream Codes")
  val server=field("Server HTTPS URL",prefs.getString("xtream_server","")?:"")
  val username=field("Username",prefs.getString("xtream_user","")?:"")
  val password=field("Password","")
  button("Save profile") {if(!server.text.toString().startsWith("https://")) Toast.makeText(this,"HTTPS required",Toast.LENGTH_LONG).show() else {
   prefs.edit().putString("xtream_server",server.text.toString()).putString("xtream_user",username.text.toString()).apply()
   Toast.makeText(this,"Profile saved; Xtream login is not implemented yet",Toast.LENGTH_LONG).show()
  }}
  text("Xtream authentication and catalog loading are planned. Password is intentionally not stored in this preview.",16,Color.LTGRAY)
  button("Back"){home()}
 }
 private fun localSetup() {init("Local Setup")
  text("Configure playlists from your phone on the same Wi-Fi network.")
  text("Local web server and QR pairing are being developed; not active in this preview.",17,Color.LTGRAY)
  button("M3U configuration") {playlist()}
  button("Xtream configuration") {xtream()}
  button("Stalker configuration") {portal()}
  button("Back") {home()}
 }
 private fun activation() { init("Local Activation")
  val localIp=localIpv4Address()
  if(localIp==null) {
   text("Connect the TV to Wi-Fi or Ethernet to show its local IP address.",16,Color.LTGRAY)
  } else {
   text("Local IP: $localIp")
   text("Device code: $deviceId")
   text("Scan to read the local IP and device code.",16,Color.LTGRAY)
   val payload="IP: $localIp\nCODE: $deviceId"
   try {
    val matrix:BitMatrix=MultiFormatWriter().encode(payload,BarcodeFormat.QR_CODE,280,280)
    val bmp=Bitmap.createBitmap(280,280,Bitmap.Config.ARGB_8888)
    for(y in 0 until 280)for(x in 0 until 280)bmp.setPixel(x,y,if(matrix[x,y])Color.BLACK else Color.WHITE)
    root.addView(ImageView(this).apply {setImageBitmap(bmp);layoutParams=LinearLayout.LayoutParams(300,300).apply {gravity=Gravity.CENTER_HORIZONTAL}})
   } catch(e:Exception) {text("QR unavailable: ${e.message}")}
  }
  text("This QR only shares the TV's local IP and device code; it does not activate a provider account.",16,Color.LTGRAY)
  button("Back") {home()}
 }
 private fun portal() {init("MAC / Portal");text("Stalker / Ministra profile",23);text("Virtual MAC (profile identifier):",16)
  val mac=field("00:1A:79:XX:XX:XX",prefs.getString("mac", "00:1A:79:00:00:00")?:"")
  val url=field("Portal URL (HTTPS)",prefs.getString("portal", "")?:"")
  button("Save portal settings") {
   if(!url.text.toString().startsWith("https://")) {Toast.makeText(this,"HTTPS URL required",Toast.LENGTH_LONG).show()}
   else {prefs.edit().putString("mac",mac.text.toString()).putString("portal",url.text.toString()).apply();Toast.makeText(this,"Saved. Portal login not implemented in V1.",Toast.LENGTH_LONG).show()}
  }
  text("Note: MAC/Portal authentication needs an authorized, protocol-specific integration. This screen saves configuration only.",16,Color.LTGRAY)
  button("Back") {home()}
 }
 private fun playlist() {init("M3U Playlist");val url=field("HTTPS M3U URL",prefs.getString("m3u","")?:"")
  button("Load channels") {val input=url.text.toString().trim();if(!input.startsWith("https://")){Toast.makeText(this,"Enter an HTTPS URL",Toast.LENGTH_LONG).show();return@button}
   prefs.edit().putString("m3u",input).apply();text("Loading playlist...",16)
   thread { try {val conn=URL(input).openConnection() as HttpURLConnection;conn.connectTimeout=10000;conn.readTimeout=15000;conn.instanceFollowRedirects=false
    if(conn.responseCode !in 200..299)error("HTTP ${conn.responseCode}")
    val body=conn.inputStream.bufferedReader().use {it.readText().take(2_000_000)};conn.disconnect()
    val channels=parseM3u(body);runOnUiThread {showChannels(channels)}
   }catch(e:Exception){runOnUiThread{Toast.makeText(this,"Load failed: ${e.message}",Toast.LENGTH_LONG).show()}} }
  };button("Back") {home()}
 }
 private fun parseM3u(body:String):List<Pair<String,String>> {val result=mutableListOf<Pair<String,String>>();var title="Channel"
  for(line in body.lineSequence().map{it.trim()}) {if(line.startsWith("#EXTINF"))title=line.substringAfterLast(",","Channel").take(120)
   else if(line.startsWith("https://") || line.startsWith("http://")) {result.add(title to line);title="Channel";if(result.size>=2000)break}}
  return result
 }
 private fun showChannels(channels:List<Pair<String,String>>) {init("Live TV · ${channels.size} channels")
  if(channels.isEmpty())text("No channels found. Check your M3U playlist.")
  channels.take(300).forEach { (name,url)->button(name){play(name,url)} }
  if(channels.size>300)text("Showing first 300 channels. Category filtering is planned for V2.")
  button("Back") {playlist()}
 }
 private fun play(name:String,url:String) {init(name)
  val view=PlayerView(this).apply {layoutParams=LinearLayout.LayoutParams(-1,450);useController=true};root.addView(view)
  try {player=ExoPlayer.Builder(this).build().also {view.player=it;it.setMediaItem(MediaItem.fromUri(url));it.prepare();it.playWhenReady=true}}
  catch(e:Exception){text("Playback error: ${e.message}")}
  button("Back to playlist") {playlist()}
 }
 override fun onDestroy(){player?.release();player=null;super.onDestroy()}
 override fun onBackPressed(){home()}
}
