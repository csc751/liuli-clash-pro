// Generated for com.github.kr328.clash.service.remote.ILogObserver
@file:Suppress("NAME_SHADOWING", "UNUSED_VARIABLE", "UNNECESSARY_NOT_NULL_ASSERTION",
    "UNUSED_PARAMETER")

package com.github.kr328.clash.service.remote

import android.os.Binder
import android.os.IBinder
import android.os.Parcel
import com.github.kr328.clash.core.model.LogMessage
import kotlin.Boolean
import kotlin.Int
import kotlin.String
import kotlin.Suppress
import kotlin.Unit
import kotlin.jvm.JvmStatic
import kotlin.reflect.KClass

public open class ILogObserverDelegate(
  impl: ILogObserver
) : Binder(), ILogObserver by impl {
  public override fun getInterfaceDescriptor(): String? = DESCRIPTOR

  public override fun onTransact(
    code: Int,
    `data`: Parcel,
    reply: Parcel?,
    flags: Int
  ): Boolean {
    when (code) {
      TRANSACTION_newItem -> {
        reply ?: return false
        `data`.enforceInterface(DESCRIPTOR)
        val log: LogMessage = LogMessage.CREATOR.createFromParcel(`data`)!!
        val _result: Unit = newItem(log)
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
    public val DESCRIPTOR: String = "com.github.kr328.clash.service.remote.ILogObserver"

    @JvmStatic
    public val TRANSACTION_newItem: Int = IBinder.FIRST_CALL_TRANSACTION + 0
  }
}

public class ILogObserverProxy(
  public val remote: IBinder
) : ILogObserver {
  public override fun newItem(log: LogMessage): Unit {
    val `data` = Parcel.obtain()
    val `reply` = Parcel.obtain()
    return try {
      `data`.writeInterfaceToken(ILogObserverDelegate.DESCRIPTOR)
      log.writeToParcel(`data`, 0)
      remote.transact(ILogObserverDelegate.TRANSACTION_newItem, `data`, reply, 0)
      reply.readException()
      val _result: Unit = Unit
      _result
    } finally {
      data.recycle()
      reply.recycle()
    }
  }
}

public fun ILogObserver.wrap(): IBinder {
  if (this is IBinder) {
    return this
  } else {
    return ILogObserverDelegate(this)
  }
}

public fun IBinder.unwrap(c: KClass<ILogObserver>): ILogObserver {
  if (this is ILogObserver) {
    return this
  } else {
    return ILogObserverProxy(this)
  }
}
