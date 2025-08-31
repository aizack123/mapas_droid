package com.gunar.uta.data

import java.io.Serializable
import java.util.*

//usuario 2
//chofer 1
class Live(var tipo: Int? = null, var ubicacion: PointMap? = null, var fecha: Date? = null, var estado :Boolean? = null, var linea: String?= null, var color: Int?= null, var idSindicato: String?= null, var idRuta: String?= null, var capacidad: Int? = null, var pasajeros: Int? = null, var placa : String? = null, var esperando: ArrayList<String>? = null) :
    Serializable {}