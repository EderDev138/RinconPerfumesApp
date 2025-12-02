package cl.duoc.rinconperfumes.api

import cl.duoc.rinconperfumes.BuildConfig
import okhttp3.Interceptor
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

/**
 * Proveedor singleton de Retrofit
 * Configura la conexión con el backend Spring Boot
 */
object RetrofitProvider {

    // URL base del backend (desde BuildConfig)
    private const val BASE_URL = BuildConfig.BASE_URL
    
    // Token JWT actual (se actualiza al hacer login)
    private var jwtToken: String? = null
    
    /**
     * Actualiza el token JWT para las siguientes peticiones
     */
    fun setToken(token: String?) {
        jwtToken = token
    }
    
    /**
     * Obtiene el token actual
     */
    fun getToken(): String? = jwtToken
    
    /**
     * Limpia el token (logout)
     */
    fun clearToken() {
        jwtToken = null
    }
    
    /**
     * Interceptor para logging de peticiones (solo en debug)
     */
    private val loggingInterceptor by lazy {
        HttpLoggingInterceptor().apply {
            level = if (BuildConfig.DEBUG) {
                HttpLoggingInterceptor.Level.BODY
            } else {
                HttpLoggingInterceptor.Level.NONE
            }
        }
    }
    
    /**
     * Interceptor para agregar el token JWT a las peticiones
     */
    private val authInterceptor by lazy {
        Interceptor { chain ->
            val originalRequest = chain.request()
            
            val requestBuilder = originalRequest.newBuilder()
                .header("Content-Type", "application/json")
                .header("Accept", "application/json")
            
            // Agregar token si existe
            jwtToken?.let { token ->
                requestBuilder.header("Authorization", "Bearer $token")
            }
            
            chain.proceed(requestBuilder.build())
        }
    }
    
    /**
     * Cliente OkHttp configurado
     */
    private val okHttpClient by lazy {
        OkHttpClient.Builder()
            .addInterceptor(authInterceptor)
            .addInterceptor(loggingInterceptor)
            .connectTimeout(30, TimeUnit.SECONDS)
            .readTimeout(30, TimeUnit.SECONDS)
            .writeTimeout(30, TimeUnit.SECONDS)
            .build()
    }
    
    /**
     * Instancia de Retrofit
     */
    val retrofit: Retrofit by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(okHttpClient)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
    }
    
    /**
     * Crea una instancia del servicio API especificado
     * 
     * Uso: val api = RetrofitProvider.create<ApiService>()
     */
    inline fun <reified T> create(): T = retrofit.create(T::class.java)
    
    /**
     * Crea una instancia del servicio API especificado (versión con clase)
     * 
     * Uso: val api = RetrofitProvider.create(ApiService::class.java)
     */
    fun <T> create(service: Class<T>): T = retrofit.create(service)
}
