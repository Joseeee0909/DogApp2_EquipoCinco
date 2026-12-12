package com.dogapp.repository

import com.dogapp.model.Cita
import com.dogapp.utils.Constants
import com.google.android.gms.tasks.Task
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import javax.inject.Inject
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException

/**
 * Repositorio que gestiona las operaciones CRUD de citas en Cloud Firestore.
 */
class CitaRepository @Inject constructor(
    private val firestore: FirebaseFirestore
) {

    private val citasCollection = firestore.collection(Constants.COLLECTION_CITAS)
    private val counterDocRef = firestore
        .collection(Constants.COLLECTION_COUNTERS)
        .document(Constants.DOC_CITAS_COUNTER)

    /**
     * Guarda una nueva cita en Firestore asignándole un ID único de documento
     * y un turno numérico secuencial mediante una transacción atómica.
     */
    suspend fun insertCita(cita: Cita): Result<Cita> = withContext(Dispatchers.IO) {
        try {
            val savedCita = firestore.runTransaction { transaction ->
                val counterSnapshot = transaction.get(counterDocRef)
                val currentTurno = counterSnapshot.getLong("lastTurno")?.toInt() ?: 0
                val nextTurno = currentTurno + 1

                val newDocRef = citasCollection.document()
                val citaToSave = cita.copy(
                    id = newDocRef.id,
                    turno = nextTurno
                )

                transaction.set(counterDocRef, mapOf("lastTurno" to nextTurno))
                transaction.set(newDocRef, citaToSave)
                citaToSave
            }.awaitTask()

            Result.success(savedCita)
        } catch (e: Exception) {
            if (e is CancellationException) throw e
            Result.failure(e)
        }
    }

    /**
     * Lista todas las citas registradas en Firestore ordenadas por turno ascendente.
     */
    suspend fun getAllCitas(): Result<List<Cita>> = withContext(Dispatchers.IO) {
        try {
            val snapshot = citasCollection
                .orderBy("turno", Query.Direction.ASCENDING)
                .get()
                .awaitTask()

            val citas = snapshot.documents.mapNotNull { doc ->
                doc.toObject(Cita::class.java)?.copy(id = doc.id)
            }
            Result.success(citas)
        } catch (e: Exception) {
            if (e is CancellationException) throw e
            Result.failure(e)
        }
    }

    /**
     * Obtiene una cita específica por su ID de documento en Firestore.
     */
    suspend fun getCitaById(id: String): Result<Cita?> = withContext(Dispatchers.IO) {
        try {
            if (id.isBlank()) {
                return@withContext Result.failure(IllegalArgumentException("El ID de la cita no puede estar vacío"))
            }
            val doc = citasCollection.document(id).get().awaitTask()
            val cita = if (doc.exists()) {
                doc.toObject(Cita::class.java)?.copy(id = doc.id)
            } else {
                null
            }
            Result.success(cita)
        } catch (e: Exception) {
            if (e is CancellationException) throw e
            Result.failure(e)
        }
    }

    /**
     * Actualiza una cita existente en Firestore.
     */
    suspend fun updateCita(cita: Cita): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            if (cita.id.isBlank()) {
                return@withContext Result.failure(IllegalArgumentException("El ID de la cita es obligatorio para editar"))
            }
            citasCollection.document(cita.id).set(cita).awaitTask()
            Result.success(Unit)
        } catch (e: Exception) {
            if (e is CancellationException) throw e
            Result.failure(e)
        }
    }

    /**
     * Elimina una cita de Firestore por su ID de documento.
     */
    suspend fun deleteCitaById(id: String): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            if (id.isBlank()) {
                return@withContext Result.failure(IllegalArgumentException("El ID de la cita es obligatorio para eliminar"))
            }
            citasCollection.document(id).delete().awaitTask()
            Result.success(Unit)
        } catch (e: Exception) {
            if (e is CancellationException) throw e
            Result.failure(e)
        }
    }

    private suspend fun <T> Task<T>.awaitTask(): T =
        suspendCancellableCoroutine { continuation ->
            addOnSuccessListener { result ->
                continuation.resume(result)
            }
            addOnFailureListener { exception ->
                continuation.resumeWithException(exception)
            }
            addOnCanceledListener {
                continuation.cancel()
            }
        }
}
