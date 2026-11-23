package br.edu.ifba.gestaorural.ui.componentes

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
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
import br.edu.ifba.gestaorural.R
import br.edu.ifba.gestaorural.util.FormatacaoData
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneOffset

/** Campo de data (dd/MM/aaaa). Ao tocar, abre um calendário; datas futuras não podem ser escolhidas. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CampoData(
    data: LocalDate,
    aoMudar: (LocalDate) -> Unit,
    rotulo: String,
    modifier: Modifier = Modifier,
) {
    var aberto by remember { mutableStateOf(false) }
    Box(modifier.fillMaxWidth()) {
        OutlinedTextField(
            value = FormatacaoData.formatar(data),
            onValueChange = {},
            readOnly = true,
            label = { Text(rotulo) },
            trailingIcon = {
                Icon(painterResource(R.drawable.ic_calendario), stringResource(R.string.lancamento_escolher_data))
            },
            modifier = Modifier.fillMaxWidth(),
        )
        Box(
            Modifier
                .matchParentSize()
                .clickable { aberto = true }
        )
    }

    if (aberto) {
        val hoje = LocalDate.now()
        val estado = rememberDatePickerState(
            initialSelectedDateMillis = data.paraMillisUtc(),
            selectableDates = object : SelectableDates {
                override fun isSelectableDate(utcTimeMillis: Long): Boolean =
                    !millisUtcParaData(utcTimeMillis).isAfter(hoje)

                override fun isSelectableYear(year: Int): Boolean = year <= hoje.year
            },
        )
        DatePickerDialog(
            onDismissRequest = { aberto = false },
            confirmButton = {
                TextButton(onClick = {
                    estado.selectedDateMillis?.let { aoMudar(millisUtcParaData(it)) }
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
