// Generated for com.github.kr328.clash.service.remote.IFetchObserver
@file:Suppress("NAME_SHADOWING", "UNUSED_VARIABLE", "UNNECESSARY_NOT_NULL_ASSERTION",
    "UNUSED_PARAMETER")

package com.github.kr328.clash.service.remote

import android.os.Binder
import android.os.IBinder
import android.os.Parcel
import com.github.kr328.clash.core.model.FetchStatus
import kotlin.Boolean
import kotlin.Int
import kotlin.String
import kotlin.Suppress
import kotlin.Unit
import kotlin.jvm.JvmStatic
import kotlin.reflect.KClass

public open class IFetchObserverDelegate(
  impl: IFetchObserver
) : Binder(), IFetchObserver by impl {
  public override fun getInterfaceDescriptor(): String? = DESCRIPTOR

  public override fun onTransact(
    code: Int,
    `data`: Parcel,
    reply: Parcel?,
    flags: Int
  ): Boolean {
    when (code) {
      TRANSACTION_updateStatus -> {
        reply ?: return false
        `data`.enforceInterface(DESCRIPTOR)
        val status: FetchStatus = FetchStatus.CREATOR.createFromParcel(`data`)!!
        val _result: Unit = updateStatus(status)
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
    public val DESCRIPTOR: String = "com.github.kr328.clash.service.remote.IFetchObserver"

    @JvmStatic
    public val TRANSACTION_updateStatus: Int = IBinder.FIRST_CALL_TRANSACTION + 0
  }
}

public class IFetchObserverProxy(
  public val remote: IBinder
) : IFetchObserver {
  public override fun updateStatus(status: FetchStatus): Unit {
    val `data` = Parcel.obtain()
    val `reply` = Parcel.obtain()
    return try {
      `data`.writeInterfaceToken(IFetchObserverDelegate.DESCRIPTOR)
      status.writeToParcel(`data`, 0)
      remote.transact(IFetchObserverDelegate.TRANSACTION_updateStatus, `data`, reply, 0)
      reply.readException()
      val _result: Unit = Unit
      _result
    } finally {
      data.recycle()
      reply.recycle()
    }
  }
}

public fun IFetchObserver.wrap(): IBinder {
  if (this is IBinder) {
    return this
  } else {
    return IFetchObserverDelegate(this)
  }
}

public fun IBinder.unwrap(c: KClass<IFetchObserver>): IFetchObserver {
  if (this is IFetchObserver) {
    return this
  } else {
    return IFetchObserverProxy(this)
  }
}
