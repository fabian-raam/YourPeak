package com.ramirez.yourpeak.ui.home

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ramirez.yourpeak.data.model.ExclusionAlimentaria
import com.ramirez.yourpeak.data.model.OpcionComida
import com.ramirez.yourpeak.data.model.SugerenciaComidaResponse
import com.ramirez.yourpeak.ui.components.CarbonCampo
import com.ramirez.yourpeak.ui.components.TarjetaCarbon
import com.ramirez.yourpeak.ui.components.TextoSecundario
import com.ramirez.yourpeak.ui.components.TituloSeccion
import com.ramirez.yourpeak.ui.theme.Azul
import com.ramirez.yourpeak.ui.theme.AzulClaro
import com.ramirez.yourpeak.ui.theme.AzulFondo
import com.ramirez.yourpeak.ui.theme.CarbonBorde
import com.ramirez.yourpeak.ui.theme.Lima
import com.ramirez.yourpeak.ui.theme.YourPeakTheme

private val RojoAlergia = Color(0xFFFF8A73)
private val FondoAlergia = Color(0xFF3A1E16)
private val momentos = listOf(null to "Ahora", "DESAYUNO" to "Desayuno", "ALMUERZO" to "Almuerzo", "CENA" to "Cena", "SNACK" to "Snack")
private val nombreMomento = mapOf("DESAYUNO" to "desayuno", "ALMUERZO" to "almuerzo", "CENA" to "cena", "SNACK" to "snack")

