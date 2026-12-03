package com.mapspeople.mapsindoors.core

import android.content.Context
import com.google.gson.Gson
import com.mapsindoors.core.MPDirectionsService
import com.mapsindoors.core.MPPoint
import com.mapspeople.mapsindoors.core.models.MPError
import io.flutter.plugin.common.BinaryMessenger
import io.flutter.plugin.common.MethodCall
import io.flutter.plugin.common.MethodChannel
import io.flutter.plugin.common.MethodChannel.MethodCallHandler
import java.util.*
import java.util.concurrent.atomic.AtomicBoolean
import kotlin.collections.HashMap

class DirectionsService(private val context: Context, binaryMessenger: BinaryMessenger) : MethodCallHandler {
    private var directionsServiceChannel = MethodChannel(binaryMessenger, "DirectionsServiceMethodChannel")
    private var mpDirectionsService = MPDirectionsService(context)
    private val gson = Gson()

    init {
        directionsServiceChannel.setMethodCallHandler(this)
    }

    override fun onMethodCall(call: MethodCall, result: MethodChannel.Result) {
        fun <T> arg(name: String) : T? = call.argument<T>(name)
        val method = call.method.drop(4)
        when (method) {
            "create" -> {
                mpDirectionsService = MPDirectionsService(context)
                result.success("success")
            }
            "addAvoidWayType" -> {
                mpDirectionsService.addAvoidWayType(arg<String>("wayType") as String)
                result.success("success")
            }
            "clearAvoidWayType" -> {
                mpDirectionsService.clearAvoidWayType()
                result.success("success")
            }
            "addExcludeWayType" -> {
                mpDirectionsService.addExcludeWayType(arg<String>("wayType") as String)
                result.success("success")
            }
            "clearExcludeWayType" -> {
                mpDirectionsService.clearExcludeWayType()
                result.success("success")
            }
            "setIsDeparture" -> {
                mpDirectionsService.setIsDeparture(arg<Boolean>("isDeparture") as Boolean)
                result.success("success")
            }
            "getRoute" -> {
                // The SDK can answer one query more than once. Without a ready MapControl, it answers a route inside a venue twice with "MapControl has not been initialized", from two threads. A second reply throws "Reply already submitted" and kills the app, so only the first answer is passed on.
                val replied = AtomicBoolean(false)
                mpDirectionsService.setRouteResultListener { route, error ->
                    if (replied.getAndSet(true)) {
                        return@setRouteResultListener
                    }
                    result.success(mapOf("route" to gson.toJson(route), "error" to gson.toJson(MPError.fromMIError(error))))
                }
                val origin = gson.fromJson(arg<String>("origin"), MPPoint::class.java)
                val destination = gson.fromJson(arg<String>("destination"), MPPoint::class.java)
                val stopStrings = arg<List<String>?>("stops")
                val optimize = arg<Boolean>("optimize") as Boolean
                val stops = mutableListOf<MPPoint>()
                if (stopStrings != null) {
                    for (stop in stopStrings!!) {
                        stops.add(gson.fromJson(stop, MPPoint::class.java))
                    }
                }

                if (origin != null && destination != null) {
                    if (stops.isNotEmpty()) {
                        mpDirectionsService.query(origin, destination, stops, optimize)
                    } else {
                        mpDirectionsService.query(origin, destination)
                    }
                } else {
                    result.error("400", "origin and destination must not be null", null)
                }
            }
            "setTravelMode" -> {
                mpDirectionsService.setTravelMode(arg<String>("travelMode") as String)
                result.success("success")
            }
            "setTime" -> {
                val date = Date()
                date.time = (arg<Int>("time") as Int).toLong()
                mpDirectionsService.setTime(date)
                result.success("success")
            }
            else -> result.notImplemented()
        }
    }
}