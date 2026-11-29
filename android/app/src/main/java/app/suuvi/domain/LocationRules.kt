package app.suuvi.domain

import java.util.Locale

/** Regras do lugar por localizacao. Mesmas regras no iOS (LocationRules.swift); fixtures/location.json valida as duas. */
object LocationRules {
    /** Primeiro entre cidade, regiao e pais que nao esteja vazio (sem espacos das pontas); "" se nenhum. */
    fun placeName(locality: String?, adminArea: String?, country: String?): String =
        listOf(locality, adminArea, country).map { it?.trim().orEmpty() }.firstOrNull { it.isNotEmpty() } ?: ""

    /** Texto de reserva quando o geocoder nao devolve nome: "lat, lon" com 2 casas e ponto decimal. */
    fun coordinateText(lat: Double, lon: Double): String = String.format(Locale.US, "%.2f, %.2f", lat, lon)

    fun isValidCoordinate(lat: Double, lon: Double): Boolean = lat in -90.0..90.0 && lon in -180.0..180.0
}
