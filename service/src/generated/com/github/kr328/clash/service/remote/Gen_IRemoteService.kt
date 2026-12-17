// Generated for com.github.kr328.clash.service.remote.IRemoteService
@file:Suppress("NAME_SHADOWING", "UNUSED_VARIABLE", "UNNECESSARY_NOT_NULL_ASSERTION",
    "UNUSED_PARAMETER")

package com.github.kr328.clash.service.remote

import android.os.Binder
import android.os.IBinder
import android.os.Parcel
import kotlin.Boolean
import kotlin.Int
import kotlin.String
import kotlin.Suppress
import kotlin.jvm.JvmStatic
import kotlin.reflect.KClass

public open class IRemoteServiceDelegate(
  impl: IRemoteService
) : Binder(), IRemoteService by impl {
  public override fun getInterfaceDescriptor(): String? = DESCRIPTOR

  public override fun onTransact(
    code: Int,
    `data`: Parcel,
    reply: Parcel?,
    flags: Int
  ): Boolean {
    when (code) {
      TRANSACTION_clash -> {
        reply ?: return false
        `data`.enforceInterface(DESCRIPTOR)
        val _result: IClashManager = clash()
        reply.writeNoException()
        reply.writeStrongBinder(_result.wrap())
      }
      TRANSACTION_profile -> {
        reply ?: return false
        `data`.enforceInterface(DESCRIPTOR)
        val _result: IProfileManager = profile()
        reply.writeNoException()
        reply.writeStrongBinder(_result.wrap())
      }
      else -> {
        return super.onTransact(code, data, reply, flags)
      }
    }
    return true
  }

  public companion object {
    @JvmStatic
    public val DESCRIPTOR: String = "com.github.kr328.clash.service.remote.IRemoteService"

    @JvmStatic
    public val TRANSACTION_clash: Int = IBinder.FIRST_CALL_TRANSACTION + 0

    @JvmStatic
    public val TRANSACTION_profile: Int = IBinder.FIRST_CALL_TRANSACTION + 1
  }
}

public class IRemoteServiceProxy(
  public val remote: IBinder
) : IRemoteService {
  public override fun clash(): IClashManager {
    val `data` = Parcel.obtain()
    val `reply` = Parcel.obtain()
    return try {
      `data`.writeInterfaceToken(IRemoteServiceDelegate.DESCRIPTOR)
      remote.transact(IRemoteServiceDelegate.TRANSACTION_clash, `data`, reply, 0)
      reply.readException()
      val _result: IClashManager = reply.readStrongBinder()!!.unwrap(IClashManager::class)
      _result
    } finally {
      data.recycle()
      reply.recycle()
    }
  }

  public override fun profile(): IProfileManager {
    val `data` = Parcel.obtain()
    val `reply` = Parcel.obtain()
    return try {
      `data`.writeInterfaceToken(IRemoteServiceDelegate.DESCRIPTOR)
      remote.transact(IRemoteServiceDelegate.TRANSACTION_profile, `data`, reply, 0)
      reply.readException()
      val _result: IProfileManager = reply.readStrongBinder()!!.unwrap(IProfileManager::class)
      _result
    } finally {
      data.recycle()
      reply.recycle()
    }
  }
}

public fun IRemoteService.wrap(): IBinder {
  if (this is IBinder) {
    return this
  } else {
    return IRemoteServiceDelegate(this)
  }
}

public fun IBinder.unwrap(c: KClass<IRemoteService>): IRemoteService {
  if (this is IRemoteService) {
    return this
  } else {
    return IRemoteServiceProxy(this)
  }
}
