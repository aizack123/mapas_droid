package com.gunar.uta.data

import java.io.Serializable
import java.util.*

data class Sindicato(var nombre: String? = null, var numeroTelefono: String? = null, var nombreEncargado: String?= null, var direccion: String? = null, var estado: Boolean? = null, var fechaInicio: Date? = null, var fechaCreacion: Date? = null) : Serializable {}