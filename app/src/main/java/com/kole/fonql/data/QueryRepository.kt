package com.kole.fonql.data

import com.google.gson.Gson
import com.kole.fonql.api.ApiError
import com.kole.fonql.api.QueryApiService
import com.kole.fonql.api.QueryRequest
import com.kole.fonql.model.QueryResult
import java.io.IOException
import java.net.SocketTimeoutException

class QueryRepository(
    private val apiService: QueryApiService,
    private val gson: Gson = Gson()
) {
    suspend fun executeQuery(sql: String): Result<QueryResult> {
        return try {
            val response = apiService.executeQuery(QueryRequest(sql = sql))

            if (response.isSuccessful) {
                val body = response.body()
                    ?: return Result.failure(IllegalStateException("Backend je vratio prazan odgovor."))

                Result.success(
                    QueryResult(
                        columnNames = body.columns,
                        rows = body.rows,
                        rowCount = body.rowCount,
                        truncated = body.truncated
                    )
                )
            } else {
                Result.failure(IllegalStateException(mapHttpError(response.code(), response.errorBody()?.string())))
            }
        } catch (e: SocketTimeoutException) {
            Result.failure(IOException("Isteklo je vreme čekanja na backend. Pokušaj ponovo.", e))
        } catch (e: IOException) {
            Result.failure(IOException("Nema interneta ili backend nije dostupan.", e))
        } catch (e: Exception) {
            Result.failure(IllegalStateException("Neočekivana greška pri komunikaciji sa backendom.", e))
        }
    }

    private fun mapHttpError(code: Int, errorBody: String?): String {
        val apiError = parseApiError(errorBody)
        val details = apiError?.details?.takeIf { it.isNotBlank() }
        val message = apiError?.message?.takeIf { it.isNotBlank() }

        return when (code) {
            400 -> listOfNotNull(message ?: "Greška u SQL upitu.", details).joinToString("\n")
            500 -> listOfNotNull(message ?: "Backend je prijavio internu grešku.", details).joinToString("\n")
            in 500..599 -> "Backend trenutno nije dostupan. HTTP $code."
            else -> listOfNotNull(message ?: "Backend je vratio HTTP $code.", details).joinToString("\n")
        }
    }

    private fun parseApiError(errorBody: String?): ApiError? {
        if (errorBody.isNullOrBlank()) return null
        return runCatching { gson.fromJson(errorBody, ApiError::class.java) }.getOrNull()
    }
}
