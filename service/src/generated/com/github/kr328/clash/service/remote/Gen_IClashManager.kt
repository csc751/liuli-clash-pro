// Generated for com.github.kr328.clash.service.remote.IClashManager
@file:Suppress("NAME_SHADOWING", "UNUSED_VARIABLE", "UNNECESSARY_NOT_NULL_ASSERTION",
    "UNUSED_PARAMETER")

package com.github.kr328.clash.service.remote

import android.os.Binder
import android.os.IBinder
import android.os.Parcel
import com.github.kr328.clash.core.Clash
import com.github.kr328.clash.core.model.ConfigurationOverride
import com.github.kr328.clash.core.model.Provider
import com.github.kr328.clash.core.model.ProviderList
import com.github.kr328.clash.core.model.ProxyGroup
import com.github.kr328.clash.core.model.ProxySort
import com.github.kr328.clash.core.model.TunnelState
import com.github.kr328.clash.core.model.UiConfiguration
import com.github.kr328.kaidl.suspendTransact
import com.github.kr328.kaidl.suspendTransaction
import kotlin.Boolean
import kotlin.Int
import kotlin.Long
import kotlin.String
import kotlin.Suppress
import kotlin.Unit
import kotlin.collections.List
import kotlin.collections.forEach
import kotlin.jvm.JvmStatic
import kotlin.reflect.KClass

