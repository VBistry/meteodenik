package cz.utb.meteodenik.navigace

import kotlinx.serialization.Serializable

// Destinace jsou typy: data object bez argumentů, data class s argumenty.
@Serializable
data object Seznam

@Serializable
data class Detail(val mestoId: Int)   // posíláme jen id, ne celé město
