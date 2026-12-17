// Generated for com.github.kr328.clash.service.remote.IProfileManager
@file:Suppress("NAME_SHADOWING", "UNUSED_VARIABLE", "UNNECESSARY_NOT_NULL_ASSERTION",
    "UNUSED_PARAMETER")

package com.github.kr328.clash.service.remote

import android.os.Binder
import android.os.IBinder
import android.os.Parcel
import com.github.kr328.clash.service.model.Profile
import com.github.kr328.kaidl.suspendTransact
import com.github.kr328.kaidl.suspendTransaction
import java.util.UUID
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

public open class IProfileManagerDelegate(
  impl: IProfileManager
) : Binder(), IProfileManager by impl {
  public override fun getInterfaceDescriptor(): String? = DESCRIPTOR

  public override fun onTransact(
    code: Int,
    `data`: Parcel,
    reply: Parcel?,
    flags: Int
  ): Boolean {
    when (code) {
      TRANSACTION_create -> {
        reply ?: return false
        `data`.enforceInterface(DESCRIPTOR)
        val type: Profile.Type = Profile.Type.values()[`data`.readInt()]
        val name: String = `data`.readString()!!
        val source: String = `data`.readString()!!
        val ageSecretKey: String? = if (`data`.readInt() != 0) {
          `data`.readString()!!
        } else {
          null
        }
        suspendTransaction(data, reply) {
          reply -> 
          val _result: UUID = create(type, name, source, ageSecretKey)
          reply.writeNoException()
          reply.writeSerializable(_result)
        }
      }
      TRANSACTION_clone -> {
        reply ?: return false
        `data`.enforceInterface(DESCRIPTOR)
        val uuid: UUID = `data`.readSerializable() as UUID
        suspendTransaction(data, reply) {
          reply -> 
          val _result: UUID = clone(uuid)
          reply.writeNoException()
          reply.writeSerializable(_result)
        }
      }
      TRANSACTION_commit -> {
        reply ?: return false
        `data`.enforceInterface(DESCRIPTOR)
        val uuid: UUID = `data`.readSerializable() as UUID
        val callback: IFetchObserver? = if (`data`.readInt() != 0) {
          `data`.readStrongBinder()!!.unwrap(IFetchObserver::class)
        } else {
          null
        }
        suspendTransaction(data, reply) {
          reply -> 
          val _result: Unit = commit(uuid, callback)
          reply.writeNoException()
        }
      }
      TRANSACTION_release -> {
        reply ?: return false
        `data`.enforceInterface(DESCRIPTOR)
        val uuid: UUID = `data`.readSerializable() as UUID
        suspendTransaction(data, reply) {
          reply -> 
          val _result: Unit = release(uuid)
          reply.writeNoException()
        }
      }
      TRANSACTION_delete -> {
        reply ?: return false
        `data`.enforceInterface(DESCRIPTOR)
        val uuid: UUID = `data`.readSerializable() as UUID
        suspendTransaction(data, reply) {
          reply -> 
          val _result: Unit = delete(uuid)
          reply.writeNoException()
        }
      }
      TRANSACTION_patch -> {
        reply ?: return false
        `data`.enforceInterface(DESCRIPTOR)
        val uuid: UUID = `data`.readSerializable() as UUID
        val name: String = `data`.readString()!!
        val source: String = `data`.readString()!!
        val interval: Long = `data`.readLong()
        val ageSecretKey: String? = if (`data`.readInt() != 0) {
          `data`.readString()!!
        } else {
          null
        }
        suspendTransaction(data, reply) {
          reply -> 
          val _result: Unit = patch(uuid, name, source, interval, ageSecretKey)
          reply.writeNoException()
        }
      }
      TRANSACTION_update -> {
        reply ?: return false
        `data`.enforceInterface(DESCRIPTOR)
        val uuid: UUID = `data`.readSerializable() as UUID
        suspendTransaction(data, reply) {
          reply -> 
          val _result: Unit = update(uuid)
          reply.writeNoException()
        }
      }
      TRANSACTION_queryByUUID -> {
        reply ?: return false
        `data`.enforceInterface(DESCRIPTOR)
        val uuid: UUID = `data`.readSerializable() as UUID
        suspendTransaction(data, reply) {
          reply -> 
          val _result: Profile? = queryByUUID(uuid)
          reply.writeNoException()
          if (_result != null) {
            reply.writeInt(1)
            _result.writeToParcel(reply, 0)
          } else {
            reply.writeInt(0)
          }
        }
      }
      TRANSACTION_queryAll -> {
        reply ?: return false
        `data`.enforceInterface(DESCRIPTOR)
        suspendTransaction(data, reply) {
          reply -> 
          val _result: List<Profile> = queryAll()
          reply.writeNoException()
          reply.writeInt(_result.size)
          _result.forEach {
            it.writeToParcel(reply, 0)
          }
        }
      }
      TRANSACTION_queryActive -> {
        reply ?: return false
        `data`.enforceInterface(DESCRIPTOR)
        suspendTransaction(data, reply) {
          reply -> 
          val _result: Profile? = queryActive()
          reply.writeNoException()
          if (_result != null) {
            reply.writeInt(1)
            _result.writeToParcel(reply, 0)
          } else {
            reply.writeInt(0)
          }
        }
      }
      TRANSACTION_setActive -> {
        reply ?: return false
        `data`.enforceInterface(DESCRIPTOR)
        val profile: Profile = Profile.CREATOR.createFromParcel(`data`)!!
        suspendTransaction(data, reply) {
          reply -> 
          val _result: Unit = setActive(profile)
          reply.writeNoException()
        }
      }
      else -> {
        return super.onTransact(code, data, reply, flags)
      }
    }
    return true
  }

  public companion object {
    @JvmStatic
    public val DESCRIPTOR: String = "com.github.kr328.clash.service.remote.IProfileManager"

    @JvmStatic
    public val TRANSACTION_create: Int = IBinder.FIRST_CALL_TRANSACTION + 0

    @JvmStatic
    public val TRANSACTION_clone: Int = IBinder.FIRST_CALL_TRANSACTION + 1

    @JvmStatic
    public val TRANSACTION_commit: Int = IBinder.FIRST_CALL_TRANSACTION + 2

    @JvmStatic
    public val TRANSACTION_release: Int = IBinder.FIRST_CALL_TRANSACTION + 3

    @JvmStatic
    public val TRANSACTION_delete: Int = IBinder.FIRST_CALL_TRANSACTION + 4

    @JvmStatic
    public val TRANSACTION_patch: Int = IBinder.FIRST_CALL_TRANSACTION + 5

    @JvmStatic
    public val TRANSACTION_update: Int = IBinder.FIRST_CALL_TRANSACTION + 6

    @JvmStatic
    public val TRANSACTION_queryByUUID: Int = IBinder.FIRST_CALL_TRANSACTION + 7

    @JvmStatic
    public val TRANSACTION_queryAll: Int = IBinder.FIRST_CALL_TRANSACTION + 8

    @JvmStatic
    public val TRANSACTION_queryActive: Int = IBinder.FIRST_CALL_TRANSACTION + 9

    @JvmStatic
    public val TRANSACTION_setActive: Int = IBinder.FIRST_CALL_TRANSACTION + 10
  }
}