public open class IClashManagerDelegate(
  impl: IClashManager
) : Binder(), IClashManager by impl {
  public override fun getInterfaceDescriptor(): String? = DESCRIPTOR

  public override fun onTransact(
    code: Int,
    `data`: Parcel,
    reply: Parcel?,
    flags: Int
  ): Boolean {
    when (code) {
      TRANSACTION_queryTunnelState -> {
        reply ?: return false
        `data`.enforceInterface(DESCRIPTOR)
        val _result: TunnelState = queryTunnelState()
        reply.writeNoException()
        _result.writeToParcel(reply, 0)
      }
      TRANSACTION_queryTrafficTotal -> {
        reply ?: return false
        `data`.enforceInterface(DESCRIPTOR)
        val _result: Long = queryTrafficTotal()
        reply.writeNoException()
        reply.writeLong(_result)
      }
      TRANSACTION_queryProxyGroupNames -> {
        reply ?: return false
        `data`.enforceInterface(DESCRIPTOR)
        val excludeNotSelectable: Boolean = `data`.readInt() != 0
        val _result: List<String> = queryProxyGroupNames(excludeNotSelectable)
        reply.writeNoException()
        reply.writeInt(_result.size)
        _result.forEach {
          reply.writeString(it)
        }
      }
      TRANSACTION_queryProxyGroup -> {
        reply ?: return false
        `data`.enforceInterface(DESCRIPTOR)
        val name: String = `data`.readString()!!
        val proxySort: ProxySort = ProxySort.values()[`data`.readInt()]
        val _result: ProxyGroup = queryProxyGroup(name, proxySort)
        reply.writeNoException()
        _result.writeToParcel(reply, 0)
      }
      TRANSACTION_queryConfiguration -> {
        reply ?: return false
        `data`.enforceInterface(DESCRIPTOR)
        val _result: UiConfiguration = queryConfiguration()
        reply.writeNoException()
        _result.writeToParcel(reply, 0)
      }
      TRANSACTION_queryProviders -> {
        reply ?: return false
        `data`.enforceInterface(DESCRIPTOR)
        val _result: ProviderList = queryProviders()
        reply.writeNoException()
        _result.writeToParcel(reply, 0)
      }
      TRANSACTION_patchSelector -> {
        reply ?: return false
        `data`.enforceInterface(DESCRIPTOR)
        val group: String = `data`.readString()!!
        val name: String = `data`.readString()!!
        val _result: Boolean = patchSelector(group, name)
        reply.writeNoException()
        reply.writeInt(if (_result) 1 else 0)
      }
      TRANSACTION_healthCheck -> {
        reply ?: return false
        `data`.enforceInterface(DESCRIPTOR)
        val group: String = `data`.readString()!!
        suspendTransaction(data, reply) {
          reply -> 
          val _result: Unit = healthCheck(group)
          reply.writeNoException()
        }
      }
      TRANSACTION_updateProvider -> {
        reply ?: return false
        `data`.enforceInterface(DESCRIPTOR)
        val type: Provider.Type = Provider.Type.values()[`data`.readInt()]
        val name: String = `data`.readString()!!
        suspendTransaction(data, reply) {
          reply -> 
          val _result: Unit = updateProvider(type, name)
          reply.writeNoException()
        }
      }
      TRANSACTION_queryOverride -> {
        reply ?: return false
        `data`.enforceInterface(DESCRIPTOR)
        val slot: Clash.OverrideSlot = Clash.OverrideSlot.values()[`data`.readInt()]
        val _result: ConfigurationOverride = queryOverride(slot)
        reply.writeNoException()
        _result.writeToParcel(reply, 0)
      }
      TRANSACTION_patchOverride -> {
        reply ?: return false
        `data`.enforceInterface(DESCRIPTOR)
        val slot: Clash.OverrideSlot = Clash.OverrideSlot.values()[`data`.readInt()]
        val configuration: ConfigurationOverride =
            ConfigurationOverride.CREATOR.createFromParcel(`data`)!!
        val _result: Unit = patchOverride(slot, configuration)
        reply.writeNoException()
      }
      TRANSACTION_clearOverride -> {
        reply ?: return false
        `data`.enforceInterface(DESCRIPTOR)
        val slot: Clash.OverrideSlot = Clash.OverrideSlot.values()[`data`.readInt()]
        val _result: Unit = clearOverride(slot)
        reply.writeNoException()
      }
      TRANSACTION_setLogObserver -> {
        reply ?: return false
        `data`.enforceInterface(DESCRIPTOR)
        val observer: ILogObserver? = if (`data`.readInt() != 0) {
          `data`.readStrongBinder()!!.unwrap(ILogObserver::class)
        } else {
          null
        }
        val _result: Unit = setLogObserver(observer)
        reply.writeNoException()
      }
      else -> {
        return super.onTransact(code, data, reply, flags)
      }
    }
    return true
  }

  public companion object {
    @JvmStatic
    public val DESCRIPTOR: String = "com.github.kr328.clash.service.remote.IClashManager"

    @JvmStatic
    public val TRANSACTION_queryTunnelState: Int = IBinder.FIRST_CALL_TRANSACTION + 0

    @JvmStatic
    public val TRANSACTION_queryTrafficTotal: Int = IBinder.FIRST_CALL_TRANSACTION + 1

    @JvmStatic
    public val TRANSACTION_queryProxyGroupNames: Int = IBinder.FIRST_CALL_TRANSACTION + 2

    @JvmStatic
    public val TRANSACTION_queryProxyGroup: Int = IBinder.FIRST_CALL_TRANSACTION + 3

    @JvmStatic
    public val TRANSACTION_queryConfiguration: Int = IBinder.FIRST_CALL_TRANSACTION + 4

    @JvmStatic
    public val TRANSACTION_queryProviders: Int = IBinder.FIRST_CALL_TRANSACTION + 5

    @JvmStatic
    public val TRANSACTION_patchSelector: Int = IBinder.FIRST_CALL_TRANSACTION + 6

    @JvmStatic
    public val TRANSACTION_healthCheck: Int = IBinder.FIRST_CALL_TRANSACTION + 7

    @JvmStatic
    public val TRANSACTION_updateProvider: Int = IBinder.FIRST_CALL_TRANSACTION + 8

    @JvmStatic
    public val TRANSACTION_queryOverride: Int = IBinder.FIRST_CALL_TRANSACTION + 9

    @JvmStatic
    public val TRANSACTION_patchOverride: Int = IBinder.FIRST_CALL_TRANSACTION + 10

    @JvmStatic
    public val TRANSACTION_clearOverride: Int = IBinder.FIRST_CALL_TRANSACTION + 11

    @JvmStatic
    public val TRANSACTION_setLogObserver: Int = IBinder.FIRST_CALL_TRANSACTION + 12
  }
}

