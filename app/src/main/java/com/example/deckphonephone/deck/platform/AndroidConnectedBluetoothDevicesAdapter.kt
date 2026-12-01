package com.example.deckphonephone.deck.platform

import android.Manifest
import android.annotation.SuppressLint
import android.bluetooth.BluetoothA2dp
import android.bluetooth.BluetoothAdapter
import android.bluetooth.BluetoothDevice
import android.bluetooth.BluetoothHeadset
import android.bluetooth.BluetoothHearingAid
import android.bluetooth.BluetoothLeAudio
import android.bluetooth.BluetoothManager
import android.bluetooth.BluetoothProfile
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.content.ContextCompat
import com.example.deckphonephone.deck.application.ConnectedBluetoothDevice
import com.example.deckphonephone.deck.application.ConnectedBluetoothDevicesPort
import java.util.Locale
import java.util.concurrent.atomic.AtomicBoolean
import kotlinx.coroutines.CoroutineStart
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.launch

class AndroidConnectedBluetoothDevicesAdapter(
    private val context: Context,
) : ConnectedBluetoothDevicesPort {
    @SuppressLint("MissingPermission")
    override fun observeConnectedBluetoothDevices(): Flow<List<ConnectedBluetoothDevice>> {
        return callbackFlow {
            if (!hasBluetoothConnectPermission()) {
                trySend(emptyList())
                close()
                return@callbackFlow
            }

            val adapter = context.getSystemService(BluetoothManager::class.java)?.adapter
            val stateLock = Any()
            val isClosed = AtomicBoolean(false)
            val connectedByProfile = mutableMapOf<Int, List<ConnectedBluetoothDevice>>()
            val profileProxies = mutableMapOf<Int, BluetoothProfile>()
            val profileRefreshJobs = mutableMapOf<Int, Job>()

            fun emitConnectedDevices() {
                val snapshot = synchronized(stateLock) {
                    connectedByProfile.values
                        .flatten()
                        .distinctBy { it.address.uppercase(Locale.ROOT) }
                }
                trySend(snapshot)
            }

            fun refreshProfileAsync(profile: Int) {
                val refreshJob = launch(Dispatchers.IO, start = CoroutineStart.LAZY) {
                    val currentJob = coroutineContext[Job]
                    try {
                        if (isClosed.get()) return@launch
                        val proxy = synchronized(stateLock) { profileProxies[profile] }
                        val devices = connectedDevicesForProfile(
                            adapter = adapter,
                            profileProxy = proxy,
                        )
                        if (isClosed.get()) return@launch
                        val updated = synchronized(stateLock) {
                            if (isClosed.get() ||
                                profileRefreshJobs[profile] !== currentJob ||
                                profileProxies[profile] !== proxy
                            ) {
                                false
                            } else {
                                connectedByProfile[profile] = devices
                                true
                            }
                        }
                        if (updated) {
                            emitConnectedDevices()
                        }
                    } finally {
                        synchronized(stateLock) {
                            if (profileRefreshJobs[profile] === currentJob) {
                                profileRefreshJobs.remove(profile)
                            }
                        }
                    }
                }
                synchronized(stateLock) {
                    if (isClosed.get()) {
                        refreshJob.cancel()
                        return
                    }
                    profileRefreshJobs.remove(profile)?.cancel()
                    profileRefreshJobs[profile] = refreshJob
                }
                refreshJob.start()
            }

            fun refreshAllProfilesAsync() {
                val profiles = synchronized(stateLock) { profileProxies.keys.toList() }
                profiles.forEach(::refreshProfileAsync)
            }

            val listener = object : BluetoothProfile.ServiceListener {
                override fun onServiceConnected(profile: Int, proxy: BluetoothProfile) {
                    val (shouldCloseNewProxy, previousProxy) = synchronized(stateLock) {
                        if (isClosed.get()) {
                            true to null
                        } else {
                            false to profileProxies.put(profile, proxy)
                        }
                    }
                    if (shouldCloseNewProxy) {
                        runCatching { adapter?.closeProfileProxy(profile, proxy) }
                        return
                    }
                    if (previousProxy != null && previousProxy !== proxy) {
                        runCatching { adapter?.closeProfileProxy(profile, previousProxy) }
                    }
                    refreshProfileAsync(profile)
                }

                override fun onServiceDisconnected(profile: Int) {
                    synchronized(stateLock) {
                        profileRefreshJobs.remove(profile)?.cancel()
                        profileProxies.remove(profile)
                        connectedByProfile.remove(profile)
                    }
                    emitConnectedDevices()
                }
            }

            fun bindProfileProxies() {
                connectedProfiles().forEach { profile ->
                    val alreadyBound = synchronized(stateLock) { profileProxies.containsKey(profile) }
                    if (!alreadyBound) {
                        runCatching { adapter?.getProfileProxy(context, listener, profile) }
                    }
                }
            }

            bindProfileProxies()

            val receiver = object : BroadcastReceiver() {
                override fun onReceive(context: Context, intent: Intent) {
                    when (intent.action) {
                        BluetoothAdapter.ACTION_STATE_CHANGED -> {
                            val state = intent.getIntExtra(
                                BluetoothAdapter.EXTRA_STATE,
                                BluetoothAdapter.ERROR,
                            )
                            when (state) {
                                BluetoothAdapter.STATE_OFF,
                                BluetoothAdapter.STATE_TURNING_OFF -> {
                                    synchronized(stateLock) {
                                        profileRefreshJobs.values.forEach { it.cancel() }
                                        profileRefreshJobs.clear()
                                        connectedByProfile.clear()
                                    }
                                    emitConnectedDevices()
                                }

                                BluetoothAdapter.STATE_ON -> {
                                    bindProfileProxies()
                                    refreshAllProfilesAsync()
                                }
                            }
                        }

                        BluetoothAdapter.ACTION_CONNECTION_STATE_CHANGED,
                        BluetoothA2dp.ACTION_CONNECTION_STATE_CHANGED,
                        BluetoothHeadset.ACTION_CONNECTION_STATE_CHANGED,
                        BluetoothHearingAid.ACTION_CONNECTION_STATE_CHANGED,
                        BluetoothDevice.ACTION_ACL_CONNECTED,
                        BluetoothDevice.ACTION_ACL_DISCONNECTED -> {
                            refreshAllProfilesAsync()
                        }

                        else -> {
                            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
                                intent.action == BluetoothLeAudio.ACTION_LE_AUDIO_CONNECTION_STATE_CHANGED
                            ) {
                                refreshAllProfilesAsync()
                            }
                        }
                    }
                }
            }

            registerConnectionReceiver(receiver)
            emitConnectedDevices()

            awaitClose {
                isClosed.set(true)
                runCatching { context.unregisterReceiver(receiver) }
                val proxiesToClose = synchronized(stateLock) {
                    profileRefreshJobs.values.forEach { it.cancel() }
                    profileRefreshJobs.clear()
                    val copy = profileProxies.toMap()
                    profileProxies.clear()
                    connectedByProfile.clear()
                    copy
                }
                proxiesToClose.forEach { (profile, proxy) ->
                    runCatching { adapter?.closeProfileProxy(profile, proxy) }
                }
            }
        }.distinctUntilChanged()
    }

    @SuppressLint("MissingPermission")
    private fun connectedDevicesForProfile(
        adapter: BluetoothAdapter?,
        profileProxy: BluetoothProfile?,
    ): List<ConnectedBluetoothDevice> {
        if (profileProxy == null || !hasBluetoothConnectPermission()) return emptyList()

        return runCatching {
            val profileConnectedDevices = profileProxy.connectedDevices.orEmpty()
            val knownAddresses = profileConnectedDevices
                .mapNotNull { it.address?.uppercase(Locale.ROOT) }
                .toSet()
            val bondedConnectedDevices = adapter?.bondedDevices.orEmpty()
                .filter { device ->
                    val address = device.address?.uppercase(Locale.ROOT)
                    address != null &&
                        address !in knownAddresses &&
                        profileProxy.getConnectionState(device) == BluetoothProfile.STATE_CONNECTED
                }

            (profileConnectedDevices + bondedConnectedDevices)
                .mapNotNull { device -> device.toConnectedBluetoothDevice() }
                .distinctBy { it.address.uppercase(Locale.ROOT) }
        }.getOrDefault(emptyList())
    }

    @SuppressLint("MissingPermission")
    private fun BluetoothDevice.toConnectedBluetoothDevice(): ConnectedBluetoothDevice? {
        val address = address?.uppercase(Locale.ROOT) ?: return null
        return ConnectedBluetoothDevice(
            name = runCatching { name.orEmpty() }.getOrDefault(""),
            address = address,
        )
    }

    private fun connectedProfiles(): List<Int> {
        return buildList {
            add(BluetoothProfile.A2DP)
            add(BluetoothProfile.HEADSET)
            add(BluetoothProfile.HEARING_AID)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                add(BluetoothProfile.LE_AUDIO)
            }
        }
    }

    private fun hasBluetoothConnectPermission(): Boolean {
        return Build.VERSION.SDK_INT < Build.VERSION_CODES.S ||
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.BLUETOOTH_CONNECT,
            ) == PackageManager.PERMISSION_GRANTED
    }

    private fun registerConnectionReceiver(receiver: BroadcastReceiver) {
        val filter = IntentFilter().apply {
            addAction(BluetoothAdapter.ACTION_STATE_CHANGED)
            addAction(BluetoothAdapter.ACTION_CONNECTION_STATE_CHANGED)
            addAction(BluetoothA2dp.ACTION_CONNECTION_STATE_CHANGED)
            addAction(BluetoothHeadset.ACTION_CONNECTION_STATE_CHANGED)
            addAction(BluetoothHearingAid.ACTION_CONNECTION_STATE_CHANGED)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                addAction(BluetoothLeAudio.ACTION_LE_AUDIO_CONNECTION_STATE_CHANGED)
            }
            addAction(BluetoothDevice.ACTION_ACL_CONNECTED)
            addAction(BluetoothDevice.ACTION_ACL_DISCONNECTED)
        }

        ContextCompat.registerReceiver(
            context,
            receiver,
            filter,
            ContextCompat.RECEIVER_NOT_EXPORTED,
        )
    }
}