public class IProfileManagerProxy(
  public val remote: IBinder
) : IProfileManager {
  public override suspend fun create(
    type: Profile.Type,
    name: String,
    source: String,
    ageSecretKey: String?
  ): UUID {
    val `data` = Parcel.obtain()
    val `reply` = Parcel.obtain()
    return try {
      `data`.writeInterfaceToken(IProfileManagerDelegate.DESCRIPTOR)
      `data`.writeInt(type.ordinal)
      `data`.writeString(name)
      `data`.writeString(source)
      if (ageSecretKey != null) {
        `data`.writeInt(1)
        `data`.writeString(ageSecretKey)
      } else {
        `data`.writeInt(0)
      }
      remote.suspendTransact(IProfileManagerDelegate.TRANSACTION_create, `data`, reply)
      reply.readException()
      val _result: UUID = reply.readSerializable() as UUID
      _result
    } finally {
      data.recycle()
      reply.recycle()
    }
  }

  public override suspend fun clone(uuid: UUID): UUID {
    val `data` = Parcel.obtain()
    val `reply` = Parcel.obtain()
    return try {
      `data`.writeInterfaceToken(IProfileManagerDelegate.DESCRIPTOR)
      `data`.writeSerializable(uuid)
      remote.suspendTransact(IProfileManagerDelegate.TRANSACTION_clone, `data`, reply)
      reply.readException()
      val _result: UUID = reply.readSerializable() as UUID
      _result
    } finally {
      data.recycle()
      reply.recycle()
    }
  }

  public override suspend fun commit(uuid: UUID, callback: IFetchObserver?): Unit {
    val `data` = Parcel.obtain()
    val `reply` = Parcel.obtain()
    return try {
      `data`.writeInterfaceToken(IProfileManagerDelegate.DESCRIPTOR)
      `data`.writeSerializable(uuid)
      if (callback != null) {
        `data`.writeInt(1)
        `data`.writeStrongBinder(callback.wrap())
      } else {
        `data`.writeInt(0)
      }
      remote.suspendTransact(IProfileManagerDelegate.TRANSACTION_commit, `data`, reply)
      reply.readException()
      val _result: Unit = Unit
      _result
    } finally {
      data.recycle()
      reply.recycle()
    }
  }

  public override suspend fun release(uuid: UUID): Unit {
    val `data` = Parcel.obtain()
    val `reply` = Parcel.obtain()
    return try {
      `data`.writeInterfaceToken(IProfileManagerDelegate.DESCRIPTOR)
      `data`.writeSerializable(uuid)
      remote.suspendTransact(IProfileManagerDelegate.TRANSACTION_release, `data`, reply)
      reply.readException()
      val _result: Unit = Unit
      _result
    } finally {
      data.recycle()
      reply.recycle()
    }
  }

  public override suspend fun delete(uuid: UUID): Unit {
    val `data` = Parcel.obtain()
    val `reply` = Parcel.obtain()
    return try {
      `data`.writeInterfaceToken(IProfileManagerDelegate.DESCRIPTOR)
      `data`.writeSerializable(uuid)
      remote.suspendTransact(IProfileManagerDelegate.TRANSACTION_delete, `data`, reply)
      reply.readException()
      val _result: Unit = Unit
      _result
    } finally {
      data.recycle()
      reply.recycle()
    }
  }

  public override suspend fun patch(
    uuid: UUID,
    name: String,
    source: String,
    interval: Long,
    ageSecretKey: String?
  ): Unit {
    val `data` = Parcel.obtain()
    val `reply` = Parcel.obtain()
    return try {
      `data`.writeInterfaceToken(IProfileManagerDelegate.DESCRIPTOR)
      `data`.writeSerializable(uuid)
      `data`.writeString(name)
      `data`.writeString(source)
      `data`.writeLong(interval)
      if (ageSecretKey != null) {
        `data`.writeInt(1)
        `data`.writeString(ageSecretKey)
      } else {
        `data`.writeInt(0)
      }
      remote.suspendTransact(IProfileManagerDelegate.TRANSACTION_patch, `data`, reply)
      reply.readException()
      val _result: Unit = Unit
      _result
    } finally {
      data.recycle()
      reply.recycle()
    }
  }

  public override suspend fun update(uuid: UUID): Unit {
    val `data` = Parcel.obtain()
    val `reply` = Parcel.obtain()
    return try {
      `data`.writeInterfaceToken(IProfileManagerDelegate.DESCRIPTOR)
      `data`.writeSerializable(uuid)
      remote.suspendTransact(IProfileManagerDelegate.TRANSACTION_update, `data`, reply)
      reply.readException()
      val _result: Unit = Unit
      _result
    } finally {
      data.recycle()
      reply.recycle()
    }
  }

  public override suspend fun queryByUUID(uuid: UUID): Profile? {
    val `data` = Parcel.obtain()
    val `reply` = Parcel.obtain()
    return try {
      `data`.writeInterfaceToken(IProfileManagerDelegate.DESCRIPTOR)
      `data`.writeSerializable(uuid)
      remote.suspendTransact(IProfileManagerDelegate.TRANSACTION_queryByUUID, `data`, reply)
      reply.readException()
      val _result: Profile? = if (reply.readInt() != 0) {
        Profile.CREATOR.createFromParcel(reply)!!
      } else {
        null
      }
      _result
    } finally {
      data.recycle()
      reply.recycle()
    }
  }

  public override suspend fun queryAll(): List<Profile> {
    val `data` = Parcel.obtain()
    val `reply` = Parcel.obtain()
    return try {
      `data`.writeInterfaceToken(IProfileManagerDelegate.DESCRIPTOR)
      remote.suspendTransact(IProfileManagerDelegate.TRANSACTION_queryAll, `data`, reply)
      reply.readException()
      val _result: List<Profile> = List<Profile>(reply.readInt()) {
        Profile.CREATOR.createFromParcel(reply)!!
      }
      _result
    } finally {
      data.recycle()
      reply.recycle()
    }
  }

  public override suspend fun queryActive(): Profile? {
    val `data` = Parcel.obtain()
    val `reply` = Parcel.obtain()
    return try {
      `data`.writeInterfaceToken(IProfileManagerDelegate.DESCRIPTOR)
      remote.suspendTransact(IProfileManagerDelegate.TRANSACTION_queryActive, `data`, reply)
      reply.readException()
      val _result: Profile? = if (reply.readInt() != 0) {
        Profile.CREATOR.createFromParcel(reply)!!
      } else {
        null
      }
      _result
    } finally {
      data.recycle()
      reply.recycle()
    }
  }

  public override suspend fun setActive(profile: Profile): Unit {
    val `data` = Parcel.obtain()
    val `reply` = Parcel.obtain()
    return try {
      `data`.writeInterfaceToken(IProfileManagerDelegate.DESCRIPTOR)
      profile.writeToParcel(`data`, 0)
      remote.suspendTransact(IProfileManagerDelegate.TRANSACTION_setActive, `data`, reply)
      reply.readException()
      val _result: Unit = Unit
      _result
    } finally {
      data.recycle()
      reply.recycle()
    }
  }
}

public fun IProfileManager.wrap(): IBinder {
  if (this is IBinder) {
    return this
  } else {
    return IProfileManagerDelegate(this)
  }
}

public fun IBinder.unwrap(c: KClass<IProfileManager>): IProfileManager {
  if (this is IProfileManager) {
    return this
  } else {
    return IProfileManagerProxy(this)
  }
}
