package com.example.veterinariaapp

import android.app.Application

/** Punto de arranque del proceso: canales de notificación, monitor de red y aviso automático de citas. */
class VeterinariaApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        Notificaciones.crearCanales(this)
        MonitorRed.iniciar(this)
        MonitorCitas.iniciar(this)
    }
}
