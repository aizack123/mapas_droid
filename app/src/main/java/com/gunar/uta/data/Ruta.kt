package com.gunar.uta.data
import java.io.Serializable

class Ruta(var insignia: String? = null, var calles: String? = null, var geoLine: ArrayList<PointMap>? = null, var color: Int?= null, var idSindicato: String?= null) :  Serializable {}