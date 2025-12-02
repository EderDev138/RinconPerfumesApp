package cl.duoc.rinconperfumes.repository

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import cl.duoc.rinconperfumes.api.RetrofitProvider
import cl.duoc.rinconperfumes.model.Cliente
import cl.duoc.rinconperfumes.model.SesionUsuario
import cl.duoc.rinconperfumes.model.Usuario
import com.google.gson.Gson
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

/**
 * Extension para crear DataStore de preferencias
 */
private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(
    name = "rincon_perfumes_session"
)

/**
 * Gestor de sesión del usuario
 * Persiste datos de autenticación usando DataStore
 */
class SessionManager(private val context: Context) {
    
    private val gson = Gson()
    
    companion object {
        // Claves de preferencias
        private val KEY_TOKEN = stringPreferencesKey("jwt_token")
        private val KEY_USUARIO = stringPreferencesKey("usuario_json")
        private val KEY_CLIENTE = stringPreferencesKey("cliente_json")
        private val KEY_CLIENTE_ID = longPreferencesKey("cliente_id")
        private val KEY_ES_ADMIN = booleanPreferencesKey("es_admin")
        private val KEY_ESTA_LOGUEADO = booleanPreferencesKey("esta_logueado")
        
        @Volatile
        private var INSTANCE: SessionManager? = null
        
        fun getInstance(context: Context): SessionManager {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: SessionManager(context.applicationContext).also {
                    INSTANCE = it
                }
            }
        }
    }
    
    /**
     * Flow que emite el estado de autenticación
     */
    val estaLogueado: Flow<Boolean> = context.dataStore.data.map { prefs ->
        prefs[KEY_ESTA_LOGUEADO] ?: false
    }
    
    /**
     * Flow que emite el token JWT
     */
    val token: Flow<String?> = context.dataStore.data.map { prefs ->
        prefs[KEY_TOKEN]
    }
    
    /**
     * Flow que emite el usuario actual
     */
    val usuario: Flow<Usuario?> = context.dataStore.data.map { prefs ->
        prefs[KEY_USUARIO]?.let { json ->
            try {
                gson.fromJson(json, Usuario::class.java)
            } catch (e: Exception) {
                null
            }
        }
    }
    
    /**
     * Flow que emite el cliente actual
     */
    val cliente: Flow<Cliente?> = context.dataStore.data.map { prefs ->
        prefs[KEY_CLIENTE]?.let { json ->
            try {
                gson.fromJson(json, Cliente::class.java)
            } catch (e: Exception) {
                null
            }
        }
    }
    
    /**
     * Flow que emite el ID del cliente
     */
    val clienteId: Flow<Long?> = context.dataStore.data.map { prefs ->
        prefs[KEY_CLIENTE_ID]
    }
    
    /**
     * Flow que indica si es admin
     */
    val esAdmin: Flow<Boolean> = context.dataStore.data.map { prefs ->
        prefs[KEY_ES_ADMIN] ?: false
    }
    
    /**
     * Guarda la sesión completa del usuario
     */
    suspend fun guardarSesion(sesion: SesionUsuario) {
        context.dataStore.edit { prefs ->
            prefs[KEY_TOKEN] = sesion.token
            prefs[KEY_USUARIO] = gson.toJson(sesion.usuario)
            sesion.cliente?.let { 
                prefs[KEY_CLIENTE] = gson.toJson(it)
                prefs[KEY_CLIENTE_ID] = it.id
            }
            prefs[KEY_ES_ADMIN] = sesion.esAdmin
            prefs[KEY_ESTA_LOGUEADO] = true
        }
        
        // Actualizar token en RetrofitProvider
        RetrofitProvider.setToken(sesion.token)
    }
    
    /**
     * Guarda solo el token
     */
    suspend fun guardarToken(token: String) {
        context.dataStore.edit { prefs ->
            prefs[KEY_TOKEN] = token
        }
        RetrofitProvider.setToken(token)
    }
    
    /**
     * Guarda el usuario
     */
    suspend fun guardarUsuario(usuario: Usuario) {
        context.dataStore.edit { prefs ->
            prefs[KEY_USUARIO] = gson.toJson(usuario)
        }
    }
    
    /**
     * Guarda el cliente
     */
    suspend fun guardarCliente(cliente: Cliente) {
        context.dataStore.edit { prefs ->
            prefs[KEY_CLIENTE] = gson.toJson(cliente)
            prefs[KEY_CLIENTE_ID] = cliente.id
        }
    }
    
    /**
     * Cierra la sesión (limpia todos los datos)
     */
    suspend fun cerrarSesion() {
        context.dataStore.edit { prefs ->
            prefs.clear()
        }
        RetrofitProvider.clearToken()
    }
    
    /**
     * Obtiene la sesión actual de forma síncrona (desde las preferencias guardadas)
     */
    suspend fun obtenerSesionActual(): SesionUsuario? {
        var sesion: SesionUsuario? = null
        
        context.dataStore.data.collect { prefs ->
            val tokenValue = prefs[KEY_TOKEN]
            val usuarioJson = prefs[KEY_USUARIO]
            
            if (tokenValue != null && usuarioJson != null) {
                try {
                    val usuario = gson.fromJson(usuarioJson, Usuario::class.java)
                    val cliente = prefs[KEY_CLIENTE]?.let { 
                        gson.fromJson(it, Cliente::class.java) 
                    }
                    val esAdmin = prefs[KEY_ES_ADMIN] ?: false
                    
                    sesion = SesionUsuario(
                        usuario = usuario,
                        cliente = cliente,
                        token = tokenValue,
                        esAdmin = esAdmin
                    )
                    
                    // Restaurar token en RetrofitProvider
                    RetrofitProvider.setToken(tokenValue)
                } catch (e: Exception) {
                    sesion = null
                }
            }
        }
        
        return sesion
    }
}