/** Tarjetas de alergias/preferencias e ideas de comida para la sección Nutrición. */
@Composable
fun PreferenciasNutricion(
    estado: PreferenciasNutricionUiState,
    alCambiarNombre: (String) -> Unit,
    alCambiarTipo: (String) -> Unit,
    alAgregar: () -> Unit,
    alEliminar: (ExclusionAlimentaria) -> Unit,
    alCambiarMomento: (String?) -> Unit,
    alSugerir: () -> Unit,
    alSeguirConCoach: (String) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        TarjetaExclusiones(estado, alCambiarNombre, alCambiarTipo, alAgregar, alEliminar)
        TarjetaIdeas(estado, alCambiarMomento, alSugerir, alSeguirConCoach)
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun TarjetaExclusiones(
    estado: PreferenciasNutricionUiState,
    alCambiarNombre: (String) -> Unit,
    alCambiarTipo: (String) -> Unit,
    alAgregar: () -> Unit,
    alEliminar: (ExclusionAlimentaria) -> Unit
) {
    TarjetaCarbon {
        Row(verticalAlignment = Alignment.CenterVertically) {
            TituloSeccion("ALERGIAS Y PREFERENCIAS", Modifier.weight(1f))
            Text("${estado.exclusiones.size}", color = TextoSecundario, fontSize = 13.sp, fontWeight = FontWeight.Bold)
        }
        Text("La IA y las sugerencias nunca te propondrán estos alimentos.", color = TextoSecundario, fontSize = 13.5.sp,
            lineHeight = 18.sp, modifier = Modifier.padding(top = 4.dp, bottom = 10.dp))

        OutlinedTextField(
            value = estado.nombre,
            onValueChange = alCambiarNombre,
            enabled = !estado.guardando,
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            placeholder = { Text("Ej.: maní, mariscos, lactosa…", color = TextoSecundario) },
            shape = RoundedCornerShape(14.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedTextColor = Color.White, unfocusedTextColor = Color.White,
                focusedContainerColor = CarbonCampo, unfocusedContainerColor = CarbonCampo, disabledContainerColor = CarbonCampo,
                focusedBorderColor = Azul, unfocusedBorderColor = CarbonBorde, cursorColor = Azul
            )
        )
        Spacer(Modifier.height(8.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Row(Modifier.weight(1f).clip(RoundedCornerShape(12.dp)).background(CarbonCampo).padding(3.dp)) {
                listOf("ALERGIA" to "Alergia", "PREFERENCIA" to "No me gusta").forEach { (tipo, texto) ->
                    val activo = estado.tipo == tipo
                    Text(
                        texto,
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(9.dp))
                            .background(if (!activo) Color.Transparent else if (tipo == "ALERGIA") Color(0xFFC8412A) else Color.White)
                            .clickable { alCambiarTipo(tipo) }
                            .padding(vertical = 9.dp),
                        color = if (!activo) TextoSecundario else if (tipo == "ALERGIA") Color.White else Color.Black,
                        fontSize = 13.5.sp,
                        fontWeight = FontWeight.SemiBold,
                        textAlign = androidx.compose.ui.text.style.TextAlign.Center
                    )
                }
            }
            Spacer(Modifier.width(8.dp))
            Button(
                onClick = alAgregar,
                enabled = !estado.guardando && estado.nombre.isNotBlank(),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Azul)
            ) { Text("+ Agregar", fontWeight = FontWeight.Bold) }
        }
        estado.error?.let { Text(it, color = RojoAlergia, fontSize = 13.sp, modifier = Modifier.padding(top = 8.dp)) }

        Spacer(Modifier.height(10.dp))
        when {
            estado.cargando -> Text("Cargando tu lista…", color = TextoSecundario, fontSize = 13.5.sp)
            estado.exclusiones.isEmpty() -> Text(
                "Aún no agregaste alimentos. Si tienes alguna alergia, regístrala aquí.",
                color = TextoSecundario, fontSize = 13.5.sp, lineHeight = 18.sp
            )
            else -> FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                estado.exclusiones.sortedBy { if (it.esAlergia) 0 else 1 }.forEach { exclusion ->
                    Row(
                        Modifier
                            .clip(RoundedCornerShape(50))
                            .background(if (exclusion.esAlergia) FondoAlergia else CarbonCampo)
                            .padding(start = 12.dp, end = 4.dp, top = 4.dp, bottom = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        if (exclusion.esAlergia) Text("⚠ ", color = RojoAlergia, fontSize = 12.sp)
                        Text(exclusion.nombre, color = if (exclusion.esAlergia) Color(0xFFFFD2C2) else Color.White,
                            fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                        Text(
                            "✕",
                            modifier = Modifier
                                .padding(start = 6.dp)
                                .size(26.dp)
                                .clip(CircleShape)
                                .clickable(enabled = estado.eliminando != exclusion.idExclusion) { alEliminar(exclusion) }
                                .padding(top = 3.dp),
                            color = TextoSecundario,
                            fontSize = 13.sp,
                            textAlign = androidx.compose.ui.text.style.TextAlign.Center
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun TarjetaIdeas(
    estado: PreferenciasNutricionUiState,
    alCambiarMomento: (String?) -> Unit,
    alSugerir: () -> Unit,
    alSeguirConCoach: (String) -> Unit
) {
    TarjetaCarbon {
        Row(verticalAlignment = Alignment.CenterVertically) {
            TituloSeccion("¿QUÉ COMO?", Modifier.weight(1f))
            Surface(shape = RoundedCornerShape(8.dp), color = AzulFondo) {
                Text("✦ IA", color = AzulClaro, fontSize = 12.sp, fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp))
            }
        }
        Text("Ideas según lo que te falta hoy y tu objetivo, sin los alimentos de tu lista.", color = TextoSecundario,
            fontSize = 13.5.sp, lineHeight = 18.sp, modifier = Modifier.padding(top = 4.dp, bottom = 10.dp))
        FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            momentos.forEach { (id, texto) ->
                val activo = estado.momento == id
                Surface(
                    onClick = { alCambiarMomento(id) },
                    enabled = !estado.pensando,
                    shape = RoundedCornerShape(50),
                    color = if (activo) Color.White else Color.Transparent,
                    border = BorderStroke(1.dp, if (activo) Color.White else CarbonBorde)
                ) {
                    Text(texto, color = if (activo) Color.Black else TextoSecundario, fontSize = 13.5.sp, fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.padding(horizontal = 13.dp, vertical = 7.dp))
                }
            }
        }
        Spacer(Modifier.height(12.dp))
        Button(
            onClick = alSugerir,
            enabled = !estado.pensando,
            modifier = Modifier.fillMaxWidth().height(48.dp),
            shape = RoundedCornerShape(14.dp),
            colors = ButtonDefaults.buttonColors(containerColor = Azul)
        ) {
            if (estado.pensando) {
                CircularProgressIndicator(Modifier.size(18.dp), color = Color.White, strokeWidth = 2.dp)
                Spacer(Modifier.width(8.dp))
                Text("Pensando ideas…", fontWeight = FontWeight.Bold)
            } else Text(if (estado.sugerencia == null) "✦  Sugerir comidas" else "✦  Otras ideas", fontWeight = FontWeight.Bold)
        }
        estado.errorIdeas?.let { Text(it, color = RojoAlergia, fontSize = 13.sp, modifier = Modifier.padding(top = 8.dp)) }

        estado.sugerencia?.let { sugerencia -> ResultadoIdeas(sugerencia, alSeguirConCoach) }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ResultadoIdeas(sugerencia: SugerenciaComidaResponse, alSeguirConCoach: (String) -> Unit) {
    val momento = nombreMomento[sugerencia.momento] ?: "comida"
    Spacer(Modifier.height(12.dp))
    Text(
        (if (sugerencia.fuente == "IA") "Propuesta de la IA" else "Del catálogo del gimnasio") + " · $momento" +
            if (sugerencia.kcalRestantes > 0) " · te faltan ${sugerencia.kcalRestantes} kcal" else "",
        color = TextoSecundario, fontSize = 12.5.sp
    )
    val opciones = sugerencia.opciones.orEmpty()
    if (opciones.isEmpty()) {
        Text(sugerencia.mensaje.orEmpty(), color = TextoSecundario, fontSize = 14.sp, modifier = Modifier.padding(top = 8.dp))
    }
    opciones.forEach { opcion -> TarjetaOpcion(opcion) }
    TextButton(onClick = { alSeguirConCoach("Dame más ideas de $momento que respeten mi lista de alergias y preferencias.") }) {
        Text("→  Seguir con el coach", color = AzulClaro, fontWeight = FontWeight.SemiBold)
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun TarjetaOpcion(opcion: OpcionComida) {
    Column(
        Modifier
            .padding(top = 8.dp)
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(CarbonCampo)
            .padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(5.dp)
    ) {
        Row(verticalAlignment = Alignment.Top) {
            Text(opcion.titulo.orEmpty(), color = Color.White, fontSize = 15.sp, fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(1f))
            opcion.kcalAprox?.let { Text("≈ $it kcal", color = Lima, fontSize = 12.5.sp, fontWeight = FontWeight.Bold) }
        }
        opcion.descripcion?.takeIf(String::isNotBlank)?.let {
            Text(it, color = Color.White.copy(alpha = 0.8f), fontSize = 13.5.sp, lineHeight = 18.sp)
        }
        if (!opcion.alimentos.isNullOrEmpty()) {
            FlowRow(horizontalArrangement = Arrangement.spacedBy(5.dp), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                opcion.alimentos.forEach { alimento ->
                    Text(alimento, color = AzulClaro, fontSize = 12.sp, fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.clip(RoundedCornerShape(8.dp)).background(AzulFondo).padding(horizontal = 8.dp, vertical = 3.dp))
                }
            }
        }
    }
}

@Preview(showBackground = true, backgroundColor = 0xFF000000, heightDp = 1100)
@Composable
private fun PreferenciasPreview() {
    YourPeakTheme {
        PreferenciasNutricion(
            estado = PreferenciasNutricionUiState(
                exclusiones = listOf(ExclusionAlimentaria(1, "Maní", "ALERGIA"), ExclusionAlimentaria(2, "Hígado", "PREFERENCIA")),
                cargando = false,
                momento = "CENA",
                sugerencia = SugerenciaComidaResponse("IA", "CENA", "", listOf(
                    OpcionComida("Pollo a la plancha con quinua", "150 g de pechuga con 1 taza de quinua.", listOf("Pechuga de pollo", "Quinua"), 520)
                ), 600, 40)
            ),
            alCambiarNombre = {}, alCambiarTipo = {}, alAgregar = {}, alEliminar = {}, alCambiarMomento = {}, alSugerir = {}, alSeguirConCoach = {}
        )
    }
}
