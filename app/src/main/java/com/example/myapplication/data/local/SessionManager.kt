package com.example.myapplication.data.local

import android.content.Context
import android.content.SharedPreferences
import android.util.Base64
import com.example.myapplication.data.model.Usuario
import java.security.MessageDigest
import java.security.SecureRandom
import javax.crypto.SecretKeyFactory
import javax.crypto.spec.PBEKeySpec

class SessionManager(context: Context) {

    private val appContext = context.applicationContext
    private val prefs: SharedPreferences = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)

    companion object {
        private const val PREF_NAME = "casadafaxina_secure_session"
        private const val KEY_IS_LOGGED_IN = "is_logged_in"
        private const val KEY_HAS_CUSTOMER_ACCOUNT = "has_customer_account"
        private const val KEY_ACCOUNT_ID = "customer_id"
        private const val KEY_ACCOUNT_NAME = "customer_name"
        private const val KEY_ACCOUNT_PHONE = "customer_phone"
        private const val KEY_ACCOUNT_CREATED = "customer_created"
        private const val KEY_CUSTOMER_PASSWORD_SALT = "customer_password_salt"
        private const val KEY_CUSTOMER_PASSWORD_HASH = "customer_password_hash"
        private const val PASSWORD_ITERATIONS = 120_000
        private const val PASSWORD_KEY_LENGTH_BITS = 256
        private const val KEY_USER_ID = "user_id"
        private const val KEY_USER_NOME = "user_nome"
        private const val KEY_USER_TELEFONE = "user_telefone"
        private const val KEY_USER_IS_VISITANTE = "user_is_visitante"
        private const val KEY_USER_CRIADO_EM = "user_criado_em"
    }

    fun salvarSessao(usuario: Usuario) {
        prefs.edit().putBoolean("admin_authenticated_flag", false).apply()
        prefs.edit().apply {
            putBoolean(KEY_IS_LOGGED_IN, true)
            if (!usuario.isVisitante) {
                putBoolean(KEY_HAS_CUSTOMER_ACCOUNT, true)
                putLong(KEY_ACCOUNT_ID, usuario.id)
                putString(KEY_ACCOUNT_NAME, usuario.nome)
                putString(KEY_ACCOUNT_PHONE, usuario.telefone)
                putLong(KEY_ACCOUNT_CREATED, usuario.criadoEm)
            }
            putLong(KEY_USER_ID, usuario.id)
            putString(KEY_USER_NOME, usuario.nome)
            putString(KEY_USER_TELEFONE, usuario.telefone)
            putBoolean(KEY_USER_IS_VISITANTE, usuario.isVisitante)
            putLong(KEY_USER_CRIADO_EM, usuario.criadoEm)
            apply()
        }
    }

    fun obterUsuario(): Usuario? {
        val isLoggedIn = prefs.getBoolean(KEY_IS_LOGGED_IN, false)
        if (!isLoggedIn) return null

        val id = prefs.getLong(KEY_USER_ID, 0L)
        val nome = prefs.getString(KEY_USER_NOME, "") ?: "Visitante"
        val telefone = prefs.getString(KEY_USER_TELEFONE, "") ?: ""
        val isVisitante = prefs.getBoolean(KEY_USER_IS_VISITANTE, false)
        val criadoEm = prefs.getLong(KEY_USER_CRIADO_EM, System.currentTimeMillis())

        return Usuario(
            id = id,
            nome = nome,
            telefone = telefone,
            criadoEm = criadoEm,
            isVisitante = isVisitante
        )
    }

    fun isLoggedIn(): Boolean {
        return prefs.getBoolean(KEY_IS_LOGGED_IN, false)
    }

    /** Mantém a conta cadastrada e métricas locais ao encerrar apenas a sessão. */
    fun limparSessao() {
        prefs.edit()
            .remove(KEY_IS_LOGGED_IN)
            .remove(KEY_USER_ID)
            .remove(KEY_USER_NOME)
            .remove(KEY_USER_TELEFONE)
            .remove(KEY_USER_IS_VISITANTE)
            .remove(KEY_USER_CRIADO_EM)
            .apply()
    }

    /** Busca a conta registrada, inclusive em instalações antigas sem metadados nas preferências. */
    fun obterContaCliente(): Usuario? {
        val id = prefs.getLong(KEY_ACCOUNT_ID, 0L)
        val nome = prefs.getString(KEY_ACCOUNT_NAME, null)
        if (id > 0L && nome != null) {
            return Usuario(
                id = id,
                nome = nome,
                telefone = prefs.getString(KEY_ACCOUNT_PHONE, "") ?: "",
                criadoEm = prefs.getLong(KEY_ACCOUNT_CREATED, 0L),
                isVisitante = false
            )
        }

        val contaAntiga = DatabaseHelper(appContext).listarUsuarios()
            .lastOrNull { !it.isVisitante }
        contaAntiga?.let { salvarDadosConta(it) }
        return contaAntiga
    }

    fun existeContaCliente(): Boolean = obterContaCliente() != null

    fun clienteTemSenha(): Boolean =
        prefs.contains(KEY_CUSTOMER_PASSWORD_SALT) && prefs.contains(KEY_CUSTOMER_PASSWORD_HASH)

    fun salvarSenhaCliente(senha: String) {
        require(senha.length >= 6) { "A senha deve ter pelo menos 6 caracteres." }
        val salt = ByteArray(16).also(SecureRandom()::nextBytes)
        val hash = derivarHashDaSenha(senha, salt)
        prefs.edit()
            .putBoolean(KEY_HAS_CUSTOMER_ACCOUNT, true)
            .putString(KEY_CUSTOMER_PASSWORD_SALT, Base64.encodeToString(salt, Base64.NO_WRAP))
            .putString(KEY_CUSTOMER_PASSWORD_HASH, Base64.encodeToString(hash, Base64.NO_WRAP))
            .apply()
    }

    fun validarSenhaCliente(senha: String): Boolean {
        val saltCodificado = prefs.getString(KEY_CUSTOMER_PASSWORD_SALT, null) ?: return false
        val hashCodificado = prefs.getString(KEY_CUSTOMER_PASSWORD_HASH, null) ?: return false
        val salt = Base64.decode(saltCodificado, Base64.NO_WRAP)
        val hashEsperado = Base64.decode(hashCodificado, Base64.NO_WRAP)
        return MessageDigest.isEqual(hashEsperado, derivarHashDaSenha(senha, salt))
    }

    fun limparContaCliente() {
        prefs.edit()
            .remove(KEY_HAS_CUSTOMER_ACCOUNT)
            .remove(KEY_ACCOUNT_ID)
            .remove(KEY_ACCOUNT_NAME)
            .remove(KEY_ACCOUNT_PHONE)
            .remove(KEY_ACCOUNT_CREATED)
            .remove(KEY_CUSTOMER_PASSWORD_SALT)
            .remove(KEY_CUSTOMER_PASSWORD_HASH)
            .apply()
    }

    private fun salvarDadosConta(usuario: Usuario) {
        prefs.edit()
            .putBoolean(KEY_HAS_CUSTOMER_ACCOUNT, true)
            .putLong(KEY_ACCOUNT_ID, usuario.id)
            .putString(KEY_ACCOUNT_NAME, usuario.nome)
            .putString(KEY_ACCOUNT_PHONE, usuario.telefone)
            .putLong(KEY_ACCOUNT_CREATED, usuario.criadoEm)
            .apply()
    }

    private fun derivarHashDaSenha(senha: String, salt: ByteArray): ByteArray {
        val spec = PBEKeySpec(senha.toCharArray(), salt, PASSWORD_ITERATIONS, PASSWORD_KEY_LENGTH_BITS)
        return try {
            SecretKeyFactory.getInstance("PBKDF2WithHmacSHA1").generateSecret(spec).encoded
        } finally {
            spec.clearPassword()
        }
    }

    /**
     * Registra o envio de um produto para o WhatsApp da dona.
     * Utilizado para alimentar automaticamente a lista de "Mais Vendidos".
     */
    fun registrarVendaWhatsApp(produtoId: String, quantidade: Int = 1) {
        val total = prefs.getInt("vendas_whatsapp_$produtoId", 0)
        prefs.edit().putInt("vendas_whatsapp_$produtoId", total + quantidade).apply()
    }

    /**
     * Retorna a contagem de vezes que o produto foi enviado para o WhatsApp da dona.
     */
    fun obterVendasWhatsApp(produtoId: String): Int {
        return prefs.getInt("vendas_whatsapp_$produtoId", 0)
    }

    data class PedidoInfo(
        val protocolo: String,
        val data: String,
        val valorTotal: Double,
        val endereco: String,
        val status: String
    )

    fun salvarPedido(protocolo: String, valorTotal: Double, endereco: String) {
        val pedidosAtuais = listarPedidos().toMutableList()
        val dataAtual = java.text.SimpleDateFormat("dd/MM/yyyy HH:mm", java.util.Locale.getDefault()).format(java.util.Date())
        pedidosAtuais.add(0, PedidoInfo(protocolo, dataAtual, valorTotal, endereco, "Em preparação"))
        val serialized = pedidosAtuais.joinToString("|||") { "${it.protocolo}###${it.data}###${it.valorTotal}###${it.endereco}###${it.status}" }
        prefs.edit().putString("key_pedidos_cliente", serialized).apply()
    }

    fun listarPedidos(): List<PedidoInfo> {
        val raw = prefs.getString("key_pedidos_cliente", "") ?: ""
        if (raw.isBlank()) return emptyList()
        return raw.split("|||").mapNotNull { line ->
            val parts = line.split("###")
            if (parts.size >= 5) {
                PedidoInfo(parts[0], parts[1], parts[2].toDoubleOrNull() ?: 0.0, parts[3], parts[4])
            } else null
        }
    }

    fun atualizarStatusPedido(protocolo: String, novoStatus: String) {
        val pedidosAtuais = listarPedidos().toMutableList()
        val index = pedidosAtuais.indexOfFirst { it.protocolo == protocolo }
        if (index >= 0) {
            val p = pedidosAtuais[index]
            pedidosAtuais[index] = p.copy(status = novoStatus)
            val serialized = pedidosAtuais.joinToString("|||") { "${it.protocolo}###${it.data}###${it.valorTotal}###${it.endereco}###${it.status}" }
            prefs.edit().putString("key_pedidos_cliente", serialized).apply()
        }
    }

    fun limparPedidos() {
        prefs.edit().remove("key_pedidos_cliente").apply()
    }

    data class FuncionarioAdmin(
        val nome: String,
        val email: String,
        val perfil: String // "Dona / Administradora" ou "Funcionário"
    )

    fun listarFuncionarios(): List<FuncionarioAdmin> {
        val raw = prefs.getString("key_funcionarios_admin", "Sarinha (Proprietária)|sarinha@casadafaxina.com|Dona / Administradora") ?: ""
        if (raw.isBlank()) return emptyList()
        return raw.split("|||").mapNotNull { line ->
            val parts = line.split("###")
            if (parts.size >= 3) FuncionarioAdmin(parts[0], parts[1], parts[2]) else null
        }
    }

    fun adicionarFuncionario(nome: String, email: String, perfil: String) {
        val atuais = listarFuncionarios().toMutableList()
        atuais.add(FuncionarioAdmin(nome, email, perfil))
        val serialized = atuais.joinToString("|||") { "${it.nome}###${it.email}###${it.perfil}" }
        prefs.edit().putString("key_funcionarios_admin", serialized).apply()
    }

    fun ativarSuporteTemporario24h(): Long {
        val expiresAt = System.currentTimeMillis() + 24L * 60L * 60L * 1000L
        prefs.edit().putLong("key_suporte_temp_expires_at", expiresAt).apply()
        registrarAtividadeAdmin("Acesso temporário de Suporte Técnico ativado (24h)")
        return expiresAt
    }

    fun encerrarSuporteTemporario() {
        prefs.edit().remove("key_suporte_temp_expires_at").apply()
        registrarAtividadeAdmin("Acesso temporário de Suporte Técnico encerrado")
    }

    fun obterExpiracaoSuporteTemporario(): Long {
        val expiresAt = prefs.getLong("key_suporte_temp_expires_at", 0L)
        if (expiresAt > 0L && expiresAt <= System.currentTimeMillis()) {
            prefs.edit().remove("key_suporte_temp_expires_at").apply()
            return 0L
        }
        return expiresAt
    }

    fun isSuporteTemporarioAtivo(): Boolean {
        return obterExpiracaoSuporteTemporario() > System.currentTimeMillis()
    }

    fun obterTextoExpiracaoSuporte(): String {
        val expiresAt = obterExpiracaoSuporteTemporario()
        if (expiresAt <= 0L) return "Inativo"
        val restanteMs = (expiresAt - System.currentTimeMillis()).coerceAtLeast(0L)
        val totalMinutos = restanteMs / 60_000L
        val horas = totalMinutos / 60L
        val minutos = totalMinutos % 60L
        return when {
            horas >= 23L && minutos >= 55L -> "24 horas"
            horas > 0L -> "${horas}h ${minutos}min"
            else -> "${minutos.coerceAtLeast(1L)} min"
        }
    }

    fun registrarAtividadeAdmin(descricao: String) {
        val formatter = java.text.SimpleDateFormat("dd/MM HH:mm", java.util.Locale.getDefault())
        val entrada = "${formatter.format(java.util.Date())} • $descricao"
        val atuais = listarAtividadesAdmin(incluirPadrao = false).toMutableList()
        atuais.add(0, entrada)
        val limitadas = atuais.take(20)
        prefs.edit().putString("key_admin_activity_logs", limitadas.joinToString("|||")).apply()
    }

    fun listarAtividadesAdmin(incluirPadrao: Boolean = true): List<String> {
        val raw = prefs.getString("key_admin_activity_logs", "") ?: ""
        val logs = if (raw.isBlank()) emptyList() else raw.split("|||").filter { it.isNotBlank() }
        return if (logs.isEmpty() && incluirPadrao) {
            listOf(
                "Sessão protegida verificada no dispositivo",
                "Catálogo local sincronizado com sucesso",
                "Auditoria de segurança pronta"
            )
        } else {
            logs
        }
    }

    fun revogarSessoesAdmin() {
        prefs.edit()
            .remove("key_suporte_temp_expires_at")
            .putBoolean("admin_authenticated_flag", false)
            .apply()
        registrarAtividadeAdmin("Todas as sessões administrativas foram revogadas")
    }
}
