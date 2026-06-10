package com.biblioteca.android.data.repository

import com.biblioteca.android.data.api.OracleApi
import com.biblioteca.android.data.api.apiCall
import com.biblioteca.android.data.api.dto.toDomain
import com.biblioteca.android.domain.model.OracleTables
import com.biblioteca.android.domain.model.RandomSetting
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class OracleRepository @Inject constructor(
    private val oracleApi: OracleApi,
) {
    suspend fun tables(): Result<OracleTables> = runCatching {
        apiCall { oracleApi.tables() }.toDomain()
    }

    suspend fun randomSetting(): Result<RandomSetting> = runCatching {
        apiCall { oracleApi.randomSetting() }.toDomain()
    }
}
