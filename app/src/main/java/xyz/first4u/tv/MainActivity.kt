package xyz.first4u.tv

import android.graphics.Bitmap
import android.graphics.Color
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
import java.net.HttpURLConnection
import java.net.URL
import java.security.MessageDigest
import kotlin.concurrent.thread

class MainActivity : AppCompatActivity() {
 private lateinit var root: LinearLayout
 private var player: ExoPlayer? = null
 private val prefs by lazy { getSharedPreferences("first4u", MODE_PRIVATE) }
 private val blue = Color.rgb(53,180,255)
 private val white = Color.WHITE
 private val deviceId by lazy {
  val id = Settings.Secure.getString(contentResolver, Settings.Secure.ANDROID_ID) ?: "unknown"
  "F4U-" + MessageDigest.getInstance("SHA-256").digest(id.toByteArray()).take(6).joinToString("") { "%02X".format(it) }
 }
 override fun onCreate(savedInstanceState: Bundle?) { super.onCreate(savedInstanceState); home() }
 private fun init(title: String) {
  player?.release(); player=null
  root=LinearLayout(this).apply { orientation=LinearLayout.VERTICAL; setPadding(35,22,35,20); setBackgroundColor(Color.rgb(8,18,37)) }
 val scroll=ScrollView(this).apply { isFillViewport=true; addView(root) }; setContentView(scroll)
  text("FIRST4U   /   $title",28,blue)
 }
 private fun text(s:String,size:Int=19,color:Int=white): TextView = TextView(this).apply {
  this.text=s; textSize=size.toFloat();setTextColor(color);setPadding(0,9,0,9);root.addView(this)
 }
 private fun button(label:String, action:()->Unit) { Button(this).apply { text=label; isAllCaps=false; textSize=18f; isFocusable=true; setOnClickListener{action()};root.addView(this) } }
 private fun field(hint:String, value:String=""):EditText = EditText(this).apply { this.hint=hint;setText(value);setSingleLine(true);setTextColor(white);setHintTextColor(Color.LTGRAY);root.addView(this) }
 private fun home() { init("Android TV"); text("Welcome to First4u",25);text("Private IPTV player · No channels included",16,Color.LTGRAY)
  button("Live TV / M3U playlist") { playlist() };button("Activation QR / Device ID") { activation() };button("MAC + Portal settings") { portal() };button("About") { init("About");text("First4u V1 • M3U playback supported. Portal protocol and licensing server are not yet implemented.");button("Back") { home() } }
 }
 private fun activation() { init("Activation");text("Device ID: $deviceId");text("Scan with your phone to open the First4u activation page.",16)
  val url="https://first4u.xyz/activate?device=$deviceId"
  try { val matrix:BitMatrix=MultiFormatWriter().encode(url,BarcodeFormat.QR_CODE,280,280)
   val bmp=Bitmap.createBitmap(280,280,Bitmap.Config.ARGB_8888)
   for(y in 0 until 280)for(x in 0 until 280)bmp.setPixel(x,y,if(matrix[x,y])Color.BLACK else Color.WHITE)
   root.addView(ImageView(this).apply {setImageBitmap(bmp);layoutParams=LinearLayout.LayoutParams(300,300).apply {gravity=Gravity.CENTER_HORIZONTAL}})
  } catch(e:Exception) {text("QR unavailable: ${e.message}")}
  text(url,15);text("Activation requires the future First4u backend. QR alone does not unlock the app.",16,Color.LTGRAY)
  button("Back") {home()}
 }
 private fun portal() {init("MAC / Portal");text("Virtual MAC (profile identifier):",16)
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