public class IClashManagerProxy(
  public val remote: IBinder
) : IClashManager {
  public override fun queryTunnelState(): TunnelState {
    val `data` = Parcel.obtain()
    val `reply` = Parcel.obtain()
    return try {
      `data`.writeInterfaceToken(IClashManagerDelegate.DESCRIPTOR)
      remote.transact(IClashManagerDelegate.TRANSACTION_queryTunnelState, `data`, reply, 0)
      reply.readException()
      val _result: TunnelState = TunnelState.CREATOR.createFromParcel(reply)!!
      _result
    } finally {
      data.recycle()
      reply.recycle()
    }
  }

  public override fun queryTrafficTotal(): Long {
    val `data` = Parcel.obtain()
    val `reply` = Parcel.obtain()
    return try {
      `data`.writeInterfaceToken(IClashManagerDelegate.DESCRIPTOR)
      remote.transact(IClashManagerDelegate.TRANSACTION_queryTrafficTotal, `data`, reply, 0)
      reply.readException()
      val _result: Long = reply.readLong()
      _result
    } finally {
      data.recycle()
      reply.recycle()
    }
  }

  public override fun queryProxyGroupNames(excludeNotSelectable: Boolean): List<String> {
    val `data` = Parcel.obtain()
    val `reply` = Parcel.obtain()
    return try {
      `data`.writeInterfaceToken(IClashManagerDelegate.DESCRIPTOR)
      `data`.writeInt(if (excludeNotSelectable) 1 else 0)
      remote.transact(IClashManagerDelegate.TRANSACTION_queryProxyGroupNames, `data`, reply, 0)
      reply.readException()
      val _result: List<String> = List<String>(reply.readInt()) {
        reply.readString()!!
      }
      _result
    } finally {
      data.recycle()
      reply.recycle()
    }
  }

  public override fun queryProxyGroup(name: String, proxySort: ProxySort): ProxyGroup {
    val `data` = Parcel.obtain()
    val `reply` = Parcel.obtain()
    return try {
      `data`.writeInterfaceToken(IClashManagerDelegate.DESCRIPTOR)
      `data`.writeString(name)
      `data`.writeInt(proxySort.ordinal)
      remote.transact(IClashManagerDelegate.TRANSACTION_queryProxyGroup, `data`, reply, 0)
      reply.readException()
      val _result: ProxyGroup = ProxyGroup.CREATOR.createFromParcel(reply)!!
      _result
    } finally {
      data.recycle()
      reply.recycle()
    }
  }

  public override fun queryConfiguration(): UiConfiguration {
    val `data` = Parcel.obtain()
    val `reply` = Parcel.obtain()
    return try {
      `data`.writeInterfaceToken(IClashManagerDelegate.DESCRIPTOR)
      remote.transact(IClashManagerDelegate.TRANSACTION_queryConfiguration, `data`, reply, 0)
      reply.readException()
      val _result: UiConfiguration = UiConfiguration.CREATOR.createFromParcel(reply)!!
      _result
    } finally {
      data.recycle()
      reply.recycle()
    }
  }

  public override fun queryProviders(): ProviderList {
    val `data` = Parcel.obtain()
    val `reply` = Parcel.obtain()
    return try {
      `data`.writeInterfaceToken(IClashManagerDelegate.DESCRIPTOR)
      remote.transact(IClashManagerDelegate.TRANSACTION_queryProviders, `data`, reply, 0)
      reply.readException()
      val _result: ProviderList = ProviderList.CREATOR.createFromParcel(reply)!!
      _result
    } finally {
      data.recycle()
      reply.recycle()
    }
  }

  public override fun patchSelector(group: String, name: String): Boolean {
    val `data` = Parcel.obtain()
    val `reply` = Parcel.obtain()
    return try {
      `data`.writeInterfaceToken(IClashManagerDelegate.DESCRIPTOR)
      `data`.writeString(group)
      `data`.writeString(name)
      remote.transact(IClashManagerDelegate.TRANSACTION_patchSelector, `data`, reply, 0)
      reply.readException()
      val _result: Boolean = reply.readInt() != 0
      _result
    } finally {
      data.recycle()
      reply.recycle()
    }
  }

  public override suspend fun healthCheck(group: String): Unit {
    val `data` = Parcel.obtain()
    val `reply` = Parcel.obtain()
    return try {
      `data`.writeInterfaceToken(IClashManagerDelegate.DESCRIPTOR)
      `data`.writeString(group)
      remote.suspendTransact(IClashManagerDelegate.TRANSACTION_healthCheck, `data`, reply)
      reply.readException()
      val _result: Unit = Unit
      _result
    } finally {
      data.recycle()
      reply.recycle()
    }
  }

  public override suspend fun updateProvider(type: Provider.Type, name: String): Unit {
    val `data` = Parcel.obtain()
    val `reply` = Parcel.obtain()
    return try {
      `data`.writeInterfaceToken(IClashManagerDelegate.DESCRIPTOR)
      `data`.writeInt(type.ordinal)
      `data`.writeString(name)
      remote.suspendTransact(IClashManagerDelegate.TRANSACTION_updateProvider, `data`, reply)
      reply.readException()
      val _result: Unit = Unit
      _result
    } finally {
      data.recycle()
      reply.recycle()
    }
  }

  public override fun queryOverride(slot: Clash.OverrideSlot): ConfigurationOverride {
    val `data` = Parcel.obtain()
    val `reply` = Parcel.obtain()
    return try {
      `data`.writeInterfaceToken(IClashManagerDelegate.DESCRIPTOR)
      `data`.writeInt(slot.ordinal)
      remote.transact(IClashManagerDelegate.TRANSACTION_queryOverride, `data`, reply, 0)
      reply.readException()
      val _result: ConfigurationOverride = ConfigurationOverride.CREATOR.createFromParcel(reply)!!
      _result
    } finally {
      data.recycle()
      reply.recycle()
    }
  }

  public override fun patchOverride(slot: Clash.OverrideSlot, configuration: ConfigurationOverride):
      Unit {
    val `data` = Parcel.obtain()
    val `reply` = Parcel.obtain()
    return try {
      `data`.writeInterfaceToken(IClashManagerDelegate.DESCRIPTOR)
      `data`.writeInt(slot.ordinal)
      configuration.writeToParcel(`data`, 0)
      remote.transact(IClashManagerDelegate.TRANSACTION_patchOverride, `data`, reply, 0)
      reply.readException()
      val _result: Unit = Unit
      _result
    } finally {
      data.recycle()
      reply.recycle()
    }
  }

  public override fun clearOverride(slot: Clash.OverrideSlot): Unit {
    val `data` = Parcel.obtain()
    val `reply` = Parcel.obtain()
    return try {
      `data`.writeInterfaceToken(IClashManagerDelegate.DESCRIPTOR)
      `data`.writeInt(slot.ordinal)
      remote.transact(IClashManagerDelegate.TRANSACTION_clearOverride, `data`, reply, 0)
      reply.readException()
      val _result: Unit = Unit
      _result
    } finally {
      data.recycle()
      reply.recycle()
    }
  }

  public override fun setLogObserver(observer: ILogObserver?): Unit {
    val `data` = Parcel.obtain()
    val `reply` = Parcel.obtain()
    return try {
      `data`.writeInterfaceToken(IClashManagerDelegate.DESCRIPTOR)
      if (observer != null) {
        `data`.writeInt(1)
        `data`.writeStrongBinder(observer.wrap())
      } else {
        `data`.writeInt(0)
      }
      remote.transact(IClashManagerDelegate.TRANSACTION_setLogObserver, `data`, reply, 0)
      reply.readException()
      val _result: Unit = Unit
      _result
    } finally {
      data.recycle()
      reply.recycle()
    }
  }
}

public fun IClashManager.wrap(): IBinder {
  if (this is IBinder) {
    return this
  } else {
    return IClashManagerDelegate(this)
  }
}

public fun IBinder.unwrap(c: KClass<IClashManager>): IClashManager {
  if (this is IClashManager) {
    return this
  } else {
    return IClashManagerProxy(this)
  }
}
