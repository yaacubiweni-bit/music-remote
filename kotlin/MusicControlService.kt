
     1 package com.example.musicremote
     2
     3 import android.app.Notification
     4 import android.app.NotificationChannel
     5 import android.app.NotificationManager
     6 import android.app.PendingIntent
     7 import android.app.Service
     8 import android.content.Context
     9 import android.content.Intent
    10 import android.media.AudioManager
    11 import android.media.session.MediaSession
    12 import android.media.session.PlaybackState
    13 import android.os.Build
    14 import android.os.IBinder
    15 import android.util.Log
    16 import androidx.core.app.NotificationCompat
    17 import org.json.JSONObject
    18
    19 class MusicControlService : Service() {
    20
    21     private lateinit var mediaSession: MediaSessi
    22     private lateinit var audioManager: AudioManag
    23
    24     private val TAG = "MusicControlService"
    25     private val NOTIFICATION_CHANNEL_ID =
       "MusicControlChannel"
    26     private val NOTIFICATION_ID = 101
    27
    28     override fun onCreate() {
    29         super.onCreate()
    30         Log.d(TAG, "Service created")
    31
    32         audioManager =
       getSystemService(Context.AUDIO_SERVICE) as
       AudioManager
    33
    34         // Initialize MediaSession
    35         mediaSession = MediaSession(this,
       TAG).apply {
    36             setFlags(
    37
       MediaSession.FLAG_HANDLES_MEDIA_BUTTONS or
    38
       MediaSession.FLAG_HANDLES_TRANSPORT_CONTROLS
    39             )
    40             setPlaybackState(
    41                 PlaybackState.Builder()
    42
       .setState(PlaybackState.STATE_PAUSED, 0, 1.0f)
    43                     .setActions(
    44                         PlaybackState.ACTION_PLAY
       or
    45                         PlaybackState.ACTION_PAUS
       or
    46
       PlaybackState.ACTION_SKIP_TO_NEXT or
    47
       PlaybackState.ACTION_SKIP_TO_PREVIOUS
    48                     )
    49                     .build()
    50             )
    51             setCallback(mediaSessionCallback)
    52             isActive = true
    53         }
    54
    55         createNotificationChannel()
    56         startForeground(NOTIFICATION_ID,
       createNotification())
    57
    58         // TODO: Initialize your SAP receiver her
       to listen for Gear 3 commands
    59         // This would involve setting up a Samsun
       Accessory Protocol (SAP) connection
    60         // and a listener that would call
       handleIncomingCommand()
    61         Log.d(TAG, "SAP receiver initialization
       placeholder.")
    62     }
    63
    64     override fun onStartCommand(intent: Intent?,
       flags: Int, startId: Int): Int {
    65         Log.d(TAG, "Service started")
    66         return START_STICKY // Service will be
       restarted if killed
    67     }
    68
    69     override fun onDestroy() {
    70         super.onDestroy()
    71         Log.d(TAG, "Service destroyed")
    72         mediaSession.release()
    73         // TODO: Clean up SAP receiver here
    74     }
    75
    76     override fun onBind(intent: Intent?): IBinder
       {
    77         return null // Not providing binding for
       now
    78     }
    79
    80     private val mediaSessionCallback = object :
       MediaSession.Callback() {
    81         override fun onPlay() {
    82             super.onPlay()
    83             Log.d(TAG, "onPlay received")
    84             // Send play command to the active
       music player
    85
       audioManager.dispatchMediaKeyEvent(android.view.K
       Event(android.view.KeyEvent.ACTION_DOWN,
       android.view.KeyEvent.KEYCODE_MEDIA_PLAY))
    86
       audioManager.dispatchMediaKeyEvent(android.view.K
       Event(android.view.KeyEvent.ACTION_UP,
       android.view.KeyEvent.KEYCODE_MEDIA_PLAY))
    87             mediaSession.setPlaybackState(
    88                 PlaybackState.Builder()
    89
       .setState(PlaybackState.STATE_PLAYING, 0, 1.0f)
    90                     .build()
    91             )
    92         }
    93
    94         override fun onPause() {
    95             super.onPause()
    96             Log.d(TAG, "onPause received")
    97             // Send pause command
    98
       audioManager.dispatchMediaKeyEvent(android.view.K
       Event(android.view.KeyEvent.ACTION_DOWN,
       android.view.KeyEvent.KEYCODE_MEDIA_PAUSE))
    99
       audioManager.dispatchMediaKeyEvent(android.view.K
       Event(android.view.KeyEvent.ACTION_UP,
       android.view.KeyEvent.KEYCODE_MEDIA_PAUSE))
   100             mediaSession.setPlaybackState(
   101                 PlaybackState.Builder()
   102
       .setState(PlaybackState.STATE_PAUSED, 0, 1.0f)
   103                     .build()
   104             )
   105         }
   106
   107         override fun onSkipToNext() {
   108             super.onSkipToNext()
   109             Log.d(TAG, "onSkipToNext received")
   110
       audioManager.dispatchMediaKeyEvent(android.view.K
       Event(android.view.KeyEvent.ACTION_DOWN,
       android.view.KeyEvent.KEYCODE_MEDIA_NEXT))
   111
       audioManager.dispatchMediaKeyEvent(android.view.K
       Event(android.view.KeyEvent.ACTION_UP,
       android.view.KeyEvent.KEYCODE_MEDIA_NEXT))
   112         }
   113
   114         override fun onSkipToPrevious() {
   115             super.onSkipToPrevious()
   116             Log.d(TAG, "onSkipToPrevious received
   117
       audioManager.dispatchMediaKeyEvent(android.view.K
       Event(android.view.KeyEvent.ACTION_DOWN,
       android.view.KeyEvent.KEYCODE_MEDIA_PREVIOUS))
   118
       audioManager.dispatchMediaKeyEvent(android.view.K
       Event(android.view.KeyEvent.ACTION_UP,
       android.view.KeyEvent.KEYCODE_MEDIA_PREVIOUS))
   119         }
   120
   121         // Handle volume control - more direct wi
       AudioManager
   122         override fun onAdjustVolume(direction: In
       {
   123             super.onAdjustVolume(direction)
   124             Log.d(TAG, "onAdjustVolume received:
       $direction")
   125             if (direction ==
       AudioManager.ADJUST_RAISE) {
   126
       audioManager.adjustStreamVolume(AudioManager.STRE
       _MUSIC, AudioManager.ADJUST_RAISE,
       AudioManager.FLAG_SHOW_UI)
   127             } else if (direction ==
       AudioManager.ADJUST_LOWER) {
   128
       audioManager.adjustStreamVolume(AudioManager.STRE
       _MUSIC, AudioManager.ADJUST_LOWER,
       AudioManager.FLAG_SHOW_UI)
   129             }
   130         }
   131     }
   132
   133     // Function to handle incoming commands from
       the Gear 3
   134     fun handleIncomingCommand(commandJson: String
       {
   135         try {
   136             val jsonObject =
       JSONObject(commandJson)
   137             val command =
       jsonObject.getString("command")
   138             val action =
       jsonObject.optString("action", "") // Optional
       action for volume
   139
   140             when (command) {
   141                 "play_pause" -> {
   142                     if
       (mediaSession.controller.playbackState.state ==
       PlaybackState.STATE_PLAYING) {
   143
       mediaSessionCallback.onPause()
   144                     } else {
   145
       mediaSessionCallback.onPlay()
   146                     }
   147                 }
   148                 "next" ->
       mediaSessionCallback.onSkipToNext()
   149                 "previous" ->
       mediaSessionCallback.onSkipToPrevious()
   150                 "volume" -> {
   151                     when (action) {
   152                         "up" ->
       mediaSessionCallback.onAdjustVolume(AudioManager.
       JUST_RAISE)
   153                         "down" ->
       mediaSessionCallback.onAdjustVolume(AudioManager.
       JUST_LOWER)
   154                     }
   155                 }
   156                 else -> Log.w(TAG, "Unknown comma
       received: $command")
   157             }
   158         } catch (e: Exception) {
   159             Log.e(TAG, "Error parsing incoming
       command JSON: ${e.message}")
   160         }
   161     }
   162
   163     private fun createNotificationChannel() {
   164         if (Build.VERSION.SDK_INT >=
       Build.VERSION_CODES.O) {
   165             val serviceChannel =
       NotificationChannel(
   166                 NOTIFICATION_CHANNEL_ID,
   167                 "Music Control Service Channel",
   168                 NotificationManager.IMPORTANCE_LO
   169             )
   170             val manager =
       getSystemService(NotificationManager::class.java)
   171
       manager.createNotificationChannel(serviceChannel)
   172         }
   173     }
   174
   175     private fun createNotification(): Notificatio
       {
   176         val notificationIntent = Intent(this,
       MainActivity::class.java)
   177         val pendingIntent =
       PendingIntent.getActivity(
   178             this,
   179             0,
   180             notificationIntent,
   181             PendingIntent.FLAG_IMMUTABLE // Use
       FLAG_IMMUTABLE with Android S and above
   182         )
   183
   184         return NotificationCompat.Builder(this,
       NOTIFICATION_CHANNEL_ID)
   185             .setContentTitle("Music Control
       Active")
   186             .setContentText("Listening for comman
       from Gear 3")
   187
       .setSmallIcon(R.drawable.ic_launcher_foreground)
       Replace with your app icon
   188             .setContentIntent(pendingIntent)
   189             .build()
   190     }
   191
