package vn.edu.vlsc.mobileainhom2.repository

import kotlinx.coroutines.flow.Flow
import vn.edu.vlsc.mobileainhom2.data.local.NoteDao
import vn.edu.vlsc.mobileainhom2.data.local.NoteEntity

class NoteRepository(private val noteDao: NoteDao) {
    val allNotes: Flow<List<NoteEntity>> = noteDao.getAllNotes()

    suspend fun getById(id: Long): NoteEntity? = noteDao.getNoteById(id)

    suspend fun insert(note: NoteEntity) = noteDao.insert(note)

    suspend fun update(note: NoteEntity) = noteDao.update(note)

    suspend fun delete(note: NoteEntity) = noteDao.delete(note)
}
