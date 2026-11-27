package br.edu.ifba.gestaorural.ui.componentes

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SelectableDates
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import br.edu.ifba.gestaorural.R
import br.edu.ifba.gestaorural.util.FormatacaoData
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneOffset

/** Campo de data obrigatória (dd/MM/aaaa). Ao tocar, abre um calendário; datas futuras não podem ser escolhidas. */
@Composable
fun CampoData(
    data: LocalDate,
    aoMudar: (LocalDate) -> Unit,
    rotulo: String,
    modifier: Modifier = Modifier,
) {
    CampoDataBase(
        texto = FormatacaoData.formatar(data),
        rotulo = rotulo,
        dataInicial = data,
        permitirFuturo = false,
        aoEscolher = aoMudar,
        aoLimpar = null,
        dica = null,
        modifier = modifier,
    )
}

/**
 * Campo de data opcional: pode ficar vazio e tem botão para limpar.
 * @param permitirFuturo verdadeiro para datas planejadas, como a próxima manutenção.
 */
@Composable
fun CampoDataOpcional(
    data: LocalDate?,
    aoMudar: (LocalDate?) -> Unit,
    rotulo: String,
    permitirFuturo: Boolean,
    modifier: Modifier = Modifier,
    dica: String? = null,
) {
    CampoDataBase(
        texto = data?.let(FormatacaoData::formatar) ?: "",
        rotulo = rotulo,
        dataInicial = data ?: LocalDate.now(),
        permitirFuturo = permitirFuturo,
        aoEscolher = { aoMudar(it) },
        aoLimpar = if (data != null) ({ aoMudar(null) }) else null,
        dica = dica,
        modifier = modifier,
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun CampoDataBase(
    texto: String,
    rotulo: String,
    dataInicial: LocalDate,
    permitirFuturo: Boolean,
    aoEscolher: (LocalDate) -> Unit,
    aoLimpar: (() -> Unit)?,
    dica: String?,
    modifier: Modifier,
) {
    var aberto by remember { mutableStateOf(false) }
    Row(modifier.fillMaxWidth()) {
        Box(Modifier.weight(1f)) {
            OutlinedTextField(
                value = texto,
                onValueChange = {},
                readOnly = true,
                label = { Text(rotulo) },
                supportingText = dica?.let { { Text(it) } },
                trailingIcon = {
                    Icon(painterResource(R.drawable.ic_calendario), stringResource(R.string.lancamento_escolher_data))
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .clearAndSetSemantics {},
            )
            val descricao = listOfNotNull(rotulo, texto.ifBlank { null }).joinToString(": ")
            Box(
                Modifier
                    .matchParentSize()
                    .clickable(role = Role.Button) { aberto = true }
                    .semantics { contentDescription = descricao }
            )
        }
        if (aoLimpar != null) {
            IconButton(onClick = aoLimpar) {
                Icon(painterResource(R.drawable.ic_limpar), stringResource(R.string.data_limpar))
            }
        }
    }

    if (aberto) {
        val hoje = LocalDate.now()
        val estado = rememberDatePickerState(
            initialSelectedDateMillis = dataInicial.paraMillisUtc(),
            selectableDates = object : SelectableDates {
                override fun isSelectableDate(utcTimeMillis: Long): Boolean =
                    permitirFuturo || !millisUtcParaData(utcTimeMillis).isAfter(hoje)

                override fun isSelectableYear(year: Int): Boolean = permitirFuturo || year <= hoje.year
            },
        )
        DatePickerDialog(
            onDismissRequest = { aberto = false },
            confirmButton = {
                TextButton(onClick = {
                    estado.selectedDateMillis?.let { aoEscolher(millisUtcParaData(it)) }
                    aberto = false
                }) { Text(stringResource(android.R.string.ok)) }
            },
            dismissButton = {
                TextButton(onClick = { aberto = false }) { Text(stringResource(R.string.acao_cancelar)) }
            },
        ) {
            DatePicker(state = estado)
        }
    }
}

/** O DatePicker trabalha com milissegundos em UTC. */
private fun LocalDate.paraMillisUtc(): Long = atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli()

private fun millisUtcParaData(millis: Long): LocalDate = Instant.ofEpochMilli(millis).atZone(ZoneOffset.UTC).toLocalDate()
