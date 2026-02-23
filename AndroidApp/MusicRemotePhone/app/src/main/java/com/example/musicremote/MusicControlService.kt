package com.example.musicremote

import android.content.Intent
import android.media.session.MediaController
import android.media.session.MediaSessionManager
import android.os.IBinder
import com.samsung.android.sdk.accessory.SAPeerAgent
import com.samsung.android.sdk.accessory.SASocket
import com.samsung.android.sdk.accessory.SAAgent
import java.io.IOException

class MusicControlService : SAAgent("MusicControlService", MusicControlProvider::class.java) {

    private var mConnectionHandler: MusicControlProvider? = null

    override fun onFindPeerAgentsResponse(peerAgents: Array<SAPeerAgent>?, result: Int) {}

    override fun onServiceConnectionResponse(peerAgent: SAPeerAgent?, socket: SASocket?, result: Int) {
        if (result == SAAgent.CONNECTION_SUCCESS) {
            if (socket != null) {
                mConnectionHandler = socket as MusicControlProvider
            }
        }
    }

    override fun onBind(intent: Intent?): IBinder? {
        return null
    }

    inner class MusicControlProvider : SASocket("MusicControlProvider") {
        override fun onReceive(channelId: Int, data: ByteArray) {
            val command = String(data)
            // You would get the MediaController here and send commands
            // For now, we'll just log the command
            println("Received command: \$command")
        }

        override fun onError(channelId: Int, errorString: String, error: Int) {}

        override fun onServiceConnectionLost(reason: Int) {
            mConnectionHandler = null
        }
    }
}
