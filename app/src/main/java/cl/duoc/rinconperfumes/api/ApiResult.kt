package cl.duoc.rinconperfumes.api

import retrofit2.Response

/**
 * Resultado genérico de una llamada a la API
 * Encapsula éxito, error y estados de carga
 */
sealed class ApiResult<out T> {
    
    /**
     * Llamada exitosa con datos
     */
    data class Success<T>(val data: T) : ApiResult<T>()
    
    /**
     * Error en la llamada
     */
    data class Error(
        val message: String,
        val code: Int? = null,
        val exception: Throwable? = null
    ) : ApiResult<Nothing>()
    
    /**
     * Estado de carga
     */
    object Loading : ApiResult<Nothing>()
    
    /**
     * Verifica si es éxito
     */
    val isSuccess: Boolean get() = this is Success
    
    /**
     * Verifica si es error
     */
    val isError: Boolean get() = this is Error
    
    /**
     * Verifica si está cargando
     */
    val isLoading: Boolean get() = this is Loading
    
    /**
     * Obtiene los datos o null
     */
    fun getOrNull(): T? = (this as? Success)?.data
    
    /**
     * Obtiene los datos o lanza excepción
     */
    fun getOrThrow(): T = when (this) {
        is Success -> data
        is Error -> throw exception ?: Exception(message)
        is Loading -> throw IllegalStateException("Resultado aún cargando")
    }
    
    /**
     * Transforma los datos si es éxito
     */
    inline fun <R> map(transform: (T) -> R): ApiResult<R> = when (this) {
        is Success -> Success(transform(data))
        is Error -> this
        is Loading -> this
    }
    
    /**
     * Ejecuta acción si es éxito
     */
    inline fun onSuccess(action: (T) -> Unit): ApiResult<T> {
        if (this is Success) action(data)
        return this
    }
    
    /**
     * Ejecuta acción si es error
     */
    inline fun onError(action: (String) -> Unit): ApiResult<T> {
        if (this is Error) action(message)
        return this
    }
    
    companion object {
        /**
         * Crea un resultado exitoso
         */
        fun <T> success(data: T): ApiResult<T> = Success(data)
        
        /**
         * Crea un resultado de error
         */
        fun error(message: String, code: Int? = null): ApiResult<Nothing> = 
            Error(message, code)
        
        /**
         * Crea un resultado de error desde excepción
         */
        fun error(exception: Throwable): ApiResult<Nothing> = 
            Error(
                message = exception.message ?: "Error desconocido",
                exception = exception
            )
    }
}

/**
 * Ejecuta una llamada a la API de forma segura
 * Captura excepciones y las convierte en ApiResult.Error
 */
suspend fun <T> safeApiCall(apiCall: suspend () -> Response<T>): ApiResult<T> {
    return try {
        val response = apiCall()
        
        if (response.isSuccessful) {
            val body = response.body()
            if (body != null) {
                ApiResult.Success(body)
            } else {
                ApiResult.Error("Respuesta vacía del servidor", response.code())
            }
        } else {
            val errorMsg = when (response.code()) {
                400 -> "Datos inválidos"
                401 -> "No autorizado. Por favor inicia sesión"
                403 -> "Acceso denegado"
                404 -> "Recurso no encontrado"
                500 -> "Error interno del servidor"
                else -> "Error: ${response.message()}"
            }
            ApiResult.Error(errorMsg, response.code())
        }
    } catch (e: Exception) {
        val errorMsg = when {
            e.message?.contains("Unable to resolve host") == true -> 
                "Sin conexión a internet"
            e.message?.contains("timeout") == true -> 
                "Tiempo de espera agotado"
            e.message?.contains("Connection refused") == true -> 
                "No se pudo conectar al servidor"
            else -> 
                e.message ?: "Error desconocido"
        }
        ApiResult.Error(errorMsg, exception = e)
    }
}

/**
 * Ejecuta una llamada a la API que no retorna body (DELETE)
 */
suspend fun safeApiCallUnit(apiCall: suspend () -> Response<Unit>): ApiResult<Unit> {
    return try {
        val response = apiCall()
        
        if (response.isSuccessful) {
            ApiResult.Success(Unit)
        } else {
            ApiResult.Error("Error: ${response.message()}", response.code())
        }
    } catch (e: Exception) {
        ApiResult.Error(e.message ?: "Error desconocido", exception = e)
    }
}
