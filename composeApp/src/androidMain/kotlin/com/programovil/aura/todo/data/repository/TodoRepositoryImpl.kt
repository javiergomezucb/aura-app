package com.programovil.aura.todo.domain.repository

import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.programovil.aura.shared.FirebaseConfig
import com.programovil.aura.todo.data.mapper.TodoData
import com.programovil.aura.todo.data.mapper.toDomain
import com.programovil.aura.todo.domain.model.Todo
import com.programovil.aura.todo.domain.repository.TodoRepository
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.tasks.await

actual fun createTodoRepository(): TodoRepository = TodoRepositoryImpl()

private class TodoRepositoryImpl : TodoRepository {

    private val userId: String?
        get() = FirebaseConfig.auth.currentUser?.uid

    private fun userTodosCollection() = userId?.let {
        FirebaseConfig.firestore.collection("users").document(it).collection("todos")
    }

    override fun getTodos(): Flow<Result<List<Todo>>> {
        val collection = userTodosCollection() ?: return flowOf(Result.success(emptyList()))
        
        return callbackFlow {
            val listener = collection
                .addSnapshotListener { snapshot, error ->
                    if (error != null) {
                        trySend(Result.failure(error))
                        return@addSnapshotListener
                    }
                    val todos = snapshot?.documents?.mapNotNull { doc ->
                        val todoData = TodoData(
                            id = doc.id,
                            title = doc.getString("title") ?: "",
                            isCompleted = doc.getBoolean("isCompleted") ?: false,
                            dueDate = doc.getLong("dueDate")
                        )
                        todoData.toDomain()
                    } ?: emptyList<Todo>()
                    trySend(Result.success(todos))
                }
            awaitClose { listener.remove() }
        }
    }

    override suspend fun addTodo(title: String, dueDate: Long?): Result<Unit> = runCatching {
        val collection = userTodosCollection() ?: throw IllegalStateException("User not authenticated")
        val data = mutableMapOf(
            "title" to title,
            "isCompleted" to false,
            "createdAt" to FieldValue.serverTimestamp()
        )
        if (dueDate != null) {
            data["dueDate"] = dueDate
        }
        collection.add(data).await()
    }

    override suspend fun toggleTodo(todoId: String, isCompleted: Boolean): Result<Unit> = runCatching {
        val collection = userTodosCollection() ?: throw IllegalStateException("User not authenticated")
        collection.document(todoId)
            .update("isCompleted", isCompleted).await()
    }

    override suspend fun deleteTodo(todoId: String): Result<Unit> = runCatching {
        val collection = userTodosCollection() ?: throw IllegalStateException("User not authenticated")
        collection.document(todoId).delete().await()
    }
}
