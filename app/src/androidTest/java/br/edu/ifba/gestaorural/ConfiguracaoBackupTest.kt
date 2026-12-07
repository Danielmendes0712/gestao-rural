package br.edu.ifba.gestaorural

import android.content.pm.ApplicationInfo
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith

/**
 * Os dados não podem sair do aparelho (RNF01). Sem a permissão INTERNET o app não envia nada,
 * mas o backup automático do Android copiaria o banco para a nuvem; por isso ele fica desligado.
 */
@RunWith(AndroidJUnit4::class)
class ConfiguracaoBackupTest {

    @Test
    fun backupAutomaticoDoAndroidEstaDesligado() {
        val info = InstrumentationRegistry.getInstrumentation().targetContext.applicationInfo
        assertEquals(0, info.flags and ApplicationInfo.FLAG_ALLOW_BACKUP)
    }
}
